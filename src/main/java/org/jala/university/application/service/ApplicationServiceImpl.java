package org.jala.university.application.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import org.jala.university.application.mapper.UserMapper;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.enums.EstadoSolicitud;
import org.jala.university.domain.repository.CreditCardApplicationRepository;
import org.jala.university.domain.repository.SolicitudRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    private final CreditCardApplicationRepository applicationRepository;
    private final CreditCardApplicationService creditCardApplicationService;
    private final NotificationService notificationService;
    private final UserService userService;
    private final UserMapper userMapper;
    private final EntityManager entityManager;

    /**
     * Construye un {@code ApplicationServiceImpl} con las dependencias necesarias.
     *
     * @param solicitudRepository    El repositorio para la persistencia de solicitudes.
     * @param applicationRepository  El repositorio para la persistencia de solicitudes de tarjeta de crédito.
     * @param creditCardApplicationService El servicio para operaciones relacionadas con
     *                                     solicitudes de tarjetas de crédito.
     * @param notificationService    El servicio para manejar notificaciones.
     * @param userService            El servicio para operaciones relacionadas con usuarios.
     * @param userMapper             El mapeador para entidades y DTOs de usuario.
     * @param entityManager          El gestor de entidades de JPA.
     */
    @Autowired
    public ApplicationServiceImpl(
            SolicitudRepository solicitudRepository,
            CreditCardApplicationRepository applicationRepository,
            CreditCardApplicationService creditCardApplicationService,
            NotificationService notificationService,
            UserService userService,
            UserMapper userMapper,
            EntityManager entityManager) {
        this.solicitudRepository = solicitudRepository;
        this.applicationRepository = applicationRepository;
        this.creditCardApplicationService = creditCardApplicationService;
        this.notificationService = notificationService;
        this.userService = userService;
        this.userMapper = userMapper;
        this.entityManager = entityManager;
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
     * Saves a credit card application and returns the managed entity
     * to ensure all fields including version are properly initialized.
     * Uses the application repository which extends JpaRepository for flush capability.
     *
     * @param application the application entity to save
     * @return the fully managed application entity with version initialized
     * @throws EntityNotFoundException if application cannot be found after save
     */
    @Override
    @Transactional
    public CreditCardApplication saveApplication(CreditCardApplication application) {
        CreditCardApplication savedApplication = applicationRepository.save(application);
        // Use entityManager to flush the persistence context to the database
        entityManager.flush();
        return applicationRepository.findById(savedApplication.getId())
                .orElseThrow(() -> new EntityNotFoundException(
                    "Application not found after save with ID: " + savedApplication.getId()));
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
