package org.jala.university.application.service;

import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.jala.university.application.dto.AttachedDocumentDto;
import org.jala.university.application.dto.UserDto;
import org.jala.university.application.mapper.AttachedDocumentMapper;
import org.jala.university.domain.entity.AttachedDocument;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.enums.EstadoSolicitud;
import org.jala.university.domain.enums.OperationType;
import org.jala.university.domain.enums.UserRole;
import org.jala.university.infrastructure.persistence.dao.CreditCardApplicationDAO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación del servicio para la gestión de solicitudes de tarjeta de crédito.
 * Proporciona la lógica de negocio para procesar solicitudes, incluyendo la validación,
 * cálculo de límites y la gestión de documentos adjuntos.
 *
 * @author Equipo de Desarrollo - Jala University
 * @version 1.0
 * @since 2024-01
 */
@Service
public class CreditCardApplicationServiceImpl
        implements CreditCardApplicationService, ApplicationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(CreditCardApplicationServiceImpl.class);

    private static final double CREDIT_PERCENTAGE = 0.4;
    private static final int UNIQUE_PART_LENGTH = 6;

    private final EntityManager entityManager;
    private final AuditService auditService;
    private final DocumentStorageService documentStorageService;
    private final AttachedDocumentMapper attachedDocumentMapper;
    private final NotificationService notificationService;
    private final CreditCardApplicationDAO creditCardApplicationDAO;
    private final AttachedDocumentService attachedDocumentService;
    private final UserService userService;

    /**
     * Constructor para CreditCardApplicationServiceImpl.
     *
     * @param entityManager El EntityManager para operaciones de persistencia.
     * @param auditService El servicio de auditoría para registrar eventos.
     * @param documentStorageService el servicio de almacenamiento de documentos
     * @param attachedDocumentMapper el mapper de documentos adjuntos
     * @param notificationService El servicio de notificación.
     * @param creditCardApplicationDAO El DAO para operaciones de persistencia
     *                                        de CreditCardApplication.
     * @param attachedDocumentService El servicio para la gestión de documentos adjuntos.
     * @param userService El servicio para obtener información de usuarios.
     */
    @SuppressWarnings("checkstyle:parameternumber") // Suppress for this constructor
    public CreditCardApplicationServiceImpl(
        final EntityManager entityManager,
        final AuditService auditService,
        final DocumentStorageService documentStorageService,
        final AttachedDocumentMapper attachedDocumentMapper,
        final NotificationService notificationService,
        final CreditCardApplicationDAO creditCardApplicationDAO,
        final AttachedDocumentService attachedDocumentService,
        final UserService userService) {
        this.entityManager = entityManager;
        this.auditService = auditService;
        this.documentStorageService = documentStorageService;
        this.attachedDocumentMapper = attachedDocumentMapper;
        this.notificationService = notificationService;
        this.creditCardApplicationDAO = creditCardApplicationDAO;
        this.attachedDocumentService = attachedDocumentService;
        this.userService = userService;
    }

    /**
     * Envía una solicitud de tarjeta de crédito para su procesamiento.
     *
     * @param application La solicitud de tarjeta de crédito a enviar.
     * @return La solicitud de tarjeta de crédito enviada.
     */
    @Override
    @Transactional
    public CreditCardApplication submitRequest(final CreditCardApplication application) {
        application.setSubmittedAt(LocalDateTime.now());
        application.setRequestNumber(generateRequestNumber(application.getSubmittedAt()));
        application.setStatus(EstadoSolicitud.ENVIADA);

        CreditCardApplication savedApplication = creditCardApplicationDAO.save(application);
        auditService.registerLog("SYSTEM", LocalDateTime.now(),
                OperationType.CREAR_SOLICITUD, savedApplication.getId().toString());

        LOGGER.debug("submitRequest: Application saved. ID: {}, UserID: {}",
                savedApplication.getId(), savedApplication.getUserId());

        // Notificación para el usuario que envió la solicitud
        String userMessage = String.format(
            "Su solicitud de tarjeta de crédito (Número: %s) ha sido enviada y está en revisión.",
            savedApplication.getRequestNumber());
        LOGGER.debug("submitRequest: Calling createNotificationToUser for user {} with message: {}",
                savedApplication.getUserId(), userMessage);
        notificationService.createNotificationToUser(savedApplication.getUserId(), userMessage,
            savedApplication.getId());

        // Notificación para todos los oficiales de crédito
        String officerMessage = String.format(
            "Nueva solicitud de tarjeta de crédito (Número: %s) enviada por el usuario %s. "
                + "Requiere revisión.",
            savedApplication.getRequestNumber(), savedApplication.getFullName());
        LOGGER.debug("submitRequest: Calling createNotificationToRole for OFICIAL_CREDITO with message: {}",
                officerMessage);
        notificationService.createNotificationToRole(UserRole.OFICIAL_CREDITO, officerMessage,
            savedApplication.getId());
        LOGGER.debug("submitRequest: Notifications triggered for submitted application: {}", savedApplication.getId());

        return savedApplication;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CreditCardApplication saveWithDocuments(CreditCardApplication application,
        List<AttachedDocumentDto> documents) {
        // 1. Guardar la solicitud principal
        CreditCardApplication savedApplication = creditCardApplicationDAO.save(application);

        // 2. Procesar y guardar documentos si existen
        if (documents != null && !documents.isEmpty()) {
            for (AttachedDocumentDto documentDto : documents) {
                try {
                    // Create AttachedDocument entity from DTO
                    AttachedDocument document = attachedDocumentMapper.toEntity(documentDto);
                    // Set the managed CreditCardApplication entity
                    document.setSolicitud(savedApplication);

                    // Call the updated service method
                    attachedDocumentService.saveDocumentForApplication(
                        savedApplication, // Pass the managed CreditCardApplication
                        document          // Pass the AttachedDocument entity
                    );
                } catch (Exception e) { // Catch generic Exception for now, refine later if needed
                    LOGGER.error("Error saving document: {}", documentDto.getFileName(), e);
                    // Manejar la excepción, por ejemplo, lanzando una excepción personalizada
                }
            }
        }

        return savedApplication;
    }

    /**
     * Busca una solicitud de tarjeta de crédito por su identificador único.
     *
     * @param id El ID de la solicitud a buscar.
     * @return Un Optional que contiene la solicitud encontrada, o vacío si no se encuentra.
     */
    @Override
    public Optional<CreditCardApplication> findById(final UUID id) {
        return creditCardApplicationDAO.findById(id);
    }

    /**
     * Valida el límite de crédito solicitado contra el límite máximo permitido.
     *
     * @param requested El límite de crédito solicitado por el usuario.
     * @param max El límite de crédito máximo permitido.
     * @return true si el límite solicitado es válido, false en caso contrario.
     */
    @Override
    public boolean validateCreditLimit(final double requested, final double max) {
        return requested <= max;
    }

    /**
     * Calcula el límite de crédito máximo basado en el ingreso mensual.
     *
     * @param salary El ingreso mensual del solicitante.
     * @return El límite de crédito máximo calculado.
     */
    @Override
    public double calculateMaxLimit(final double salary) {
        if (salary <= 0) {
            throw new IllegalArgumentException("Monthly income must be greater than zero.");
        }
        return salary * CREDIT_PERCENTAGE;
    }

    /**
     * Actualiza una solicitud de tarjeta de crédito existente.
     *
     * @param application La aplicación con los detalles actualizados.
     * @return La solicitud de tarjeta de crédito actualizada.
     */
    @Override
    @Transactional
    public CreditCardApplication updateCreditCardApplication(final CreditCardApplication application) {
        return creditCardApplicationDAO.update(application);
    }

    /**
     * Actualiza una solicitud de tarjeta de crédito con un ID de usuario específico.
     *
     * @param application La solicitud de tarjeta de crédito a actualizar.
     * @param userId El ID del usuario asociado con la solicitud.
     */
    @Override
    public void updateApplication(final CreditCardApplication application, final UUID userId) {
        application.setUserId(userId);
        creditCardApplicationDAO.update(application);
    }

    /**
     * Genera un número de solicitud único basado en la fecha de envío y un UUID.
     *
     * @param submissionDate La fecha y hora de envío de la solicitud.
     * @return Un String que representa el número de solicitud generado.
     */
    private String generateRequestNumber(final LocalDateTime submissionDate) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String datePart = submissionDate.format(formatter);
        String uniquePart = UUID.randomUUID().toString().substring(0, UNIQUE_PART_LENGTH).toUpperCase();
        return String.format("SOL-%s-%s", datePart, uniquePart);
    }

    // --- Implementations for ApplicationService methods ---

    /**
     * Saves a credit card application. If the application has an ID, it updates
     * the existing application; otherwise, it creates a new one.
     *
     * <p>This method is designed for extension. When extending this method:
     * <ul>
     *   <li>Call {@code super.saveApplication()} to maintain the base persistence logic.</li>
     *   <li>Add business validations before persisting.</li>
     *   <li>Implement specific JPA exception handling.</li>
     *   <li>Consider transactions and entity states.</li>
     * </ul>
     *
     * @param application The application to save.
     * @param userId The ID of the user submitting the application.
     * @return The saved application.
     */
    @Override
    @Transactional
    public CreditCardApplication saveApplication(CreditCardApplication application, UUID userId) {
        application.setUserId(userId);
        if (application.getId() == null) {
            application.setSubmittedAt(LocalDateTime.now());
            application.setRequestNumber(generateRequestNumber(application.getSubmittedAt()));
            application.setStatus(EstadoSolicitud.PENDIENTE); // Default status for new applications
        }
        return creditCardApplicationDAO.save(application);
    }

    /**
     * Retrieves an application by its unique identifier.
     *
     * <p>This method is designed for extension. When extending this method:
     * <ul>
     *   <li>Call {@code super.getApplicationById()} to maintain the base retrieval logic.</li>
     *   <li>Add caching logic to improve performance.</li>
     *   <li>Implement security or permission validations.</li>
     * </ul>
     *
     * @param id The UUID of the application.
     * @return An Optional containing the application if found.
     */
    @Override
    public Optional<CreditCardApplication> getApplicationById(UUID id) {
        return creditCardApplicationDAO.findById(id);
    }

    /**
     * Retrieves all applications for a specific user.
     *
     * <p>This method is designed for extension. When extending this method:
     * <ul>
     *   <li>Call {@code super.getApplicationsByUserId()} to maintain the base filtering logic.</li>
     *   <li>Add additional filtering criteria.</li>
     *   <li>Implement pagination or sorting logic.</li>
     * </ul>
     *
     * @param userId The ID of the user.
     * @return List of applications for the user.
     */
    @Override
    public List<CreditCardApplication> getApplicationsByUserId(UUID userId) {
        return creditCardApplicationDAO.findByUserId(userId);
    }

    /**
     * Retrieves pending applications for a specific user.
     *
     * <p>This method is designed for extension. When extending this method:
     * <ul>
     *   <li>Call {@code super.getPendingApplicationsByUserId()} to maintain the base filtering logic.</li>
     *   <li>Add additional filtering criteria.</li>
     * </ul>
     *
     * @param userId The ID of the user.
     * @return List of pending applications.
     */
    @Override
    public List<CreditCardApplication> getPendingApplicationsByUserId(UUID userId) {
        return creditCardApplicationDAO.findPendingByUserId(userId);
    }

    /**
     * Updates the status of an application.
     *
     * <p>This method is designed for extension. When extending this method:
     * <ul>
     *   <li>Call {@code super.updateApplicationStatus()} to maintain the base status update logic.</li>
     *   <li>Add state transition validations before updating.</li>
     * </ul>
     *
     * @param applicationId The ID of the application.
     * @param status The new status.
     * @param actingUserId The ID of the user performing the action (e.g., Credit Officer).
     * @return The updated application.
     */
    @Override
    @Transactional
    public CreditCardApplication updateApplicationStatus(UUID applicationId, String status, UUID actingUserId) {
        return creditCardApplicationDAO.findById(applicationId).map(application -> {
            EstadoSolicitud oldStatus = application.getStatus();
            EstadoSolicitud newStatus = EstadoSolicitud.valueOf(status);
            application.setStatus(newStatus);
            CreditCardApplication updatedApplication = creditCardApplicationDAO.update(application);

            LOGGER.debug("updateApplicationStatus: Application updated. ID: {}, UserID: {}, New Status: {}",
                    updatedApplication.getId(), updatedApplication.getUserId(), newStatus.name());
            LOGGER.debug("updateApplicationStatus: Attempting to send notifications for application status update: {}",
                    updatedApplication.getId());
            // Notificación para el usuario de la solicitud
            String userMessage = String.format(
                "El estado de su solicitud de tarjeta de crédito (Número: %s) ha cambiado a: %s.",
                updatedApplication.getRequestNumber(), newStatus.name());
            LOGGER.debug("updateApplicationStatus: Calling createNotificationToUser for user {} with message: {}",
                    updatedApplication.getUserId(), userMessage);
            notificationService.createNotificationToUser(updatedApplication.getUserId(), userMessage,
                updatedApplication.getId());

            // Notificación para todos los oficiales de crédito
            String actingUserName = "Oficial de Crédito Desconocido";
            if (actingUserId != null) { // Null check for actingUserId
                UserDto actingUser = userService.getUserById(actingUserId);
                if (actingUser != null) {
                    actingUserName = actingUser.getFirstName() + " " + actingUser.getLastName();
                }
            }
            String officerMessage = String.format(
                "El %s ha cambiado el estado de la solicitud (Número: %s) del usuario %s a: %s.",
                actingUserName, updatedApplication.getRequestNumber(),
                updatedApplication.getFullName(), newStatus.name());
            LOGGER.debug("updateApplicationStatus: Calling createNotificationToRole "
                          +  "for OFICIAL_CREDITO with message: {}", officerMessage);
            notificationService.createNotificationToRole(UserRole.OFICIAL_CREDITO, officerMessage,
                updatedApplication.getId());
            LOGGER.debug("updateApplicationStatus: Notifications triggered for application status update: {}",
                    updatedApplication.getId());

            return updatedApplication;
        }).orElseThrow(() -> new IllegalArgumentException("Application not found with ID: " + applicationId));
    }

    /**
     * Deletes an application by its ID.
     *
     * <p>This method is designed for extension. When extending this method:
     * <ul>
     *   <li>Call {@code super.deleteApplication()} to maintain the base deletion logic.</li>
     *   <li>Add auditing or logging logic before deletion.</li>
     * </ul>
     *
     * @param applicationId The ID of the application to delete.
     * @return true if deletion was successful, false otherwise.
     */
    @Override
    @Transactional
    public boolean deleteApplication(UUID applicationId) {
        if (creditCardApplicationDAO.findById(applicationId).isPresent()) {
            return creditCardApplicationDAO.deleteById(applicationId);
        }
        return false;
    }
}
