package org.jala.university.application.service;

import jakarta.persistence.EntityManager;
import org.jala.university.application.dto.AttachedDocumentDto;
import org.jala.university.application.dto.OperationResult;
import org.jala.university.application.validation.ValidationError;
import org.jala.university.application.mapper.AttachedDocumentMapper;
import org.jala.university.application.validation.DocumentValidationFactory;
import org.jala.university.application.validation.DocumentValidationStrategy;
import org.jala.university.config.CreditCardServiceDependencies;
import org.jala.university.domain.entity.AttachedDocument;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.enums.DocumentFormat;
import org.jala.university.domain.enums.DocumentType;
import org.jala.university.domain.enums.EstadoSolicitud;
import org.jala.university.domain.enums.OperationType;
import org.jala.university.domain.enums.SectionType;
import org.jala.university.domain.repository.AttachedDocumentRepository;
import org.jala.university.infrastructure.persistence.dao.CreditCardApplicationDAO;
import org.jala.university.infrastructure.persistence.storage.LocalDocumentStorage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CreditCardServiceImpl implements CreditCardService {

    private static final Logger LOGGER = LoggerFactory.getLogger(CreditCardServiceImpl.class);

    private final EntityManager entityManager;
    private final AuditService auditService;
    private final CreditCardService.DocumentStorageService documentStorageService;
    private final AttachedDocumentRepository attachedDocumentRepository;
    private final AttachedDocumentMapper attachedDocumentMapper;
    private final LocalDocumentStorage localDocumentStorage;
    private final NotificationService notificationService;
    private final CreditCardApplicationDAO creditCardApplicationDAO;

    private static final double CREDIT_PERCENTAGE = 0.4;
    private static final int UNIQUE_PART_LENGTH = 6;
    private static final long NANOS_TO_MILLIS = 1_000_000L;
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    public CreditCardServiceImpl(CreditCardServiceDependencies dependencies) {
        this.entityManager = dependencies.getEntityManager();
        this.auditService = dependencies.getAuditService();
        this.documentStorageService = dependencies.getDocumentStorageService();
        this.attachedDocumentRepository = dependencies.getAttachedDocumentRepository();
        this.attachedDocumentMapper = dependencies.getAttachedDocumentMapper();
        this.localDocumentStorage = dependencies.getLocalDocumentStorage();
        this.notificationService = dependencies.getNotificationService();
        this.creditCardApplicationDAO = dependencies.getCreditCardApplicationDAO();
    }

    /**
     * Retrieves a list of credit card applications by user ID.
     * This method is part of a Spring-managed service and should not be
     * overridden directly.
     * If extension is required, consider using composition or a separate service.
     * @param userId The ID of the user.
     * @return A list of CreditCardApplication objects.
     */
    @Override
    public List<CreditCardApplication> getApplicationsByUserId(UUID userId) {
        return creditCardApplicationDAO.findByUserId(userId);
    }

    /**
     * Validates the previous steps of a credit card application.
     * This method is part of a Spring-managed service and should not be
     * overridden directly.
     * If extension is required, consider using composition or a separate service.
     * @param application The credit card application to validate.
     * @return An OperationResult indicating success or failure.
     */
    @Override
    public OperationResult validatePreviousSteps(CreditCardApplication application) {
        if (application == null || !application.isStarted()) {
            return OperationResult.failure("Debe iniciar la solicitud antes de enviarla.");
        }
        return OperationResult.success("Validation successful.");
    }

    /**
     * Submits a credit card application.
     * This method is part of a Spring-managed service and should not be
     * overridden directly.
     * If extension is required, consider using composition or a separate service.
     * @param application The credit card application to submit.
     * @return An OperationResult indicating success or failure.
     */
    @Override
    public OperationResult submitRequest(CreditCardApplication application) {
        long startTime = System.nanoTime();
        LOGGER.info("Attempting to submit credit card application for requestId: {}",
                application.getId());

        List<ValidationError> errors = collectValidationErrors(application);
        if (!errors.isEmpty()) {
            String errorMessage = "No se puede enviar la solicitud. "
                    + "Falta completar las siguientes secciones:\n"
                    + errors.stream()
                    .map(ValidationError::getMessage)
                    .collect(Collectors.joining("\n- ", "- ", ""));
            long duration = (System.nanoTime() - startTime) / NANOS_TO_MILLIS;
            LOGGER.warn("Submit request validation failed for requestId: {}. Duration: {} ms. "
                    + "Errors: {}", application.getId(), duration, errorMessage);
            auditService.registerLog("SYSTEM", LocalDateTime.now(),
                    OperationType.APPLICATION_FAILED, application.getId().toString());
            return OperationResult.failure(errorMessage);
        }

        application.setSubmittedAt(LocalDateTime.now());
        application.setRequestNumber(generateRequestNumber(application.getSubmittedAt()));
        application.setStatus(EstadoSolicitud.ENVIADA);

        notificationService.notifyChange(application);

        String successMessage = String.format(
                "Solicitud preparada para envío. Su número de solicitud es: %s",
                application.getRequestNumber()
        );

        long duration = (System.nanoTime() - startTime) / NANOS_TO_MILLIS;
        LOGGER.info("Submit request (validation only) completed successfully for requestId: {}. "
                + "Duration: {} ms.", application.getId(), duration);

        return OperationResult.success(successMessage);
    }

    /**
     * Saves a credit card application with its associated documents.
     * Determines if it's a new application (persist) or existing (merge).
     * This method can be overridden by subclasses for custom save logic.
     *
     * @param application the credit card application
     * @return the saved application
     */
    @Override
    @Transactional
    public CreditCardApplication saveWithDocuments(CreditCardApplication application) {
        UUID tempApplicationIdForStorage = application.getId(); // This will be the UI-generated temp ID for new apps
        boolean isNew = application.getId() == null
                || entityManager.find(CreditCardApplication.class, application.getId()) == null;

        try {
            // Step 1: Pre-process documents - store files and set urlStorage
            List<AttachedDocument> documentsToProcess = application.getAttachedDocuments();
            if (documentsToProcess != null && !documentsToProcess.isEmpty()) {
                for (AttachedDocument doc : documentsToProcess) {
                    // Only process documents that have fileContent and haven't been stored yet
                    if (doc.getFileContent() != null && doc.getUrlStorage() == null) {
                        if (tempApplicationIdForStorage == null) {
                            // This case should ideally not happen
                            // if FormularioController always sets a temp ID for new apps
                            // But as a fallback, generate a new temp ID for storage if none exists
                            tempApplicationIdForStorage = UUID.randomUUID();
                            LOGGER.warn("Temporary application ID was null for document storage. "
                                    + "Generated new temp ID: {}", tempApplicationIdForStorage);
                        }
                        try {
                            Path storedPath = documentStorageService.store(
                                    tempApplicationIdForStorage, // Use temp ID for initial storage
                                    doc.getDocumentType(),
                                    doc.getDocumentFormat(),
                                    doc.getFileName(),
                                    doc.getFileContent(),
                                    doc.getUploadedAt()
                            );
                            doc.setUrlStorage(storedPath.toString());
                            doc.setDocumentSize((long) doc.getFileContent().length);
                            doc.setFileContent(null); // Clear file content after storing
                            LOGGER.info("Document {} pre-stored under temporary ID {} with URL: {}",
                                    doc.getFileName(), tempApplicationIdForStorage, doc.getUrlStorage());
                        } catch (Exception e) {
                            LOGGER.error("Failed to pre-store document {} for application {}: {}",
                                    doc.getFileName(), tempApplicationIdForStorage, e.getMessage(), e);
                            throw new RuntimeException("Error al guardar el documento temporalmente: "
                                    + doc.getFileName(), e);
                        }
                    } else if (doc.getFileContent() == null && doc.getUrlStorage() == null) {
                        // This is an error state: document has no content and no storage URL
                        LOGGER.error("AttachedDocument {} has no fileContent and no urlStorage."
                                        + "Cannot persist document.",
                                doc.getFileName());
                        throw new IllegalStateException("Documento adjunto sin contenido y sin URL de almacenamiento: "
                                + doc.getFileName());
                    }
                    // If doc.getFileContent() is null but doc.getUrlStorage() is not null,
                    // it's an existing document already stored.
                    // No action needed here, it will be handled by cascade.
                }
            }

            CreditCardApplication savedApplication;
            UUID actualApplicationId = null;

            // Step 2: Persist/Merge CreditCardApplication
            if (isNew) {
                LOGGER.info("Persisting new application.");
                application.setId(null); // Ensure ID is null for JPA to generate
                application.setCreatedAt(LocalDateTime.now());
                application.setUpdatedAt(LocalDateTime.now());
                entityManager.persist(application);
                entityManager.flush(); // Force ID generation
                savedApplication = application;
                actualApplicationId = savedApplication.getId();
                LOGGER.info("New application persisted successfully with generated ID: {}", actualApplicationId);
            } else {
                LOGGER.info("Merging existing application with ID: {}", application.getId());
                application.setUpdatedAt(LocalDateTime.now());
                savedApplication = entityManager.merge(application);
                actualApplicationId = savedApplication.getId();
                LOGGER.info("Existing application merged successfully with ID: {}", actualApplicationId);
            }

            // Step 3: Post-process documents (move files and update urlStorage in DB)
            if (isNew && tempApplicationIdForStorage != null
                    && !tempApplicationIdForStorage.equals(actualApplicationId)) {
                LOGGER.info("New application. Moving documents from temporary ID {} to permanent ID {}.",
                        tempApplicationIdForStorage, actualApplicationId);
                try {
                    Path oldDirPath = Paths.get(localDocumentStorage.getStoragePath(),
                            tempApplicationIdForStorage.toString());
                    Path newDirPath = Paths.get(localDocumentStorage.getStoragePath(), actualApplicationId.toString());

                    if (Files.exists(oldDirPath)) {
                        Files.move(oldDirPath, newDirPath, StandardCopyOption.REPLACE_EXISTING);
                        LOGGER.info("Moved document directory from {} to {}", oldDirPath, newDirPath);

                        // Update urlStorage for each document in the database
                        for (AttachedDocument doc : savedApplication.getAttachedDocuments()) {
                            String oldUrl = doc.getUrlStorage();
                            if (oldUrl != null && oldUrl.contains(tempApplicationIdForStorage.toString())) {
                                String newUrl = oldUrl.replace(tempApplicationIdForStorage.toString(),
                                        actualApplicationId.toString());
                                doc.setUrlStorage(newUrl);
                                entityManager.merge(doc); // Merge to update the URL in DB
                                LOGGER.debug("Updated document URL from {} to {}", oldUrl, newUrl);
                            }
                        }
                        entityManager.flush(); // Ensure updates are written
                    } else {
                        LOGGER.warn("Temporary document directory {} not found for moving.", oldDirPath);
                    }
                } catch (IOException e) {
                    LOGGER.error("Error moving document directory from {} to {}: {}",
                            tempApplicationIdForStorage, actualApplicationId, e.getMessage(), e);
                    throw new RuntimeException("Error al mover el directorio de documentos: " + e.getMessage(), e);
                }
            } else if (!isNew && documentsToProcess != null) {
                // For existing applications, ensure documents are merged correctly
                // The cascade from CreditCardApplication should handle this, but explicit merge for safety
                for (AttachedDocument doc : documentsToProcess) {
                    if (doc.getId() == null) { // New document added to existing application
                        doc.setCreatedAt(LocalDateTime.now());
                    }
                    entityManager.merge(doc);
                }
                entityManager.flush();
            }

            LOGGER.info("Application and its documents saved successfully with ID: {}", savedApplication.getId());
            return savedApplication;
        } catch (Exception e) {
            LOGGER.error("Error saving application: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Collects validation errors for a given credit card application.
     * This method is part of a Spring-managed service and should not be
     * overridden directly.
     * If extension is required, consider using composition or a separate service.
     * @param application The credit card application to validate.
     * @return A list of ValidationError objects.
     */
    @Override
    public List<ValidationError> collectValidationErrors(CreditCardApplication application) {
        List<ValidationError> errors = new ArrayList<>();

        if (application.getDocumentType() == null
                || application.getDocumentType().isBlank()) {
            errors.add(new ValidationError(SectionType.FORM_DATA,
                    "Tipo de documento es requerido."));
        }
        if (application.getDocumentNumber() == null
                || application.getDocumentNumber().isBlank()) {
            errors.add(new ValidationError(SectionType.FORM_DATA,
                    "Número de documento es requerido."));
        }
        if (application.getFullName() == null
                || application.getFullName().isBlank()) {
            errors.add(new ValidationError(SectionType.FORM_DATA,
                    "Nombre completo es requerido."));
        }
        if (application.getDateOfBirth() == null) {
            errors.add(new ValidationError(SectionType.FORM_DATA,
                    "Fecha de nacimiento es requerida."));
        }
        if (application.getPhoneNumber() == null
                || application.getPhoneNumber().isBlank()) {
            errors.add(new ValidationError(SectionType.FORM_DATA,
                    "Número de teléfono es requerido."));
        }
        if (application.getAddressStreet() == null
                || application.getAddressStreet().isBlank()) {
            errors.add(new ValidationError(SectionType.FORM_DATA,
                    "Calle de la dirección es requerida."));
        }
        if (application.getEmploymentStatus() == null
                || application.getEmploymentStatus().isBlank()) {
            errors.add(new ValidationError(SectionType.FORM_DATA,
                    "Situación laboral es requerida."));
        }
        if (application.getMonthlyIncome() == null
                || application.getMonthlyIncome() <= 0) {
            errors.add(new ValidationError(SectionType.FORM_DATA,
                    "Ingreso mensual es requerido y debe ser mayor a 0."));
        }
        if (application.getAttachedDocuments() == null
                || application.getAttachedDocuments().isEmpty()) {
            errors.add(new ValidationError(SectionType.DOCUMENTS,
                    "Debe adjuntar todos los documentos requeridos."));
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
            errors.add(new ValidationError(SectionType.DOCUMENTS,
                    "Debe adjuntar todos los documentos requeridos."));
        }
        if (application.getCreditLimit() == null
                || application.getCreditLimit() <= 0) {
            errors.add(new ValidationError(SectionType.CREDIT_LIMIT,
                    "Debe calcular y validar el límite de crédito."));
        }

        if (!errors.isEmpty()) {
            LOGGER.warn("Validation errors found for requestId {}: {}",
                    application.getId(),
                    errors.stream().map(ValidationError::getMessage)
                            .collect(Collectors.joining(", ")));
        }
        return errors;
    }

    /**
     * Updates the status of a credit card application to "In Review".
     * This method is part of a Spring-managed service and should not be
     * overridden directly.
     * If extension is required, consider using composition or a separate service.
     * @param requestId The ID of the request to update.
     * @return An OperationResult indicating success or failure.
     */
    @Override
    @Transactional
    public OperationResult updateRequestStatusToReview(UUID requestId) {
        LOGGER.info("Attempting to update request status to review for requestId: {}",
                requestId);
        CreditCardApplication application = entityManager.find(CreditCardApplication.class,
                requestId);
        if (application == null) {
            LOGGER.warn("Request not found for status update: {}", requestId);
            auditService.registerLog("SYSTEM", LocalDateTime.now(),
                    OperationType.APPLICATION_FAILED, requestId.toString());
            return OperationResult.failure("Solicitud no encontrada.");
        }

        if (application.getStatus() != EstadoSolicitud.PENDIENTE) {
            return OperationResult.failure("No se puede actualizar el estado de una solicitud "
                    + "que no está PENDIENTE.");
        }

        application.setStatus(EstadoSolicitud.EN_REVISION);
        entityManager.merge(application);
        LOGGER.info("Request status updated to EN_REVISION for requestId: {}", requestId);
        auditService.registerLog("SYSTEM", LocalDateTime.now(),
                OperationType.APPLICATION_SUBMITTED, requestId.toString());

        return OperationResult.success("El estado de la solicitud ha sido actualizado a "
                + "'En revisión'.");
    }

    /**
     * Updates the details of a credit card application.
     * This method is part of a Spring-managed service and should not be
     * overridden directly.
     * If extension is required, consider using composition or a separate service.
     * @param requestId The ID of the request to update.
     * @param updatedApplication The CreditCardApplication object with updated details.
     * @return An OperationResult indicating success or failure.
     */
    @Override
    @Transactional
    public OperationResult updateApplicationDetails(UUID requestId,
                                                    CreditCardApplication updatedApplication) {
        LOGGER.info("Attempting to update application details for requestId: {}", requestId);
        CreditCardApplication existingApplication = entityManager.find(CreditCardApplication.class,
                requestId);
        if (existingApplication == null) {
            LOGGER.warn("Application not found for details update: {}", requestId);
            auditService.registerLog("SYSTEM", LocalDateTime.now(),
                    OperationType.APPLICATION_FAILED, requestId.toString());
            return OperationResult.failure("Solicitud no encontrada.");
        }

        if (existingApplication.getStatus() != EstadoSolicitud.PENDIENTE) {
            LOGGER.warn("Rejected attempt to modify a non-PENDING application. Request ID: {}",
                    requestId);
            auditService.registerLog("SYSTEM", LocalDateTime.now(),
                    OperationType.APPLICATION_FAILED, requestId.toString());
            String errorMessage = "La solicitud no puede modificarse porque ya fue enviada o "
                    + "está en proceso.";
            return OperationResult.failure(errorMessage);
        }

        // Copy properties to the managed entity
        copyApplicationProperties(updatedApplication, existingApplication);

        entityManager.merge(existingApplication);
        LOGGER.info("Application details updated for requestId: {}", requestId);
        auditService.registerLog("SYSTEM", LocalDateTime.now(),
                OperationType.APPLICATION_SUBMITTED, requestId.toString());

        return OperationResult.success("Solicitud actualizada correctamente.");
    }

    /**
     * Calculates the maximum credit limit based on salary.
     * This method is part of a Spring-managed service and should not be
     * overridden directly.
     * If extension is required, consider using composition or a separate service.
     * @param salary The monthly salary.
     * @return The calculated maximum credit limit.
     */
    public double calculateMaxLimit(double salary) {
        if (salary <= 0) {
            LOGGER.warn("Max credit limit calculation failed: Invalid salary ({}).", salary);
            throw new IllegalArgumentException("El ingreso mensual debe ser mayor o igual a cero.");
        }
        return salary * CREDIT_PERCENTAGE;
    }

    /**
     * Validates a selected credit limit against the maximum allowed based on salary.
     * This method is part of a Spring-managed service and should not be
     * overridden directly.
     * If extension is required, consider using composition or a separate service.
     * @param selectedLimit The credit limit selected by the user.
     * @param salary The monthly salary.
     */
    public void validateCreditLimit(double selectedLimit, double salary) {
        if (selectedLimit <= 0) {
            LOGGER.warn("Credit limit validation failed: Selected limit ({}) is not positive.",
                    selectedLimit);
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

    /**
     * Saves an attached document.
     * This method is part of a Spring-managed service and should not be
     * overridden directly.
     * If extension is required, consider using composition or a separate service.
     * @param documentDto The DTO of the document to save.
     * @return The DTO of the saved document.
     */
    @Override
    public AttachedDocumentDto save(final AttachedDocumentDto documentDto) {
        LOGGER.info("Attempting to save document: {}", documentDto.documentId());
        validateDocumentDto(documentDto);
        final AttachedDocument documentEntity = attachedDocumentMapper.mapFrom(documentDto);
        final AttachedDocument saveDocumentEntity = attachedDocumentRepository.save(documentEntity);
        LOGGER.info("Document saved successfully with ID: {}", saveDocumentEntity.getId());
        return attachedDocumentMapper.mapTo(saveDocumentEntity);
    }

    /**
     * Finds attached documents by application ID.
     * This method is part of a Spring-managed service and should not be
     * overridden directly.
     * If extension is required, consider using composition or a separate service.
     * @param solicitudId The ID of the application.
     * @return A list of AttachedDocumentDto objects.
     */
    @Override
    public List<AttachedDocumentDto> findBySolicitudId(final UUID solicitudId) {
        return attachedDocumentRepository
                .findBySolicitudId(solicitudId)
                .stream()
                .map(attachedDocumentMapper::mapTo)
                .toList();
    }

    /**
     * Finds an attached document by its document ID.
     * This method is part of a Spring-managed service and should not be
     * overridden directly.
     * If extension is required, consider using composition or a separate service.
     * @param documentId The ID of the document.
     * @return The AttachedDocumentDto object.
     * @throws NoSuchElementException if the document is not found.
     */
    @Override
    public AttachedDocumentDto findByDocumentId(final UUID documentId) {
        final AttachedDocument attachedDocument = attachedDocumentRepository.findById(documentId)
                .orElseThrow(() -> new NoSuchElementException("Document not found with ID: "
                        + documentId));
        return attachedDocumentMapper.mapTo(attachedDocument);
    }

    /**
     * Uploads a document for a client.
     * This method is part of a Spring-managed service and should not be
     * overridden directly.
     * If extension is required, consider using composition or a separate service.
     * @param clienteId The ID of the client.
     * @param type The type of the document.
     * @param file The file to upload.
     * @return The DTO of the uploaded document.
     */
    @Override
    public AttachedDocumentDto uploadDocument(final UUID clienteId, final DocumentType type,
                                              final File file) {
        LOGGER.info("Uploading document for client: {}, type: {}, file: {}",
                clienteId, type, file.getName());
        validateDocument(file, type);

        final DocumentFormat format = findFormatFromFileName(file.getName());
        final LocalDateTime uploadedAt = LocalDateTime.now();

        try {
            final byte[] fileBytes = Files.readAllBytes(file.toPath());
            final Path filePath = localDocumentStorage
                    .store(clienteId, type, format, file.getName(), fileBytes, uploadedAt);

            final AttachedDocument documentEntity = new AttachedDocument();
            documentEntity.setClienteId(clienteId);
            documentEntity.setDocumentType(type);
            documentEntity.setDocumentFormat(format);
            documentEntity.setFileName(file.getName());
            documentEntity.setUrlStorage(filePath.toString());
            documentEntity.setDocumentSize(file.length());
            documentEntity.setUploadedAt(uploadedAt);

            final AttachedDocument saved = attachedDocumentRepository.save(documentEntity);
            LOGGER.info("Document uploaded and saved successfully with ID: {}", saved.getId());
            return attachedDocumentMapper.mapTo(saved);
        } catch (final IOException e) {
            LOGGER.error("Error uploading document for client {} and file {}: {}",
                    clienteId, file.getName(), e.getMessage(), e);
            throw new RuntimeException("Error al leer o almacenar el archivo: "
                    + e.getMessage(), e);
        }
    }

    /**
     * Validates the documents attached to a credit card application.
     * This method is part of a Spring-managed service and should not be
     * overridden directly.
     * If extension is required, consider using composition or a separate service.
     * @param application The credit card application whose documents are to be
     *                    validated.
     * @return A list of error messages if validation fails, an empty list otherwise.
     */
    @Override
    public List<String> validateApplicationDocuments(final CreditCardApplication application) {
        LOGGER.info("Validating application documents for application ID: {}",
                application.getId());
        final DocumentValidationStrategy strategy = DocumentValidationFactory.getStrategy(application);
        final List<String> errors = strategy.validate(application);

        if (!errors.isEmpty()) {
            LOGGER.warn("Document validation failed for application ID {}. Errors: {}",
                    application.getId(), String.join("; ", errors));
        } else {
            LOGGER.info("Document validation successful for application ID: {}",
                    application.getId());
        }
        return errors;
    }

    private String generateRequestNumber(LocalDateTime submissionDate) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String datePart = submissionDate.format(formatter);
        String uniquePart = UUID.randomUUID().toString()
                .substring(0, UNIQUE_PART_LENGTH).toUpperCase();
        return String.format("SOL-%s-%s", datePart, uniquePart);
    }

    private void validateDocumentDto(final AttachedDocumentDto documentDto) {
        if (documentDto.documentSize() > MAX_FILE_SIZE) {
            LOGGER.warn("Document DTO validation failed: file size exceeded for document {}. "
                            + "Size: {} bytes, Max: {} bytes",
                    documentDto.documentId(), documentDto.documentSize(), MAX_FILE_SIZE);
            throw new IllegalArgumentException("El archivo excede el tamaño máximo permitido de 5 MB");
        }
        final DocumentFormat format = documentDto.documentFormat();
        if (format == null
                || !(format == DocumentFormat.PDF
                || format == DocumentFormat.JPG
                || format == DocumentFormat.PNG)) {
            LOGGER.warn("Document DTO validation failed: invalid format for document {}. "
                    + "Format: {}", documentDto.documentId(), format);
            throw new IllegalArgumentException("Formato de documento no permitido. "
                    + "Solo se acepta PDF, JPG o PNG");
        }
    }

    private void validateDocument(final File file, final DocumentType type) {
        if (file == null || !file.exists()) {
            LOGGER.warn("Document file validation failed: file does not exist or is null. "
                    + "File: {}", (file != null ? file.getName() : "null"));
            throw new IllegalArgumentException("El archivo no existe o es nulo");
        }
        if (file.length() > MAX_FILE_SIZE) {
            LOGGER.warn("Document file validation failed: file size exceeded. File: {}, "
                            + "Size: {} bytes, Max: {} bytes",
                    file.getName(), file.length(), MAX_FILE_SIZE);
            throw new IllegalArgumentException("El archivo excede el tamaño permitido de 5 MB");
        }
        final String nameDocument = file.getName().toLowerCase();
        if (!(nameDocument.endsWith(".pdf")
                || nameDocument.endsWith(".jpg")
                || nameDocument.endsWith(".png"))) {
            LOGGER.warn("Document file validation failed: invalid format. File: {}",
                    file.getName());
            throw new IllegalArgumentException("Formato de archivo no permitido. "
                    + "Solo se acepta PDF, JPG o PNG");
        }
        if (type == null) {
            LOGGER.warn("Document file validation failed: document type not specified for file: {}",
                    file.getName());
            throw new IllegalArgumentException("Debe especificarse el tipo de documento a adjuntar");
        }
    }

    private DocumentFormat findFormatFromFileName(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return DocumentFormat.UNKNOWN;
        }
        String extension = fileName.substring(fileName.lastIndexOf('.') + 1).toUpperCase();
        try {
            return DocumentFormat.valueOf(extension);
        } catch (IllegalArgumentException e) {
            return DocumentFormat.UNKNOWN;
        }
    }

    /**
     * Helper method to copy properties from a source CreditCardApplication to a
     * target CreditCardApplication.
     * This is used to update a managed entity with properties from a detached entity.
     * @param source The source (detached) CreditCardApplication.
     * @param target The target (managed) CreditCardApplication.
     */
    private void copyApplicationProperties(CreditCardApplication source,
                                           CreditCardApplication target) {
        target.setRequestNumber(source.getRequestNumber());
        target.setStatus(source.getStatus());
        target.setStarted(source.isStarted());
        target.setFormComplete(source.isFormComplete());
        target.setCreditLimit(source.getCreditLimit());
        target.setDocumentType(source.getDocumentType());
        target.setDocumentNumber(source.getDocumentNumber());
        target.setFullName(source.getFullName());
        target.setDateOfBirth(source.getDateOfBirth());
        target.setCountryOfBirth(source.getCountryOfBirth());
        target.setMaritalStatus(source.getMaritalStatus());
        target.setPhoneNumber(source.getPhoneNumber());
        target.setEmail(source.getEmail());
        target.setReferenceName(source.getReferenceName());
        target.setReferenceRelationship(source.getReferenceRelationship());
        target.setReferencePhoneNumber(source.getReferencePhoneNumber());
        target.setAddressCountry(source.getAddressCountry());
        target.setAddressCity(source.getAddressCity());
        target.setAddressZipCode(source.getAddressZipCode());
        target.setAddressStreet(source.getAddressStreet());
        target.setAddressNumber(source.getAddressNumber());
        target.setAddressZone(source.getAddressZone());
        target.setHousingType(source.getHousingType());
        target.setEmploymentStatus(source.getEmploymentStatus());
        target.setCompanyName(source.getCompanyName());
        target.setPosition(source.getPosition());
        target.setEmploymentTenureMonths(source.getEmploymentTenureMonths());
        target.setContractType(source.getContractType());
        target.setMonthlyIncome(source.getMonthlyIncome());
        target.setIncomeCurrency(source.getIncomeCurrency());
        target.setOtherIncome(source.getOtherIncome());
        target.setTotalIncome(source.getTotalIncome());
        target.setAccountBalance(source.getAccountBalance());
        target.setAccountBalanceCurrency(source.getAccountBalanceCurrency());
        target.setMonthlyExpenses(source.getMonthlyExpenses());
        target.setPaymentCapacity(source.getPaymentCapacity());
        target.setMaxCreditLimit(source.getMaxCreditLimit());
        target.setCardTypeRequested(source.getCardTypeRequested());
        target.setTermsAccepted(source.isTermsAccepted());
        target.setDataProcessingConsent(source.isDataProcessingConsent());
        target.setAccountId(source.getAccountId());
        target.setUserId(source.getUserId());
        target.setSubmittedAt(source.getSubmittedAt());
    }
}
