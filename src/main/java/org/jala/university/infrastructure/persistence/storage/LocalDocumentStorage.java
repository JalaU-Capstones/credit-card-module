package org.jala.university.infrastructure.persistence.storage;

import org.jala.university.application.service.DocumentStorageService;
import org.jala.university.domain.enums.DocumentFormat;
import org.jala.university.domain.enums.DocumentType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.UUID;

@Primary
@Component
public class LocalDocumentStorage implements DocumentStorageService {

    private static final Logger LOGGER = LoggerFactory.getLogger(LocalDocumentStorage.class);
    private static final int UNIQUE_ID_SUBSTRING_LENGTH = 8;
    private final String storagePath;

    public LocalDocumentStorage(@Value("${app.storage.documents.path:storage/documents}") String storagePath) {
        this.storagePath = storagePath;
        try {
            Files.createDirectories(Paths.get(storagePath));
            LOGGER.info("Document storage initialized at: {}", storagePath);
        } catch (IOException e) {
            LOGGER.error("Failed to initialize document storage directory at {}: {}",
                    storagePath, e.getMessage(), e);
            throw new IllegalStateException("No se puede inicializar el directorio de almacenamiento", e);
        }
    }

    /**
     * Stores a document in the local file system.
     * <p>
     * This method saves the provided document bytes to a specific location within the
     * local storage path, organized by application ID. Subclasses can override this
     * method to add custom storage logic, such as encryption or metadata handling.
     * </p>
     *
     * @param applicationId The unique identifier of the application this document belongs to.
     * @param documentType The type of the document (e.g., IDENTIFICATION, PROOF_OF_ADDRESS).
     * @param documentFormat The format of the document (e.g., PDF, JPG).
     * @param originalFileName The original name of the file.
     * @param fileBytes The byte array content of the file.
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
                      LocalDateTime uploadedAt) {
        try {
            Path applicationDir = Paths.get(storagePath, applicationId.toString());
            Files.createDirectories(applicationDir);

            String timestamp = uploadedAt.format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String extension = getFileExtension(originalFileName);
            if (extension == null || extension.isEmpty()) {
                extension = documentFormat.name().toLowerCase();
            }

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
     * {@inheritDoc}
     * Elimina un documento del almacenamiento local por su ID.
     *
     * @param documentId el identificador único del documento a eliminar
     * @throws RuntimeException si ocurre un error durante la eliminación
     */
    @Override
    public void deleteDocument(String documentId) {
        try {
            Path path = Paths.get(storagePath, documentId);
            Files.deleteIfExists(path);
            LOGGER.info("Document deleted successfully from: {}", documentId);
        } catch (IOException e) {
            LOGGER.error("Error deleting document from {}: {}", documentId, e.getMessage(), e);
            throw new RuntimeException("Error eliminando el documento: " + documentId, e);
        }
    }

    /**
     * Checks if a document with the given ID exists.
     * <p>
     * Subclasses can override this method to provide a different existence check,
     * for example, by checking against a database record before accessing the file system.
     * </p>
     *
     * @param documentId The unique identifier for the document to check.
     * @return true if the document exists, false otherwise.
     */
    @Override
    public boolean documentExists(String documentId) {
        if (documentId == null || documentId.isBlank()) {
            return false;
        }
        Path path = Paths.get(storagePath, documentId);
        return Files.exists(path);
    }

    /**
     * Saves a document with the provided ID and content.
     * <p>
     * This method stores the content of the InputStream to a file named by the documentId
     * within the configured storage path.
     * </p>
     *
     * @param documentId The unique identifier for the document, used as the filename.
     * @param content    The InputStream containing the content of the document.
     * @throws RuntimeException if an I/O error occurs during saving.
     */
    @Override
    public void saveDocument(String documentId, InputStream content) {
        try {
            Path filePath = Paths.get(storagePath, documentId);
            Files.copy(content, filePath, StandardCopyOption.REPLACE_EXISTING);
            LOGGER.info("Document saved successfully with ID: {}", documentId);
        } catch (IOException e) {
            LOGGER.error("Error saving document '{}': {}", documentId, e.getMessage(), e);
            throw new RuntimeException("Error guardando documento: " + documentId, e);
        }
    }

    /**
     * Loads a document with the given ID.
     * <p>
     * This method retrieves the content of the file identified by documentId
     * from the configured storage path as an InputStream.
     * </p>
     *
     * @param documentId The unique identifier for the document.
     * @return An Optional containing the InputStream of the document if found,
     *         o an empty Optional otherwise.
     * @throws RuntimeException if an I/O error occurs during loading.
     */
    @Override
    public Optional<InputStream> loadDocument(String documentId) {
        try {
            Path filePath = Paths.get(storagePath, documentId);
            if (Files.exists(filePath)) {
                return Optional.of(Files.newInputStream(filePath));
            }
            return Optional.empty();
        } catch (IOException e) {
            LOGGER.error("Error loading document '{}': {}", documentId, e.getMessage(), e);
            throw new RuntimeException("Error cargando documento: " + documentId, e);
        }
    }

    /**
     * Gets the base storage path for documents.
     * <p>
     * Subclasses can override this method to provide a different storage path,
     * for example, based on environment variables or dynamic configuration.
     * </p>
     *
     * @return The base storage path as a String.
     */
    public String getStoragePath() {
        return storagePath;
    }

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
