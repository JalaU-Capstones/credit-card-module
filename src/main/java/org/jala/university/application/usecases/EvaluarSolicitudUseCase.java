package org.jala.university.application.usecases;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import org.jala.university.application.dto.EvaluacionRequestDto;
import org.jala.university.application.dto.SolicitudDto;
import org.jala.university.application.mapper.SolicitudMapper;
import org.jala.university.application.service.CardService;
import org.jala.university.application.service.NotificationService;
import org.jala.university.application.service.SecurityService;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.enums.EstadoSolicitud;
import org.jala.university.domain.exceptions.AccesoDenegadoException;
import org.jala.university.domain.exceptions.SolicitudNoEncontradaException;
import org.jala.university.domain.repository.SolicitudRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Caso de Uso para la evaluación de solicitudes de tarjetas de crédito.
 * <p>
 * Este caso de uso encapsula la lógica de negocio para que los oficiales de crédito
 * puedan obtener, aprobar o rechazar solicitudes de tarjetas de crédito,
 * asegurando que se cumplan las políticas de seguridad y los tiempos de respuesta.
 * </p>
 *
 * @author Equipo de Desarrollo - Jala University
 * @version 1.0
 * @since 2024-01
 */
public class EvaluarSolicitudUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(EvaluarSolicitudUseCase.class);
    private static final int MAX_RESPONSE_SECONDS = 3;

    private final SolicitudRepository solicitudRepository;
    private final SecurityService securityService;
    private final NotificationService notificationService;
    private final CardService cardService;
    private final SolicitudMapper mapper;

    /**
     * Constructor para EvaluarSolicitudUseCase que inyecta las dependencias necesarias.
     *
     * @param solicitudRepository El repositorio para la persistencia de solicitudes.
     * @param securityService     El servicio de seguridad para verificar permisos.
     * @param notificationService El servicio de notificación para enviar alertas.
     * @param cardService         El servicio para la creación de tarjetas de crédito.
     * @param mapper              El mapeador para convertir entidades a DTOs.
     */
    public EvaluarSolicitudUseCase(
            SolicitudRepository solicitudRepository,
            SecurityService securityService,
            NotificationService notificationService,
            CardService cardService,
            SolicitudMapper mapper) {
        this.solicitudRepository = solicitudRepository;
        this.securityService = securityService;
        this.notificationService = notificationService;
        this.cardService = cardService;
        this.mapper = mapper;
    }

    /**
     * HU7 - CA1: Obtener lista de solicitudes en revisión.
     * <p>
     * Recupera todas las solicitudes de tarjeta de crédito que se encuentran en estado "EN_REVISION".
     * Solo los oficiales autorizados pueden acceder a esta funcionalidad.
     * </p>
     *
     * @param oficialId El ID del oficial que solicita la lista.
     * @return Un {@link CompletableFuture} que contendrá una lista de {@link SolicitudDto} en revisión.
     * @throws AccesoDenegadoException Si el oficial no tiene permisos para evaluar solicitudes.
     */
    public CompletableFuture<List<SolicitudDto>> obtenerSolicitudesEnRevision(String oficialId) {
        return CompletableFuture.supplyAsync(() -> {
            Instant inicio = Instant.now();
            LOGGER.info("Oficial {} intentando obtener solicitudes en revisión.", oficialId);

            if (!securityService.esOficialAutorizado(oficialId)) {
                LOGGER.warn("Acceso denegado para el oficial {}: No tiene permisos para "
                        + "evaluar solicitudes.", oficialId); // Línea dividida
                throw new AccesoDenegadoException("No tiene permisos para evaluar solicitudes");
            }

            List<CreditCardApplication> applications = solicitudRepository.findAll().stream()
                    .filter(app -> app.getStatus() == EstadoSolicitud.EN_REVISION)
                    .collect(Collectors.toList());

            verificarTiempoRespuesta(inicio);
            LOGGER.info("Se encontraron {} solicitudes en revisión para el oficial {}.",
                    applications.size(), oficialId); // Línea dividida

            return applications.stream()
                    .map(mapper::toDto)
                    .collect(Collectors.toList());
        });
    }

    /**
     * HU7 - CA4, CA5: Aprobar solicitud.
     * <p>
     * Procesa la aprobación de una solicitud de tarjeta de crédito.
     * Actualiza el límite de crédito y el estado de la solicitud a "APROBADA",
     * crea la tarjeta de crédito y notifica al solicitante.
     * </p>
     *
     * @param request El DTO con la información de la evaluación, incluyendo el ID del oficial y
     *                el límite de crédito.
     * @return Un {@link CompletableFuture} que contendrá la {@link SolicitudDto} aprobada.
     * @throws AccesoDenegadoException      Si el oficial no tiene permisos para aprobar solicitudes.
     * @throws SolicitudNoEncontradaException Si la solicitud no se encuentra.
     */
    public CompletableFuture<SolicitudDto> aprobarSolicitud(EvaluacionRequestDto request) {
        return CompletableFuture.supplyAsync(() -> {
            Instant inicio = Instant.now();
            LOGGER.info("Oficial {} intentando aprobar solicitud ID: {}", request.getOficialId(),
                    request.getSolicitudId()); // Línea dividida

            if (!securityService.esOficialAutorizado(request.getOficialId())) {
                LOGGER.warn("Acceso denegado para el oficial {}: No tiene permisos para "
                        + "aprobar solicitudes.", request.getOficialId()); // Línea dividida
                throw new AccesoDenegadoException("No tiene permisos para aprobar solicitudes");
            }

            CreditCardApplication application = solicitudRepository
                    .findById(UUID.fromString(request.getSolicitudId()))
                    .orElseThrow(() -> {
                        LOGGER.error("Solicitud no encontrada con ID: {}", request.getSolicitudId());
                        return new SolicitudNoEncontradaException(request.getSolicitudId());
                    });

            application.setCreditLimit(request.getLimiteCredito());
            application.setStatus(EstadoSolicitud.APROBADA);

            solicitudRepository.save(application);
            LOGGER.info("Solicitud ID {} aprobada con límite de crédito {}.", application.getId(),
                    application.getCreditLimit()); // Línea dividida

            // Create the card automatically upon approval
            cardService.createCard(application);
            LOGGER.debug("Tarjeta creada para la solicitud ID: {}.", application.getId());

            // Notify about the status change
            notificationService.notifyChange(application);
            LOGGER.debug("Notificación enviada para la solicitud ID: {}.", application.getId());

            verificarTiempoRespuesta(inicio);

            return mapper.toDto(application);
        });
    }

    /**
     * HU7 - CA4, CA6: Rechazar solicitud.
     * <p>
     * Procesa el rechazo de una solicitud de tarjeta de crédito.
     * Actualiza el estado de la solicitud a "RECHAZADA" y notifica al solicitante.
     * </p>
     *
     * @param request El DTO con la información de la evaluación, incluyendo el ID del oficial.
     * @return Un {@link CompletableFuture} que contendrá la {@link SolicitudDto} rechazada.
     * @throws AccesoDenegadoException      Si el oficial no tiene permisos para rechazar solicitudes.
     * @throws SolicitudNoEncontradaException Si la solicitud no se encuentra.
     */
    public CompletableFuture<SolicitudDto> rechazarSolicitud(EvaluacionRequestDto request) {
        return CompletableFuture.supplyAsync(() -> {
            Instant inicio = Instant.now();
            LOGGER.info("Oficial {} intentando rechazar solicitud ID: {}", request.getOficialId(),
                    request.getSolicitudId()); // Línea dividida

            if (!securityService.esOficialAutorizado(request.getOficialId())) {
                LOGGER.warn("Acceso denegado para el oficial {}: No tiene permisos para "
                        + "rechazar solicitudes.", request.getOficialId()); // Línea dividida
                throw new AccesoDenegadoException("No tiene permisos para rechazar solicitudes");
            }

            CreditCardApplication application = solicitudRepository
                    .findById(UUID.fromString(request.getSolicitudId()))
                    .orElseThrow(() -> {
                        LOGGER.error("Solicitud no encontrada con ID: {}", request.getSolicitudId());
                        return new SolicitudNoEncontradaException(request.getSolicitudId());
                    });

            application.setStatus(EstadoSolicitud.RECHAZADA);

            solicitudRepository.save(application);
            LOGGER.info("Solicitud ID {} rechazada.", application.getId());

            // Notify about the status change
            notificationService.notifyChange(application);
            LOGGER.debug("Notificación enviada para la solicitud ID: {}.", application.getId());

            verificarTiempoRespuesta(inicio);

            return mapper.toDto(application);
        });
    }

    /**
     * CA10: Verificar tiempo de respuesta.
     * <p>
     * Este método verifica si el tiempo transcurrido desde el inicio de una operación
     * excede un umbral predefinido. Si lo excede, se registra una advertencia.
     * </p>
     *
     * @param inicio El {@link Instant} que marca el inicio de la operación.
     */
    private void verificarTiempoRespuesta(Instant inicio) {
        Duration duracion = Duration.between(inicio, Instant.now());
        if (duracion.getSeconds() > MAX_RESPONSE_SECONDS) {
            LOGGER.warn("⚠️ ADVERTENCIA: Tiempo de respuesta excedió {} segundos: {}s",
                    MAX_RESPONSE_SECONDS, duracion.getSeconds());
        }
    }
}
