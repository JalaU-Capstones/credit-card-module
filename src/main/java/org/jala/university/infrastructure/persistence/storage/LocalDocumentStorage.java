package org.jala.university.infrastructure.persistence.storage;

import org.jala.university.application.service.CreditCardService;
import org.jala.university.domain.entity.DocumentFormat;
import org.jala.university.domain.entity.DocumentType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime; // Importar LocalDateTime
import java.time.format.DateTimeFormatter; // Importar DateTimeFormatter
import java.util.UUID;

/**
 * Manages local storage of documents for the credit card application.
 * This class handles the physical storage, retrieval, and deletion of files on the local filesystem.
 * It implements {@link CreditCardService.DocumentStorageService} to provide document storage capabilities.
 */
@Primary
@Component
public final class LocalDocumentStorage implements CreditCardService.DocumentStorageService {

    private static final Logger LOGGER = LoggerFactory.getLogger(LocalDocumentStorage.class);
    private static final String STORAGE_ROOT = "storage/documents";
    private static final int UNIQUE_ID_SUBSTRING_LENGTH = 8; // Constant for unique part of filename

    /**
     * Constructs a {@code LocalDocumentStorage} instance.
     * Ensures that the base storage directory exists upon initialization.
     * @throws IllegalStateException if the storage directory cannot be initialized.
     */
    public LocalDocumentStorage() {
        try {
            Files.createDirectories(Paths.get(STORAGE_ROOT));
        } catch (IOException e) {
            LOGGER.error("Failed to initialize document storage directory at {}: {}",
                    STORAGE_ROOT, e.getMessage(), e);
            throw new IllegalStateException("No se puede inicializar el directorio de almacenamiento", e);
        }
    }

    /**
     * Stores a document in the local filesystem.
     * The document is organized by application ID and document type.
     *
     * @param applicationId The unique identifier of the application.
     * @param documentType The type of the document (e.g., IDENTIFICACION).
     * @param documentFormat The format of the document (e.g., PDF, JPG).
     * @param originalFileName The original name of the file.
     * @param fileBytes The content of the file as a byte array.
     * @param uploadedAt The timestamp when the document was uploaded.
     * @return The {@link Path} where the document was stored.
     * @throws RuntimeException if an I/O error occurs during storage.
     */
    @Override
    public Path store(UUID applicationId,
                      DocumentType documentType,
                      DocumentFormat documentFormat,
                      String originalFileName,
                      byte[] fileBytes,
                      LocalDateTime uploadedAt) { // Updated signature
        try {
            // Use application ID as the folder name
            Path applicationDir = Paths.get(STORAGE_ROOT, applicationId.toString());
            Files.createDirectories(applicationDir);

            String timestamp = uploadedAt.format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String extension = getFileExtension(originalFileName);
            if (extension == null || extension.isEmpty()) {
                extension = documentFormat.name().toLowerCase();
            }

            // New file name format: timestamp_documentType_uniquePart.extension
            String newFileName = String.format("%s_%s_%s.%s",
                    timestamp,
                    documentType.name().toLowerCase(),
                    UUID.randomUUID().toString().substring(0, UNIQUE_ID_SUBSTRING_LENGTH),
                    extension);

            Path filePath = applicationDir.resolve(newFileName);
            Files.write(filePath, fileBytes, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            LOGGER.info("Document stored successfully at: {}", filePath);
            return filePath;
        } catch (IOException e) {
            LOGGER.error("Error storing document '{}' for application {} and type {}: {}",
                    originalFileName, applicationId, documentType, e.getMessage(), e);
            throw new RuntimeException("Error guardando documento: " + originalFileName, e);
        }
    }

    /**
     * Reads a document from the specified file path.
     *
     * @param filePath The {@link Path} to the document.
     * @return The content of the document as a byte array.
     * @throws RuntimeException if an I/O error occurs during reading.
     */
    @Override
    public byte[] read(Path filePath) {
        try {
            return Files.readAllBytes(filePath);
        } catch (IOException e) {
            LOGGER.error("Error reading document from {}: {}", filePath, e.getMessage(), e);
            throw new RuntimeException("Error leyendo el documento: " + filePath, e);
        }
    }

    /**
     * Deletes a document from the specified file path.
     *
     * @param filePath The {@link Path} to the document to delete.
     * @throws RuntimeException if an I/O error occurs during deletion.
     */
    @Override
    public void delete(Path filePath) {
        try {
            Files.deleteIfExists(filePath);
            LOGGER.info("Document deleted successfully from: {}", filePath);
        } catch (IOException e) {
            LOGGER.error("Error deleting document from {}: {}", filePath, e.getMessage(), e);
            throw new RuntimeException("Error eliminando el documento: " + filePath, e);
        }
    }

    /**
     * Extracts the file extension from a given file name.
     *
     * @param fileName The name of the file.
     * @return The file extension (e.g., "pdf", "jpg"), or {@code null} if no extension is found.
     */
    private String getFileExtension(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return null;
        }
        int lastDot = fileName.lastIndexOf('.');

        if (lastDot == -1 || lastDot == fileName.length() - 1) {
            return null;
        }
        return fileName.substring(lastDot + 1).toLowerCase();
    }
}
