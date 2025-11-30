package org.jala.university.application.service;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import org.jala.university.application.dto.AttachedDocumentDto;
import org.jala.university.application.dto.UserDto;
import org.jala.university.application.mapper.AttachedDocumentMapper;
import org.jala.university.application.mapper.UserMapper;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.enums.EstadoSolicitud;
import org.jala.university.domain.repository.SolicitudRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.jala.university.domain.enums.UserRole;

/**
 * Implementación de la interfaz {@link ApplicationService}.
 * <p>
 * Este servicio maneja la lógica de negocio relacionada con las solicitudes de tarjetas de crédito,
 * incluyendo la recuperación, guardado y gestión de notificaciones asociadas.
 * </p>
 *
 * @author Equipo de Desarrollo - Jala University
 * @version 1.0
 * @since 2024-01
 */
@Service
public class ApplicationServiceImpl implements ApplicationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ApplicationServiceImpl.class);

    /**
     * El límite inferior para el número aleatorio en la generación del número de solicitud.
     */
    private static final int RANDOM_NUMBER_ORIGIN = 100;

    /**
     * El límite superior para el número aleatorio en la generación del número de solicitud.
     */
    private static final int RANDOM_NUMBER_BOUND = 1000;

    private final SolicitudRepository solicitudRepository;
    private final CreditCardService creditCardService;
    private final NotificationService notificationService;
    private final UserService userService;
    private final UserMapper userMapper;
    private final AttachedDocumentMapper attachedDocumentMapper;

    /**
     * Construye un {@code ApplicationServiceImpl} con las dependencias necesarias.
     *
     * @param solicitudRepository    El repositorio para la persistencia de solicitudes.
     * @param creditCardService      El servicio para operaciones relacionadas con tarjetas de crédito.
     * @param notificationService    El servicio para manejar notificaciones.
     * @param userService            El servicio para operaciones relacionadas con usuarios.
     * @param userMapper             El mapeador para entidades y DTOs de usuario.
     * @param attachedDocumentMapper El mapeador para entidades y DTOs de documentos adjuntos.
     */
    @Autowired
    public ApplicationServiceImpl(
            SolicitudRepository solicitudRepository,
            CreditCardService creditCardService,
            NotificationService notificationService,
            UserService userService,
            UserMapper userMapper,
            AttachedDocumentMapper attachedDocumentMapper) {
        this.solicitudRepository = solicitudRepository;
        this.creditCardService = creditCardService;
        this.notificationService = notificationService;
        this.userService = userService;
        this.userMapper = userMapper;
        this.attachedDocumentMapper = attachedDocumentMapper;
    }

    /**
     * Recupera todas las solicitudes de tarjeta de crédito para un ID de usuario dado.
     *
     * @param userId El identificador único del usuario.
     * @return Una lista de objetos {@link CreditCardApplication}.
     */
    @Override
    @Transactional(readOnly = true)
    public List<CreditCardApplication> getApplicationsByUserId(UUID userId) {
        LOGGER.debug("Attempting to retrieve all applications for user ID: {}", userId);
        List<CreditCardApplication> applications = solicitudRepository.findByUserId(userId);
        LOGGER.info("Found {} applications for user ID: {}", applications.size(), userId);
        return applications;
    }

    /**
     * Retrieves a single credit card application for a given user ID.
     * This method assumes a user has at most one active application at a time.
     *
     * @param userId The unique identifier of the user.
     * @return A single {@link CreditCardApplication} object, or null if not found.
     */
    @Override
    @Transactional(readOnly = true)
    public CreditCardApplication getApplicationByUserId(UUID userId) {
        LOGGER.debug("Attempting to retrieve single application for user ID: {}", userId);
        // Assuming a user has at most one active application at a time,
        // or we return the first one found.
        return solicitudRepository.findByUserId(userId).stream().findFirst().orElse(null);
    }

    /**
     * Recupera todas las solicitudes de tarjeta de crédito pendientes para un ID de usuario dado.
     * Una solicitud pendiente es aquella que ha sido enviada pero aún no ha sido aprobada o rechazada.
     *
     * @param userId El identificador único del usuario.
     * @return Una lista de objetos {@link CreditCardApplication} con estado pendiente.
     */
    @Override
    @Transactional(readOnly = true)
    public List<CreditCardApplication> getPendingApplicationsByUserId(UUID userId) {
        LOGGER.debug("Attempting to retrieve pending applications for user ID: {}", userId);
        List<EstadoSolicitud> pendingStatuses = Arrays.asList(
                EstadoSolicitud.PENDIENTE, EstadoSolicitud.ENVIADA, EstadoSolicitud.EN_REVISION);

        List<CreditCardApplication> pendingApplications = solicitudRepository.findByUserId(userId).stream()
                .filter(app -> pendingStatuses.contains(app.getStatus()))
                .collect(Collectors.toList());

        LOGGER.info("Found {} pending applications for user ID: {}", pendingApplications.size(), userId);
        return pendingApplications;
    }

    /**
     * Guarda una solicitud, genera un número de solicitud si es necesario y envía notificaciones.
     *
     * @param application El objeto {@link CreditCardApplication} a guardar.
     * @return El objeto {@link CreditCardApplication} guardado, potencialmente con ID o estado actualizados.
     */
    @Override
    @Transactional
    public CreditCardApplication saveApplication(CreditCardApplication application) {
        LOGGER.info("Saving application for user ID: {}", application.getUserId());

        if (application.getRequestNumber() == null || application.getRequestNumber().isEmpty()) {
            application.setRequestNumber(generateRequestNumber());
        }

        List<AttachedDocumentDto> documentDtos = application.getAttachedDocuments().stream()
                .map(attachedDocumentMapper::mapTo)
                .collect(Collectors.toList());

        CreditCardApplication savedApplication = creditCardService.saveWithDocuments(application, documentDtos);
        LOGGER.debug("Application saved successfully with ID: {}", savedApplication.getId());

        notificationService.createNotification(
                savedApplication.getUserId(),
                "Tu solicitud ha sido enviada.",
                savedApplication.getId());

        List<UserDto> creditOfficersDto = userService.getUsersByRole(UserRole.OFICIAL_CREDITO);
        for (UserDto officerDto : creditOfficersDto) {
            notificationService.createNotification(
                    officerDto.getId(),
                    "Nueva solicitud pendiente de revisión.",
                    savedApplication.getId());
        }

        return savedApplication;
    }

    /**
     * Recupera una solicitud de tarjeta de crédito por su identificador único.
     *
     * @param id El identificador único de la solicitud.
     * @return Un {@link Optional} con la {@link CreditCardApplication} si se encuentra.
     */
    @Override
    @Transactional(readOnly = true)
    public Optional<CreditCardApplication> getApplicationById(UUID id) {
        LOGGER.debug("Attempting to retrieve application by ID: {}", id);
        Optional<CreditCardApplication> application = solicitudRepository.findById(id);
        if (application.isPresent()) {
            LOGGER.info("Application found with ID: {}", id);
        } else {
            LOGGER.warn("Application not found with ID: {}", id);
        }
        return application;
    }

    /**
     * Genera un número de solicitud único y legible para humanos.
     *
     * @return Una cadena única que representa el número de solicitud.
     */
    private String generateRequestNumber() {
        long timestamp = Instant.now().getEpochSecond();
        int randomNum = ThreadLocalRandom.current().nextInt(RANDOM_NUMBER_ORIGIN, RANDOM_NUMBER_BOUND);
        return "REQ-" + timestamp + "-" + randomNum;
    }
}
