package org.jala.university.application.service;

import jakarta.persistence.EntityManager;
import org.jala.university.application.dto.UpdateResultDTO;
import org.jala.university.application.dto.ValidationError;
import org.jala.university.application.dto.ValidationResult;
import org.jala.university.domain.entity.AttachedDocument;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.entity.OperationType;
import org.jala.university.domain.entity.SectionType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service implementation for managing credit card applications.
 * This class provides the business logic for various operations related to credit card applications,
 * including validation, submission, and updates.
 */
@Service
public class CreditCardServiceImpl implements CreditCardService {

    private static final Logger LOGGER = LoggerFactory.getLogger(CreditCardServiceImpl.class);

    private final EntityManager entityManager;
    private final AuditService auditService;
    // Inyectar el servicio de almacenamiento
    private final CreditCardService.DocumentStorageService documentStorageService;
    private static final double CREDIT_PERCENTAGE = 0.4;
    private static final int UNIQUE_PART_LENGTH = 6;
    private static final long NANOS_TO_MILLIS = 1_000_000L;

    /**
     * Constructs a new {@code CreditCardServiceImpl}.
     *
     * @param entityManager The JPA {@link EntityManager} for database operations.
     * @param auditService The {@link AuditService} for logging audit events.
     * @param documentStorageService The {@link DocumentStorageService} for storing documents.
     */
    public CreditCardServiceImpl(
            EntityManager entityManager,
            AuditService auditService,
            CreditCardService.DocumentStorageService documentStorageService) {
        this.entityManager = entityManager;
        this.auditService = auditService;
        this.documentStorageService = documentStorageService;
    }

    /**
     * Validates the preliminary steps of a credit card application.
     * This is typically used for checks before the full submission process.
     *
     * @param application The {@link CreditCardApplication} to validate.
     * @return A {@link ValidationResult} indicating whether the application has been started.
     */
    @Override
    public ValidationResult validatePreviousSteps(CreditCardApplication application) {
        if (application == null || !application.isStarted()) {
            return ValidationResult.failure("Debe iniciar la solicitud antes de enviarla.");
        }
        return ValidationResult.success();
    }

    /**
     * Submits a credit card application after performing comprehensive validation.
     * If validation passes, the application is persisted to the database and an audit log is registered.
     *
     * @param application The {@link CreditCardApplication} to submit.
     * @return An {@link UpdateResultDTO} indicating the success or failure of the submission.
     */
    @Override
    public UpdateResultDTO submitRequest(CreditCardApplication application) {
        long startTime = System.nanoTime();
        LOGGER.info("Attempting to submit credit card application for requestId: {}",
                application.getRequestId());

        // Validaciones de formulario y estado general
        List<ValidationError> errors = collectValidationErrors(application);
        if (!errors.isEmpty()) {
            String errorMessage = "No se puede enviar la solicitud. "
                    + "Falta completar las siguientes secciones:\n"
                    + errors.stream()
                          .map(ValidationError::getMessage)
                          .collect(Collectors.joining("\n- ", "- ", ""));
            long duration = (System.nanoTime() - startTime) / NANOS_TO_MILLIS;
            LOGGER.warn("Submit request validation failed for requestId: {}. Duration: {} ms. Errors: {}",
                    application.getRequestId(), duration, errorMessage);
            auditService.registerLog("SYSTEM", LocalDateTime.now(),
                    OperationType.APPLICATION_FAILED, application.getRequestId().toString());
            return new UpdateResultDTO(false, errorMessage);
        }

        // Si todas las validaciones pasan, se prepara la aplicación para guardar
        application.setSubmissionDate(LocalDateTime.now());
        application.setRequestNumber(generateRequestNumber(application.getSubmissionDate()));
        application.setStatus("EN_REVISION");
        application.setEnviada(true); // Set to true upon successful submission

        // La persistencia se realizará a través de saveWithDocuments,
        // que será llamado desde FormularioController si submitRequest es exitoso.
        // Este método solo valida y prepara el objeto.

        String successMessage = String.format(
                "Solicitud preparada para envío. Su número de solicitud es: %s",
                application.getRequestNumber()
        );

        long duration = (System.nanoTime() - startTime) / NANOS_TO_MILLIS;
        LOGGER.info("Submit request (validation only) completed successfully for requestId: {}. Duration: {} ms.",
                application.getRequestId(), duration);

        return new UpdateResultDTO(true, successMessage);
    }

    /**
     * Guarda la aplicación junto con sus documentos en una sola transacción.
     *
     * @param application La {@link CreditCardApplication} a guardar.
     * @return La {@link CreditCardApplication} guardada con sus documentos.
     */
    @Override
    @Transactional // Asegura que la operación sea transaccional
    public CreditCardApplication saveWithDocuments(CreditCardApplication application) {
        LOGGER.info("Saving application with {} documents for requestId: {}",
                 application.getAttachedDocuments() != null ? application.getAttachedDocuments().size() : 0,
                 application.getRequestId());

        // Log the userId before saving documents
        LOGGER.info("Before saving documents - Application ID: {}, User ID: {}",
                application.getRequestId(), application.getUserId());

        // --- START FIX ---
        // First, process documents to populate urlStorage before merging the application.
        // This ensures that when the application is merged, the AttachedDocument entities
        // already have their non-null urlStorage field set.
        if (application.getAttachedDocuments() != null) {
            for (AttachedDocument document : application.getAttachedDocuments()) {
                // Set clienteId from the application's userId
                document.setClienteId(application.getUserId());
                // Only store if fileContent is present (meaning it's a new upload)
                // and urlStorage is not already set (to avoid re-storing existing documents)
                if (document.getFileContent() != null && document.getUrlStorage() == null) {
                    // Set document size before storing
                    document.setDocumentSize((long) document.getFileContent().length);
                    try {
                        Path storedPath = documentStorageService.store(
                                application.getRequestId(),
                                document.getDocumentType(),
                                document.getDocumentFormat(),
                                document.getFileName(),
                                document.getFileContent(),
                                document.getUploadedAt()
                        );
                        document.setUrlStorage(storedPath.toString());
                        document.setFileContent(null); // Clear transient content after storing
                    } catch (Exception e) {
                        LOGGER.error("Failed to store document {} for application {}: {}",
                                document.getFileName(), application.getRequestId(), e.getMessage(), e);
                        throw new RuntimeException("Error al guardar el documento: " + document.getFileName(), e);
                    }
                }
            }
        }
        // --- END FIX ---

        // Now, persist/merge the application.
        // The cascade will handle the AttachedDocuments which now have urlStorage set.
        if (application.getRequestId() == null) {
            entityManager.persist(application);
        } else {
            // Ensure the managed entity is used for further operations
            application = entityManager.merge(application);
        }

        LOGGER.info("Application saved successfully with ID: {} and {} documents.",
                 application.getRequestId(), application.getAttachedDocuments().size());

        auditService.registerLog(
                "USR-1045", // Mock user ID
                application.getSubmittedAt() != null ? application.getSubmittedAt() : LocalDateTime.now(),
                OperationType.APPLICATION_SUBMITTED,
                application.getRequestNumber());

        return application;
    }

    /**
     * Collects all validation errors for a given credit card application by checking various fields.
     *
     * @param application The {@link CreditCardApplication} to validate.
     * @return A list of {@link ValidationError} objects, or an empty list if no errors are found.
     */
    @Override
    public List<ValidationError> collectValidationErrors(CreditCardApplication application) {
        List<ValidationError> errors = new ArrayList<>();

        if (application.getDocumentType() == null || application.getDocumentType().isBlank()) {
            errors.add(new ValidationError(SectionType.FORM_DATA, "Tipo de documento es requerido."));
        }
        if (application.getDocumentNumber() == null || application.getDocumentNumber().isBlank()) {
            errors.add(new ValidationError(SectionType.FORM_DATA, "Número de documento es requerido."));
        }
        if (application.getFullName() == null || application.getFullName().isBlank()) {
            errors.add(new ValidationError(SectionType.FORM_DATA, "Nombre completo es requerido."));
        }
        if (application.getDateOfBirth() == null) {
            errors.add(new ValidationError(SectionType.FORM_DATA, "Fecha de nacimiento es requerida."));
        }
        if (application.getPhoneNumber() == null || application.getPhoneNumber().isBlank()) {
            errors.add(new ValidationError(SectionType.FORM_DATA, "Número de teléfono es requerido."));
        }
        if (application.getAddressStreet() == null || application.getAddressStreet().isBlank()) {
            errors.add(new ValidationError(SectionType.FORM_DATA, "Calle de la dirección es requerida."));
        }
        if (application.getEmploymentStatus() == null || application.getEmploymentStatus().isBlank()) {
            errors.add(new ValidationError(SectionType.FORM_DATA, "Situación laboral es requerida."));
        }
        if (application.getMonthlyIncome() == null || application.getMonthlyIncome() <= 0) {
            errors.add(new ValidationError(SectionType.FORM_DATA,
                    "Ingreso mensual es requerido y debe ser mayor a 0."));
        }
        if (application.getAttachedDocuments() == null || application.getAttachedDocuments().isEmpty()) {
            errors.add(new ValidationError(SectionType.DOCUMENTS, "Debe adjuntar todos los documentos requeridos."));
        }
        if (!application.isTermsAccepted()) {
            errors.add(new ValidationError(SectionType.FORM_DATA,
                    "Debe aceptar los términos y condiciones."));
        }
        if (!application.isDataProcessingConsent()) {
            errors.add(new ValidationError(SectionType.FORM_DATA,
                    "Debe aceptar el tratamiento de datos personales."));
        }

        if (!application.isDocumentsAttached()) {
            errors.add(new ValidationError(SectionType.DOCUMENTS, "Debe adjuntar todos los documentos requeridos."));
        }

        if (application.getCreditLimit() == null || application.getCreditLimit() <= 0) {
            errors.add(new ValidationError(SectionType.CREDIT_LIMIT,
                    "Debe calcular y validar el límite de crédito."));
        }

        if (!errors.isEmpty()) {
            LOGGER.warn("Validation errors found for requestId {}: {}",
                    application.getRequestId(),
                    errors.stream().map(ValidationError::getMessage)
                            .collect(Collectors.joining(", ")));
        }
        return errors;
    }

    /**
     * Updates the status of a credit card application to "EN_REVISION".
     *
     * @param requestId The unique identifier of the credit card application.
     * @return An {@link UpdateResultDTO} indicating the success or failure of the status update.
     */
    @Override
    @Transactional
    public UpdateResultDTO updateRequestStatusToReview(UUID requestId) {
        LOGGER.info("Attempting to update request status to review for requestId: {}", requestId);
        CreditCardApplication application = entityManager.find(CreditCardApplication.class, requestId);
        if (application == null) {
            LOGGER.warn("Request not found for status update: {}", requestId);
            auditService.registerLog("SYSTEM", LocalDateTime.now(),
                    OperationType.APPLICATION_FAILED, requestId.toString());
            return new UpdateResultDTO(false, "Solicitud no encontrada.");
        }

        if (application.isEnviada()) {
            return new UpdateResultDTO(false, "No se puede actualizar el estado de una solicitud ya enviada.");
        }

        application.setStatus("EN_REVISION");
        entityManager.merge(application);
        LOGGER.info("Request status updated to EN_REVISION for requestId: {}", requestId);
        auditService.registerLog("SYSTEM", LocalDateTime.now(),
                OperationType.APPLICATION_SUBMITTED, requestId.toString());

        return new UpdateResultDTO(true, "El estado de la solicitud ha sido actualizado a 'En revisión'.");
    }

    /**
     * Updates the details of an existing credit card application.
     * The update is rejected if the application is already in "EN_REVISION" status.
     *
     * @param requestId The unique identifier of the credit card application to update.
     * @param updatedApplication The {@link CreditCardApplication} object containing the updated details.
     * @return An {@link UpdateResultDTO} indicating the success or failure of the update operation.
     */
    @Override
    @Transactional
    public UpdateResultDTO updateApplicationDetails(UUID requestId, CreditCardApplication updatedApplication) {
        LOGGER.info("Attempting to update application details for requestId: {}", requestId);
        CreditCardApplication existingApplication = entityManager.find(CreditCardApplication.class, requestId);
        if (existingApplication == null) {
            LOGGER.warn("Application not found for details update: {}", requestId);
            auditService.registerLog("SYSTEM", LocalDateTime.now(),
                    OperationType.APPLICATION_FAILED, requestId.toString());
            return new UpdateResultDTO(false, "Solicitud no encontrada.");
        }

        if (existingApplication.isEnviada()) {
            LOGGER.warn("Rejected attempt to modify a submitted application. Request ID: {}", requestId);
            auditService.registerLog("SYSTEM", LocalDateTime.now(),
                    OperationType.APPLICATION_FAILED, requestId.toString());
            String errorMessage = "La solicitud no puede modificarse porque ya fue enviada.";
            return new UpdateResultDTO(false, errorMessage);
        }

        existingApplication.setDocumentType(updatedApplication.getDocumentType());
        existingApplication.setDocumentNumber(updatedApplication.getDocumentNumber());
        existingApplication.setFullName(updatedApplication.getFullName());
        existingApplication.setDateOfBirth(updatedApplication.getDateOfBirth());
        existingApplication.setCountryOfBirth(updatedApplication.getCountryOfBirth());
        existingApplication.setMaritalStatus(updatedApplication.getMaritalStatus());
        existingApplication.setPhoneNumber(updatedApplication.getPhoneNumber());
        existingApplication.setReferenceName(updatedApplication.getReferenceName());
        existingApplication.setReferenceRelationship(updatedApplication.getReferenceRelationship());
        existingApplication.setReferencePhoneNumber(updatedApplication.getReferencePhoneNumber());
        existingApplication.setAddressCountry(updatedApplication.getAddressCountry());
        existingApplication.setAddressCity(updatedApplication.getAddressCity());
        existingApplication.setAddressZipCode(updatedApplication.getAddressZipCode());
        existingApplication.setAddressStreet(updatedApplication.getAddressStreet());
        existingApplication.setAddressNumber(updatedApplication.getAddressNumber());
        existingApplication.setAddressZone(updatedApplication.getAddressZone());
        existingApplication.setHousingType(updatedApplication.getHousingType());
        existingApplication.setEmploymentStatus(updatedApplication.getEmploymentStatus());
        existingApplication.setCompanyName(updatedApplication.getCompanyName());
        existingApplication.setPosition(updatedApplication.getPosition());
        existingApplication.setEmploymentTenureMonths(updatedApplication.getEmploymentTenureMonths());
        existingApplication.setContractType(updatedApplication.getContractType());
        existingApplication.setMonthlyIncome(updatedApplication.getMonthlyIncome());
        existingApplication.setIncomeCurrency(updatedApplication.getIncomeCurrency());
        existingApplication.setOtherIncome(updatedApplication.getOtherIncome());
        existingApplication.setTotalIncome(updatedApplication.getTotalIncome());
        existingApplication.setAccountBalance(updatedApplication.getAccountBalance());
        existingApplication.setAccountBalanceCurrency(updatedApplication.getAccountBalanceCurrency());
        existingApplication.setCardTypeRequested(updatedApplication.getCardTypeRequested());
        existingApplication.setTermsAccepted(updatedApplication.isTermsAccepted());
        existingApplication.setDataProcessingConsent(updatedApplication.isDataProcessingConsent());
        existingApplication.setCreditLimit(updatedApplication.getCreditLimit());
        existingApplication.setStarted(updatedApplication.isStarted());
        existingApplication.setFormComplete(updatedApplication.isFormComplete());
        // existingApplication.setDocumentsAttached(updatedApplication.isDocumentsAttached()); // Removed this line

        entityManager.merge(existingApplication);
        LOGGER.info("Application details updated for requestId: {}", requestId);
        auditService.registerLog("SYSTEM", LocalDateTime.now(),
                OperationType.APPLICATION_SUBMITTED, requestId.toString());

        return new UpdateResultDTO(true, "Solicitud actualizada correctamente.");
    }

    /**
     * Generates a unique request number based on the submission date and a random UUID part.
     *
     * @param submissionDate The date and time of the application submission.
     * @return A formatted string representing the unique request number.
     */
    private String generateRequestNumber(LocalDateTime submissionDate) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String datePart = submissionDate.format(formatter);
        String uniquePart = UUID.randomUUID().toString().substring(0, UNIQUE_PART_LENGTH).toUpperCase();
        return String.format("SOL-%s-%s", datePart, uniquePart);
    }

    /**
     * Calculates the maximum credit limit based on the provided monthly salary.
     *
     * @param salary The monthly income of the applicant.
     * @return The calculated maximum credit limit.
     * @throws IllegalArgumentException if the salary is less than or equal to zero.
     */
    public double calculateMaxLimit(double salary) {
        if (salary <= 0) {
            LOGGER.warn("Max credit limit calculation failed: Invalid salary ({}).", salary);
            throw new IllegalArgumentException("El ingreso mensual debe ser mayor o igual a cero.");
        }
        return salary * CREDIT_PERCENTAGE;
    }

    /**
     * Validates if the selected credit limit is within the allowed maximum based on the applicant's salary.
     *
     * @param selectedLimit The credit limit selected by the applicant.
     * @param salary The monthly income of the applicant.
     * @throws IllegalArgumentException if the selected limit is not positive or exceeds the maximum allowed limit.
     */
    public void validateCreditLimit(double selectedLimit, double salary) {
        if (selectedLimit <= 0) {
          LOGGER.warn("Credit limit validation failed: Selected limit ({}) is not positive.", selectedLimit);
          throw new IllegalArgumentException("El límite de crédito debe ser mayor a cero.");
        }

        double maxLimit = calculateMaxLimit(salary);

        if (selectedLimit > maxLimit) {
          LOGGER.warn("Credit limit validation failed: Selected limit ({}) exceeds max limit ({}).",
                  selectedLimit, maxLimit);
          throw new IllegalArgumentException("El monto seleccionado ("
              + selectedLimit
              + ") excede el máximo permitido ("
              + maxLimit
              + ").");
        }
    }
}
