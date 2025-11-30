package org.jala.university.application.service;

import jakarta.persistence.EntityManager;
import org.jala.university.application.dto.AttachedDocumentDto;
import org.jala.university.application.dto.OperationResult;
import org.jala.university.application.mapper.AttachedDocumentMapper;
import org.jala.university.application.validation.DocumentValidationFactory;
import org.jala.university.application.validation.DocumentValidationStrategy;
import org.jala.university.application.validation.ValidationError;
import org.jala.university.config.CreditCardServiceDependencies;
import org.jala.university.domain.entity.AttachedDocument;
import org.jala.university.domain.entity.CreditCard;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.entity.Transaction;
import org.jala.university.domain.enums.*;
import org.jala.university.domain.exceptions.InsufficientCreditException;
import org.jala.university.domain.exceptions.InvalidCardException;
import org.jala.university.domain.exceptions.TransactionProcessingException;
import org.jala.university.domain.repository.AttachedDocumentRepository;
import org.jala.university.infrastructure.persistence.dao.CreditCardApplicationDAO;
import org.jala.university.infrastructure.persistence.dao.CreditCardDAO;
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
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CreditCardServiceImpl implements CreditCardService {

    private static final Logger LOGGER = LoggerFactory.getLogger(CreditCardServiceImpl.class);

    private final EntityManager entityManager;
    private final AuditService auditService;
    private final DocumentStorageService documentStorageService;
    private final AttachedDocumentRepository attachedDocumentRepository;
    private final AttachedDocumentMapper attachedDocumentMapper;
    private final LocalDocumentStorage localDocumentStorage;
    private final NotificationService notificationService;
    private final CreditCardApplicationDAO creditCardApplicationDAO;
    private final CreditCardDAO creditCardDAO;
    private final CreditCardServiceDependencies dependencies;

    private static final double CREDIT_PERCENTAGE = 0.4;
    private static final int UNIQUE_PART_LENGTH = 6;
    private static final long NANOS_TO_MILLIS = 1_000_000L;
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    public CreditCardServiceImpl(CreditCardServiceDependencies dependencies) {
        this.dependencies = dependencies;
        this.entityManager = dependencies.getEntityManager();
        this.auditService = dependencies.getAuditService();
        this.documentStorageService = dependencies.getDocumentStorageService();
        this.attachedDocumentRepository = dependencies.getAttachedDocumentRepository();
        this.attachedDocumentMapper = dependencies.getAttachedDocumentMapper();
        this.localDocumentStorage = dependencies.getLocalDocumentStorage();
        this.notificationService = dependencies.getNotificationService();
        this.creditCardApplicationDAO = dependencies.getCreditCardApplicationDAO();
        this.creditCardDAO = dependencies.getCreditCardDAO();
    }

    /**
     * Gets all active cards for a specific user.
     * <p>
     * This method retrieves credit cards that are currently active
     * and associated with the provided user. Subclasses that extend this
     * behavior should document any additional filters or business logic
     * they implement.
     * </p>
     *
     * @param userId the unique identifier of the user
     * @return list of active credit cards for the user,
     *         empty list if no active cards are found
     * @throws IllegalArgumentException if the userId is null
     */
    @Override
    public List<CreditCard> getActiveCardsByUser(UUID userId) {
        return dependencies.getCreditCardDAO().findActiveByUserId(userId);
    }

    /**
     * Retrieves a list of credit card applications for a given user ID.
     * Subclasses can override this method to add custom filtering or sorting logic.
     * @param userId The user's unique identifier.
     * @return A list of credit card applications.
     */
    public List<CreditCardApplication> getApplicationsByUserId(UUID userId) {
        return creditCardApplicationDAO.findByUserId(userId);
    }

    /**
     * Validates the previous steps of a credit card application.
     * Subclasses can override this method to add custom validation logic.
     * @param application The application to validate.
     * @return An OperationResult indicating success or failure.
     */
    public OperationResult validatePreviousSteps(CreditCardApplication application) {
        if (application == null || !application.isStarted()) {
            return OperationResult.failure("Debe iniciar la solicitud antes de enviarla.");
        }
        return OperationResult.success("Validation successful.");
    }

    /**
     * Submits a credit card application for processing.
     * <p>
     * Validates the application, checks required documents, and changes the status
     * to "in review". Subclasses that extend this method should maintain
     * the base validations and document additional processes.
     * </p>
     *
     * @param application the credit card application to submit
     * @return result of the submission with status details
     * @throws IllegalArgumentException if the application fails validation
     */
    @Override
    @Transactional
    public CreditCardApplication submitRequest(CreditCardApplication application) {
        long startTime = System.nanoTime();
        LOGGER.info("Attempting to submit credit card application for requestId: {}", application.getId());

        List<ValidationError> errors = collectValidationErrors(application);
        if (!errors.isEmpty()) {
            String errorMessage = "No se puede enviar la solicitud. "
                    + "Falta completar las siguientes secciones:\n"
                    + errors.stream().map(ValidationError::getMessage)
                    .collect(Collectors.joining("\n- ", "- ", ""));
            long duration = (System.nanoTime() - startTime) / NANOS_TO_MILLIS;
            LOGGER.warn("Submit request validation failed for requestId: {}. Duration: {} ms. Errors: {}",
                    application.getId(), duration, errorMessage);
            auditService.registerLog("SYSTEM", LocalDateTime.now(),
                    OperationType.EVALUAR_SOLICITUD, application.getId() != null
                            ? application.getId().toString() : "N/A");
            throw new IllegalArgumentException(errorMessage);
        }

        application.setSubmittedAt(LocalDateTime.now());
        application.setRequestNumber(generateRequestNumber(application.getSubmittedAt()));
        application.setStatus(EstadoSolicitud.ENVIADA);

        notificationService.notifyChange(application);

        long duration = (System.nanoTime() - startTime) / NANOS_TO_MILLIS;
        LOGGER.info("Submit request (validation only) completed successfully for requestId: {}. Duration: {} ms.",
                application.getId(), duration);

        CreditCardApplication savedApplication = entityManager.merge(application);
        auditService.registerLog("SYSTEM", LocalDateTime.now(),
                OperationType.CREAR_SOLICITUD, savedApplication.getId().toString());

        return savedApplication;
    }

    /**
     * Saves an application with its attached documents.
     * <p>
     * Processes both the application information and the associated documents
     * in a transaction. Subclasses should document any additional
     * document handling or specific validations.
     * </p>
     *
     * @param application the application to save
     * @param documentDtos attached documents to the application
     * @return the saved application with generated IDs
     * @throws RuntimeException if there is an error saving documents
     */
    @Override
    @Transactional
    public CreditCardApplication saveWithDocuments(CreditCardApplication application,
                                                   List<AttachedDocumentDto> documentDtos) {
        UUID tempApplicationIdForStorage = application.getId();
        boolean isNew = application.getId() == null
                || entityManager.find(CreditCardApplication.class, application.getId()) == null;

        try {
            application.getAttachedDocuments().clear();
            if (documentDtos != null) {
                for (AttachedDocumentDto dto : documentDtos) {
                    AttachedDocument docEntity = attachedDocumentMapper.mapFrom(dto);
                    docEntity.setSolicitud(application);
                    application.addAttachedDocument(docEntity);
                }
            }

            List<AttachedDocument> documentsToProcess = application.getAttachedDocuments();
            if (documentsToProcess != null && !documentsToProcess.isEmpty()) {
                for (AttachedDocument doc : documentsToProcess) {
                    if (doc.getFileContent() != null && doc.getUrlStorage() == null) {
                        if (tempApplicationIdForStorage == null) {
                            tempApplicationIdForStorage = UUID.randomUUID();
                            LOGGER.warn("Temporary application ID was null for document storage. "
                                            + "Generated new temp ID: {}",
                                    tempApplicationIdForStorage);
                        }
                        try {
                            Path storedPath = documentStorageService.store(
                                    tempApplicationIdForStorage,
                                    doc.getDocumentType(),
                                    doc.getDocumentFormat(),
                                    doc.getFileName(),
                                    doc.getFileContent(),
                                    doc.getUploadedAt()
                            );
                            doc.setUrlStorage(storedPath.toString());
                            doc.setDocumentSize((long) doc.getFileContent().length);
                            doc.setFileContent(null);
                            LOGGER.info("Document {} pre-stored under temporary ID {} with URL: {}",
                                    doc.getFileName(), tempApplicationIdForStorage, doc.getUrlStorage());
                        } catch (Exception e) {
                            LOGGER.error("Failed to pre-store document {} for application {}: {}",
                                    doc.getFileName(), tempApplicationIdForStorage, e.getMessage(), e);
                            throw new RuntimeException("Error al guardar el documento temporalmente: "
                                    + doc.getFileName(), e);
                        }
                    } else if (doc.getFileContent() == null
                            || doc.getUrlStorage() == null) {
                        LOGGER.error("AttachedDocument {} has no fileContent and no urlStorage. "
                                + "Cannot persist document.", doc.getFileName());
                        throw new IllegalStateException("Documento adjunto sin contenido y sin URL de almacenamiento: "
                                + doc.getFileName());
                    }
                }
            }

            CreditCardApplication savedApplication;
            UUID actualApplicationId;

            if (isNew) {
                LOGGER.info("Persisting new application.");
                application.setId(null);
                application.setCreatedAt(LocalDateTime.now());
                application.setUpdatedAt(LocalDateTime.now());
                entityManager.persist(application);
                entityManager.flush();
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

                        for (AttachedDocument doc : savedApplication.getAttachedDocuments()) {
                            String oldUrl = doc.getUrlStorage();
                            if (oldUrl != null && oldUrl.contains(tempApplicationIdForStorage.toString())) {
                                String newUrl = oldUrl.replace(tempApplicationIdForStorage.toString(),
                                        actualApplicationId.toString());
                                doc.setUrlStorage(newUrl);
                                entityManager.merge(doc);
                                LOGGER.debug("Updated document URL from {} to {}", oldUrl, newUrl);
                            }
                        }
                        entityManager.flush();
                    } else {
                        LOGGER.warn("Temporary document directory {} not found for moving.", oldDirPath);
                    }
                } catch (IOException e) {
                    LOGGER.error("Error moving document directory from {} to {}: {}",
                            tempApplicationIdForStorage, actualApplicationId, e.getMessage(), e);
                    throw new RuntimeException("Error al mover el directorio de documentos: " + e.getMessage(), e);
                }
            } else if (!isNew && documentsToProcess != null) {
                for (AttachedDocument doc : documentsToProcess) {
                    if (doc.getId() == null) {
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
     * Finds a credit card application by its unique identifier.
     * <p>
     * Subclasses can extend this method to add caching or other
     * performance optimizations.
     * </p>
     *
     * @param id the unique identifier of the application
     * @return an Optional containing the application if found, otherwise empty
     */
    @Override
    public Optional<CreditCardApplication> findById(UUID id) {
        return creditCardApplicationDAO.findById(id);
    }

    /**
     * Collects validation errors for a given credit card application.
     * Subclasses can override this method to add custom validation logic.
     * @param application The application to validate.
     * @return A list of validation errors.
     */
    public List<ValidationError> collectValidationErrors(CreditCardApplication application) {
        List<ValidationError> errors = new ArrayList<>();

        if (application.getDocumentType() == null || application.getDocumentType().isBlank()) {
            errors.add(new ValidationError(SectionType.FORM_DATA.name(), "Tipo de documento es requerido."));
        }
        if (application.getDocumentNumber() == null || application.getDocumentNumber().isBlank()) {
            errors.add(new ValidationError(SectionType.FORM_DATA.name(), "Número de documento es requerido."));
        }
        if (application.getFullName() == null || application.getFullName().isBlank()) {
            errors.add(new ValidationError(SectionType.FORM_DATA.name(), "Nombre completo es requerido."));
        }
        if (application.getDateOfBirth() == null) {
            errors.add(new ValidationError(SectionType.FORM_DATA.name(), "Fecha de nacimiento es requerida."));
        }
        if (application.getPhoneNumber() == null || application.getPhoneNumber().isBlank()) {
            errors.add(new ValidationError(SectionType.FORM_DATA.name(), "Número de teléfono es requerido."));
        }
        if (application.getAddressStreet() == null || application.getAddressStreet().isBlank()) {
            errors.add(new ValidationError(SectionType.FORM_DATA.name(), "Calle de la dirección es requerida."));
        }
        if (application.getEmploymentStatus() == null || application.getEmploymentStatus().isBlank()) {
            errors.add(new ValidationError(SectionType.FORM_DATA.name(), "Situación laboral es requerida."));
        }
        if (application.getMonthlyIncome() == null || application.getMonthlyIncome() <= 0) {
            errors.add(new ValidationError(SectionType.FORM_DATA.name(),
                    "Ingreso mensual es requerido y debe ser mayor a 0."));
        }
        if (application.getAttachedDocuments() == null || application.getAttachedDocuments().isEmpty()) {
            errors.add(new ValidationError(SectionType.DOCUMENTS.name(),
                    "Debe adjuntar todos los documentos requeridos."));
        }
        if (!application.isTermsAccepted()) {
            errors.add(new ValidationError(SectionType.FORM_DATA.name(), "Debe aceptar los términos y condiciones."));
        }
        if (!application.isDataProcessingConsent()) {
            errors.add(new ValidationError(SectionType.FORM_DATA.name(),
                    "Debe aceptar el tratamiento de datos personales."));
        }
        if (!application.isDocumentsAttached()) {
            errors.add(new ValidationError(SectionType.DOCUMENTS.name(),
                    "Debe adjuntar todos los documentos requeridos."));
        }
        if (application.getCreditLimit() == null || application.getCreditLimit() <= 0) {
            errors.add(new ValidationError(SectionType.CREDIT_LIMIT.name(),
                    "Debe calcular y validar el límite de crédito."));
        }

        if (!errors.isEmpty()) {
            LOGGER.warn("Validation errors found for requestId {}: {}",
                    application.getId(), errors.stream().map(ValidationError::getMessage)
                            .collect(Collectors.joining(", ")));
        }
        return errors;
    }

    /**
     * Updates the status of a request to "In Review".
     * Subclasses can override this method to add custom logic before or after the status update.
     * @param requestId The ID of the request to update.
     * @return An OperationResult indicating success or failure.
     */
    @Transactional
    public OperationResult updateRequestStatusToReview(UUID requestId) {
        LOGGER.info("Attempting to update request status to review for requestId: {}", requestId);
        CreditCardApplication application = entityManager.find(CreditCardApplication.class, requestId);
        if (application == null) {
            LOGGER.warn("Request not found for status update: {}", requestId);
            auditService.registerLog("SYSTEM", LocalDateTime.now(),
                    OperationType.EVALUAR_SOLICITUD, requestId.toString());
            return OperationResult.failure("Solicitud no encontrada.");
        }

        if (application.getStatus() != EstadoSolicitud.PENDIENTE) {
            return OperationResult.failure("No se puede actualizar el estado de una solicitud que no está PENDIENTE.");
        }

        application.setStatus(EstadoSolicitud.EN_REVISION);
        entityManager.merge(application);
        LOGGER.info("Request status updated to EN_REVISION for requestId: {}", requestId);
        auditService.registerLog("SYSTEM", LocalDateTime.now(),
                OperationType.ACTUALIZAR_SOLICITUD, requestId.toString());

        return OperationResult.success("El estado de la solicitud ha sido actualizado a 'En revisión'.");
    }

    /**
     * Updates the details of an application.
     * Subclasses can override this method to add custom logic before or after the update.
     * @param requestId The ID of the request to update.
     * @param updatedApplication The object with the updated details.
     * @return An OperationResult indicating success or failure.
     */
    @Transactional
    public OperationResult updateApplicationDetails(UUID requestId, CreditCardApplication updatedApplication) {
        LOGGER.info("Attempting to update application details for requestId: {}", requestId);
        CreditCardApplication existingApplication = entityManager.find(CreditCardApplication.class, requestId);
        if (existingApplication == null) {
            LOGGER.warn("Application not found for details update: {}", requestId);
            auditService.registerLog("SYSTEM", LocalDateTime.now(),
                    OperationType.ACTUALIZAR_SOLICITUD, requestId.toString());
            return OperationResult.failure("Solicitud no encontrada.");
        }

        if (existingApplication.getStatus() != EstadoSolicitud.PENDIENTE) {
            LOGGER.warn("Rejected attempt to modify a non-PENDING application. Request ID: {}", requestId);
            auditService.registerLog("SYSTEM", LocalDateTime.now(),
                    OperationType.ACTUALIZAR_SOLICITUD, requestId.toString());
            String errorMessage = "La solicitud no puede modificarse porque ya fue enviada o está en proceso.";
            return OperationResult.failure(errorMessage);
        }

        copyApplicationProperties(updatedApplication, existingApplication);

        entityManager.merge(existingApplication);
        LOGGER.info("Application details updated for requestId: {}", requestId);
        auditService.registerLog("SYSTEM", LocalDateTime.now(),
                OperationType.ACTUALIZAR_SOLICITUD, requestId.toString());

        return OperationResult.success("Solicitud actualizada correctamente.");
    }

    /**
     * Calculates the maximum credit limit based on salary.
     * Subclasses can override this method to implement different calculation logic.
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
     * Validates the requested credit limit according to bank policies.
     * <p>
     * Verifies that the limit is within the allowed ranges based
     * on the customer's profile and the type of card. Subclasses can
     * extend this validation with additional specific policies.
     * </p>
     *
     * @param requested the requested credit limit
     * @param max the maximum allowed credit limit
     * @return true if the limit is valid, false otherwise
     */
    @Override
    public boolean validateCreditLimit(double requested, double max) {
        return requested <= max;
    }

    /**
     * Saves an attached document.
     * Subclasses can override this method to add custom logic before or after saving.
     * @param documentDto The document to save.
     * @return The saved document.
     */
    public AttachedDocumentDto save(AttachedDocumentDto documentDto) {
        LOGGER.info("Attempting to save document: {}", documentDto.id());
        validateDocumentDto(documentDto);
        final AttachedDocument documentEntity = attachedDocumentMapper.mapFrom(documentDto);
        final AttachedDocument saveDocumentEntity = attachedDocumentRepository.save(documentEntity);
        LOGGER.info("Document saved successfully with ID: {}", saveDocumentEntity.getId());
        return attachedDocumentMapper.mapTo(saveDocumentEntity);
    }

    /**
     * Finds documents by application ID.
     * Subclasses can override this method to add custom filtering or sorting.
     * @param solicitudId The application ID.
     * @return A list of documents.
     */
    public List<AttachedDocumentDto> findBySolicitudId(UUID solicitudId) {
        return attachedDocumentRepository
                .findBySolicitudId(solicitudId)
                .stream()
                .map(attachedDocumentMapper::mapTo)
                .toList();
    }

    /**
     * Finds a document by its ID.
     * Subclasses can override this method to add custom logic.
     * @param documentId The document ID.
     * @return The document.
     */
    public AttachedDocumentDto findByDocumentId(UUID documentId) {
        final AttachedDocument attachedDocument = attachedDocumentRepository.findById(documentId)
                .orElseThrow(() -> new NoSuchElementException("Document not found with ID: " + documentId));
        return attachedDocumentMapper.mapTo(attachedDocument);
    }

    /**
     * Uploads a document for a client.
     * Subclasses can override this method to add custom logic before or after uploading.
     * @param clienteId The client ID.
     * @param type The document type.
     * @param file The file to upload.
     * @return The uploaded document.
     */
    public AttachedDocumentDto uploadDocument(UUID clienteId, DocumentType type, File file) {
        LOGGER.info("Uploading document for client: {}, type: {}, file: {}", clienteId, type, file.getName());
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
            throw new RuntimeException("Error al leer o almacenar el archivo: " + e.getMessage(), e);
        }
    }

    /**
     * Validates the documents of an application.
     * Subclasses can override this method to add custom validation rules.
     * @param application The application to validate.
     * @return A list of validation errors.
     */
    public List<String> validateApplicationDocuments(CreditCardApplication application) {
        LOGGER.info("Validating application documents for application ID: {}", application.getId());
        final DocumentValidationStrategy strategy = DocumentValidationFactory.getStrategy(application);
        final List<String> errors = strategy.validate(application);

        if (!errors.isEmpty()) {
            LOGGER.warn("Document validation failed for application ID {}. Errors: {}",
                    application.getId(), String.join("; ", errors));
        } else {
            LOGGER.info("Document validation successful for application ID: {}", application.getId());
        }
        return errors;
    }

    private String generateRequestNumber(LocalDateTime submissionDate) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String datePart = submissionDate.format(formatter);
        String uniquePart = UUID.randomUUID().toString().substring(0, UNIQUE_PART_LENGTH).toUpperCase();
        return String.format("SOL-%s-%s", datePart, uniquePart);
    }

    private void validateDocumentDto(AttachedDocumentDto documentDto) {
        if (documentDto.documentSize() > MAX_FILE_SIZE) {
            LOGGER.warn("Document DTO validation failed: file size exceeded for document {}. "
                            + "Size: {} bytes, Max: {} bytes",
                    documentDto.id(), documentDto.documentSize(), MAX_FILE_SIZE);
            throw new IllegalArgumentException("El archivo excede el tamaño máximo permitido de 5 MB");
        }
        final DocumentFormat format = documentDto.documentFormat();
        if (format == null
                || !(format == DocumentFormat.PDF
                || format == DocumentFormat.JPG
                || format == DocumentFormat.PNG)) {
            LOGGER.warn("Document DTO validation failed: invalid format for document {}. Format: {}",
                    documentDto.id(), format);
            throw new IllegalArgumentException("Formato de documento no permitido. Solo se acepta PDF, JPG o PNG");
        }
    }

    private void validateDocument(File file, DocumentType type) {
        if (file == null || !file.exists()) {
            LOGGER.warn("Document file validation failed: file does not exist or is null. File: {}",
                    (file != null ? file.getName() : "null"));
            throw new IllegalArgumentException("El archivo no existe o es nulo");
        }
        if (file.length() > MAX_FILE_SIZE) {
            LOGGER.warn("Document file validation failed: file size exceeded. File: {}, Size: {} bytes, Max: {} bytes",
                    file.getName(), file.length(), MAX_FILE_SIZE);
            throw new IllegalArgumentException("El archivo excede el tamaño permitido de 5 MB");
        }
        final String nameDocument = file.getName().toLowerCase();
        if (!(nameDocument.endsWith(".pdf") || nameDocument.endsWith(".jpg") || nameDocument.endsWith(".png"))) {
            LOGGER.warn("Document file validation failed: invalid format. File: {}", file.getName());
            throw new IllegalArgumentException("Formato de archivo no permitido. Solo se acepta PDF, JPG o PNG");
        }
        if (type == null) {
            LOGGER.warn("Document file validation failed: document type not specified for file: {}", file.getName());
            throw new IllegalArgumentException("Debe especificarse el tipo de documento a adjuntar");
        }
    }

    private DocumentFormat findFormatFromFileName(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return DocumentFormat.UNKNOWN;
        }
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot == -1 || lastDot == fileName.length() - 1) {
            return DocumentFormat.UNKNOWN;
        }
        String extension = fileName.substring(lastDot + 1).toLowerCase();
        return switch (extension) {
            case "pdf" -> DocumentFormat.PDF;
            case "jpg" -> DocumentFormat.JPG;
            case "png" -> DocumentFormat.PNG;
            default -> DocumentFormat.UNKNOWN;
        };
    }

    private void copyApplicationProperties(CreditCardApplication source, CreditCardApplication target) {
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

    /**
     * Procesa una transacción de compra con la tarjeta de crédito.
     * <p>
     * Valida la transacción, verifica el límite de crédito disponible,
     * registra la transacción y actualiza el saldo de la tarjeta.
     * </p>
     *
     * @param transaction la transacción a procesar
     * @return la transacción procesada
     * @throws TransactionProcessingException si la transacción no puede ser procesada
     * @throws InsufficientCreditException si no hay crédito disponible
     */
    @Override
    @Transactional
    public Transaction processPurchase(Transaction transaction) {
        LOGGER.info("Processing purchase transaction: {}", transaction.getId());

        try {
            // 1. Validar que la tarjeta existe y está activa
            CreditCard card = dependencies.getCreditCardDAO().findById(transaction.getCardId())
                    .orElseThrow(() -> new InvalidCardException("Tarjeta no encontrada"));

            if (!card.getStatus().equals(CardStatus.ACTIVE.name())) { // Corrected comparison
                throw new InvalidCardException("Tarjeta no activa: " + card.getStatus());
            }

            // 2. Verificar límite de crédito disponible
            if (card.getAvailableCredit().compareTo(transaction.getAmount()) < 0) {
                throw new InsufficientCreditException("Crédito insuficiente para la transacción");
            }

            // 3. Procesar la transacción
            card.setAvailableCredit(card.getAvailableCredit().subtract(transaction.getAmount()));

            // 4. Guardar cambios
            dependencies.getCreditCardDAO().update(card);
            dependencies.getTransactionDAO().save(transaction); // Assuming TransactionDAO has a save method

            LOGGER.info("Purchase transaction processed successfully: {}", transaction.getId());
            return transaction;

        } catch (InvalidCardException | InsufficientCreditException e) {
            LOGGER.error("Error processing purchase transaction: {}", e.getMessage());
            throw new TransactionProcessingException("Error procesando compra: " + e.getMessage(), e);
        } catch (Exception e) {
            LOGGER.error("Unexpected error processing purchase transaction: {}", e.getMessage(), e);
            throw new TransactionProcessingException("Error procesando compra: " + e.getMessage(), e);
        }
    }

    /**
     * Actualiza una solicitud de tarjeta de crédito existente.
     * <p>
     * Este método actualiza los datos de una solicitud de tarjeta de crédito
     * en la base de datos. Las subclases pueden sobrescribir este método para
     * añadir validaciones adicionales o lógica de negocio específica antes
     * o después de la actualización.
     * </p>
     *
     * @param application La solicitud de tarjeta de crédito con los datos actualizados.
     * @return La solicitud de tarjeta de crédito actualizada.
     */
    @Override
    @Transactional
    public CreditCardApplication updateCreditCardApplication(CreditCardApplication application) {
        LOGGER.info("Updating credit card application with ID: {}", application.getId());
        CreditCardApplication updatedApplication = entityManager.merge(application);
        LOGGER.info("Credit card application with ID: {} updated successfully.", updatedApplication.getId());
        return updatedApplication;
    }
}
