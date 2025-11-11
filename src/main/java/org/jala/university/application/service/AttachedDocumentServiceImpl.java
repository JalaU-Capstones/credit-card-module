package org.jala.university.application.service;

import org.jala.university.application.dto.AttachedDocumentDto;
import org.jala.university.application.mapper.AttachedDocumentMapper;
import org.jala.university.application.validation.DocumentValidationFactory;
import org.jala.university.application.validation.DocumentValidationStrategy;
import org.jala.university.domain.entity.AttachedDocument;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.entity.DocumentFormat;
import org.jala.university.domain.entity.DocumentType;
import org.jala.university.domain.repository.AttachedDocumentRepository;
import org.jala.university.infrastructure.persistence.storage.LocalDocumentStorage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

/**
 * Service implementation for managing attached documents.
 * This class handles the business logic for saving, retrieving, and uploading documents.
 */
@Service
public final class AttachedDocumentServiceImpl implements AttachedDocumentService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AttachedDocumentServiceImpl.class);

    private final AttachedDocumentRepository attachedDocumentRepository;
    private final AttachedDocumentMapper attachedDocumentMapper;
    private final LocalDocumentStorage localDocumentStorage;

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5 MB

    /**
     * Constructs an {@code AttachedDocumentServiceImpl} with necessary dependencies.
     *
     * @param attachedDocumentRepository The repository for attached document persistence.
     * @param attachedDocumentMapper     The mapper for converting between entity and DTO.
     * @param localDocumentStorage       The service for storing documents locally.
     */
    public AttachedDocumentServiceImpl(final AttachedDocumentRepository attachedDocumentRepository,
                                       final AttachedDocumentMapper attachedDocumentMapper,
                                       final LocalDocumentStorage localDocumentStorage) {
        this.attachedDocumentRepository = attachedDocumentRepository;
        this.attachedDocumentMapper = attachedDocumentMapper;
        this.localDocumentStorage = localDocumentStorage;
    }

    /**
     * Saves an attached document DTO to the repository after validation.
     *
     * @param documentDto The {@link AttachedDocumentDto} to save.
     * @return The saved {@link AttachedDocumentDto}.
     * @throws IllegalArgumentException if the document DTO fails validation (e.g., size, format).
     */
    @Override
    public AttachedDocumentDto save(final AttachedDocumentDto documentDto) {
        LOGGER.info("Attempting to save document: {}", documentDto.documentId());
        validateDocumentDto(documentDto);
        final AttachedDocument documentEntity = attachedDocumentMapper.mapFrom(documentDto);
        final AttachedDocument saveDocumentEntity = attachedDocumentRepository.save(documentEntity);
        LOGGER.info("Document saved successfully with ID: {}", saveDocumentEntity.getDocumentId());
        return attachedDocumentMapper.mapTo(saveDocumentEntity);
    }

    /**
     * Validates the properties of an {@link AttachedDocumentDto}.
     *
     * @param documentDto The DTO to validate.
     * @throws IllegalArgumentException if the document size exceeds {@link #MAX_FILE_SIZE} or the format is invalid.
     */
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
            LOGGER.warn("Document DTO validation failed: invalid format for document {}. Format: {}",
                    documentDto.documentId(), format);
            throw new IllegalArgumentException("Formato de documento no permitido. "
                    + "Solo se acepta PDF, JPG o PNG");
        }
    }

    /**
     * Validates the properties of a {@link File} and its {@link DocumentType}.
     *
     * @param file The file to validate.
     * @param type The expected document type.
     * @throws IllegalArgumentException if the file is null, does not exist, exceeds size limits,
     *                                  has an invalid format, or the type is not specified.
     */
    private void validateDocument(final File file, final DocumentType type) {
        if (file == null || !file.exists()) {
            LOGGER.warn("Document file validation failed: file does not exist or is null. File: {}",
                    (file != null ? file.getName() : "null"));
            throw new IllegalArgumentException("El archivo no existe o es nulo");
        }
        if (file.length() > MAX_FILE_SIZE) {
            LOGGER.warn("Document file validation failed: file size exceeded. File: {}, "
                            + "Size: {} bytes, Max: {} bytes",
                    file.getName(), file.length(), MAX_FILE_SIZE);
            throw new IllegalArgumentException("El archivo excede el tamaño permitido de 5 MB");
        }
        final String nameDocument = file.getName().toLowerCase();
        if (!(nameDocument.endsWith(".pdf") || nameDocument.endsWith(".jpg")
                || nameDocument.endsWith(".png"))) {
            LOGGER.warn("Document file validation failed: invalid format. File: {}", file.getName());
            throw new IllegalArgumentException("Formato de archivo no permitido. "
                    + "Solo se acepta PDF, JPG o PNG");
        }
        if (type == null) {
            LOGGER.warn("Document file validation failed: document type not specified for file: {}",
                    file.getName());
            throw new IllegalArgumentException("Debe especificarse el tipo de documento a adjuntar");
        }
    }

    /**
     * Finds all attached documents associated with a given solicitud ID.
     *
     * @param solicitudId The unique identifier of the solicitud.
     * @return A list of {@link AttachedDocumentDto}s.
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
     * Finds an attached document by its unique document ID.
     *
     * @param documentId The unique identifier of the document.
     * @return The {@link AttachedDocumentDto} if found.
     * @throws NoSuchElementException if no document is found with the given ID.
     */
    @Override
    public AttachedDocumentDto findByDocumentId(final UUID documentId) {
        final AttachedDocument attachedDocument = attachedDocumentRepository.findById(documentId);
        if (attachedDocument == null) {
            LOGGER.warn("Document not found for ID: {}", documentId);
            throw new NoSuchElementException("Document not found");
        }
        return attachedDocumentMapper.mapTo(attachedDocument);
    }

    /**
     * Uploads a document, stores it locally, and saves its metadata to the database.
     *
     * @param clienteId The ID of the client associated with the document.
     * @param type      The type of the document.
     * @param file      The {@link File} object to upload.
     * @return The {@link AttachedDocumentDto} representing the uploaded and saved document.
     * @throws RuntimeException if an error occurs during file reading or storage.
     */
    @Override
    public AttachedDocumentDto uploadDocument(final UUID clienteId, final DocumentType type, final File file) {
        LOGGER.info("Uploading document for client: {}, type: {}, file: {}",
                clienteId, type, file.getName());
        validateDocument(file, type);

        final DocumentFormat format = findFormatFromFileName(file.getName());
        final LocalDateTime uploadedAt = LocalDateTime.now(); // Capture current time

        try {
            final byte[] fileBytes = Files.readAllBytes(file.toPath());
            final Path filePath = localDocumentStorage
                    .store(clienteId, type, format, file.getName(), fileBytes, uploadedAt);

            final AttachedDocument documentEntity = new AttachedDocument();
            documentEntity.setClienteId(clienteId);
            documentEntity.setDocumentType(type);
            documentEntity.setDocumentFormat(format);
            documentEntity.setFileName(file.getName()); // Set the file name
            documentEntity.setUrlStorage(filePath.toString());
            documentEntity.setDocumentSize(file.length());
            documentEntity.setUploadedAt(uploadedAt); // Set the uploadedAt timestamp

            final AttachedDocument saved = attachedDocumentRepository.save(documentEntity);
            LOGGER.info("Document uploaded and saved successfully with ID: {}", saved.getDocumentId());
            return attachedDocumentMapper.mapTo(saved);
        } catch (final IOException e) {
            LOGGER.error("Error uploading document for client {} and file {}: {}",
                    clienteId, file.getName(), e.getMessage(), e);
            throw new RuntimeException("Error al leer o almacenar el archivo: " + e.getMessage(), e);
        }
    }

    /**
     * Validates that all required documents for the given credit card application are present.
     *
     * @param application The credit card application to validate.
     * @return A list of error messages, or an empty list if all documents are valid.
     */
    @Override
    public List<String> validateApplicationDocuments(final CreditCardApplication application) {
        LOGGER.info("Validating application documents for application ID: {}", application.getRequestId());
        final DocumentValidationStrategy strategy = DocumentValidationFactory.getStrategy(application);
        final List<String> errors = strategy.validate(application);

        if (!errors.isEmpty()) {
            LOGGER.warn("Document validation failed for application ID {}. Errors: {}",
                    application.getRequestId(), String.join("; ", errors));
        } else {
            LOGGER.info("Document validation successful for application ID: {}", application.getRequestId());
        }
        return errors;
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
}
