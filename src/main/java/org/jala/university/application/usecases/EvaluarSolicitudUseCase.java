package org.jala.university.application.usecases;

import org.jala.university.application.dto.EvaluacionRequestDto;
import org.jala.university.application.dto.SolicitudDto;
import org.jala.university.application.services.NotificationService;
import org.jala.university.application.services.SecurityService;
import org.jala.university.domain.entities.Solicitud;
import org.jala.university.domain.enums.EstadoSolicitud;
import org.jala.university.domain.exceptions.AccesoDenegadoException;
import org.jala.university.domain.exceptions.SolicitudNoEncontradaException;
import org.jala.university.domain.repositories.SolicitudRepository;
import org.jala.university.domain.valueobjects.Money;
import org.jala.university.domain.valueobjects.OficialId;
import org.jala.university.domain.valueobjects.SolicitudId;
import org.jala.university.infrastructure.mappers.SolicitudMapper;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * HU7: Caso de Uso - Evaluar Solicitud de Tarjeta de Crédito.
 */
public class EvaluarSolicitudUseCase {

    private static final int MAX_RESPONSE_SECONDS = 3;

    private final SolicitudRepository solicitudRepository;
    private final SecurityService securityService;
    private final NotificationService notificationService;
    private final SolicitudMapper mapper;

    public EvaluarSolicitudUseCase(SolicitudRepository solicitudRepository,
                                   SecurityService securityService,
                                   NotificationService notificationService,
                                   SolicitudMapper mapper) {
        this.solicitudRepository = solicitudRepository;
        this.securityService = securityService;
        this.notificationService = notificationService;
        this.mapper = mapper;
    }

    /**
     * HU7 - CA1: Obtener lista de solicitudes en revisión.
     * @param oficialId el ID del oficial.
     * @return una lista de solicitudes en revisión.
     */
    public CompletableFuture<List<SolicitudDto>> obtenerSolicitudesEnRevision(String oficialId) {
        return CompletableFuture.supplyAsync(() -> {
            Instant inicio = Instant.now();

            if (!securityService.esOficialAutorizado(oficialId)) {
                throw new AccesoDenegadoException("No tiene permisos para evaluar solicitudes");
            }

            List<Solicitud> solicitudes = solicitudRepository.findByEstado(EstadoSolicitud.EN_REVISION);

            verificarTiempoRespuesta(inicio);

            return solicitudes.stream()
                    .map(mapper::toDto)
                    .collect(Collectors.toList());
        });
    }

    /**
     * HU7 - CA4, CA5: Aprobar solicitud.
     * @param request el DTO con la información de la evaluación.
     * @return la solicitud aprobada.
     */
    public CompletableFuture<SolicitudDto> aprobarSolicitud(EvaluacionRequestDto request) {
        return CompletableFuture.supplyAsync(() -> {
            Instant inicio = Instant.now();

            if (!securityService.esOficialAutorizado(request.getOficialId())) {
                throw new AccesoDenegadoException("No tiene permisos para aprobar solicitudes");
            }

            Solicitud solicitud = solicitudRepository
                    .findById(new SolicitudId(request.getSolicitudId()))
                    .orElseThrow(() -> new SolicitudNoEncontradaException(request.getSolicitudId()));

            Money limiteCredito = new Money(request.getLimiteCredito());
            OficialId oficialId = new OficialId(request.getOficialId());
            solicitud.aprobar(limiteCredito, oficialId);

            solicitudRepository.save(solicitud);
            notificationService.notificarAprobacion(solicitud);

            verificarTiempoRespuesta(inicio);

            return mapper.toDto(solicitud);
        });
    }

    /**
     * HU7 - CA4, CA6: Rechazar solicitud.
     * @param request el DTO con la información de la evaluación.
     * @return la solicitud rechazada.
     */
    public CompletableFuture<SolicitudDto> rechazarSolicitud(EvaluacionRequestDto request) {
        return CompletableFuture.supplyAsync(() -> {
            Instant inicio = Instant.now();

            if (!securityService.esOficialAutorizado(request.getOficialId())) {
                throw new AccesoDenegadoException("No tiene permisos para rechazar solicitudes");
            }

            Solicitud solicitud = solicitudRepository
                    .findById(new SolicitudId(request.getSolicitudId()))
                    .orElseThrow(() -> new SolicitudNoEncontradaException(request.getSolicitudId()));

            OficialId oficialId = new OficialId(request.getOficialId());
            solicitud.rechazar(request.getComentarios(), oficialId);

            solicitudRepository.save(solicitud);
            notificationService.notificarRechazo(solicitud);

            verificarTiempoRespuesta(inicio);

            return mapper.toDto(solicitud);
        });
    }

    /**
     * CA10: Verificar tiempo de respuesta < 3 segundos.
     * @param inicio el instante de inicio.
     */
    private void verificarTiempoRespuesta(Instant inicio) {
        Duration duracion = Duration.between(inicio, Instant.now());
        if (duracion.getSeconds() > MAX_RESPONSE_SECONDS) {
            System.err.println("⚠️ ADVERTENCIA: Tiempo de respuesta excedió 3 segundos: "
                    + duracion.getSeconds() + "s");
        }
    }
}
