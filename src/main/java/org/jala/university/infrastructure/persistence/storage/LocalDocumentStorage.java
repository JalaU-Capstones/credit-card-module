package org.jala.university.infrastructure.persistence.storage;

import org.jala.university.application.service.CreditCardService;
import org.jala.university.domain.entity.DocumentFormat;
import org.jala.university.domain.entity.DocumentType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Manages local storage of documents for the credit card application.
 * This class handles the physical storage, retrieval, and deletion of files on the local filesystem.
 * It implements {@link CreditCardService.DocumentStorageService} to provide document storage capabilities.
 */
public final class LocalDocumentStorage implements CreditCardService.DocumentStorageService {

    private static final Logger LOGGER = LoggerFactory.getLogger(LocalDocumentStorage.class);
    private static final String STORAGE_ROOT = "storage/documents";

    /**
     * Constructs a {@code LocalDocumentStorage} instance.
     * Ensures that the base storage directory exists upon initialization.
     * @throws IllegalStateException if the storage directory cannot be initialized.
     */
    public LocalDocumentStorage() {
        try {
            Files.createDirectories(Paths.get(STORAGE_ROOT));
            LOGGER.info("Document storage initialized at: {}", Paths.get(STORAGE_ROOT).toAbsolutePath());
        } catch (IOException e) {
            LOGGER.error("Failed to initialize document storage directory at {}: {}",
                    STORAGE_ROOT, e.getMessage(), e);
            throw new IllegalStateException("No se puede inicializar el directorio de almacenamiento", e);
        }
    }

    /**
     * Stores a document in the local filesystem.
     * The document is organized by client ID and document type.
     *
     * @param clienteId The unique identifier of the client.
     * @param documentType The type of the document (e.g., IDENTIFICACION).
     * @param documentFormat The format of the document (e.g., PDF, JPG).
     * @param originalFileName The original name of the file.
     * @param fileBytes The content of the file as a byte array.
     * @return The {@link Path} where the document was stored.
     * @throws RuntimeException if an I/O error occurs during storage.
     */
    @Override
    public Path store(UUID clienteId,
                      DocumentType documentType,
                      DocumentFormat documentFormat,
                      String originalFileName,
                      byte[] fileBytes) {
        try {
            // This folder naming convention (solicitud_temp_cliente-UUID) should be reviewed.
            // It might be better to use a more permanent structure or link to the actual Solicitud ID.
            String folderName = String.format("solicitud_temp_cliente-%s", clienteId);
            Path solicitudDir = Paths.get(STORAGE_ROOT, folderName);
            Files.createDirectories(solicitudDir);

            String datePrefix = LocalDate.now().toString();

            String extension = getFileExtension(originalFileName);
            if (extension == null) {
                extension = documentFormat.name().toLowerCase();
            }

            String newFileName = String.format("%s_%s.%s", datePrefix, documentType.name().toLowerCase(), extension);

            Path filePath = solicitudDir.resolve(newFileName);
            Files.write(filePath, fileBytes, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            LOGGER.info("Document stored successfully at: {}", filePath);
            return filePath;
        } catch (IOException e) {
            LOGGER.error("Error storing document '{}' for client {} and type {}: {}",
                    originalFileName, clienteId, documentType, e.getMessage(), e);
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
            LOGGER.debug("Attempting to read document from: {}", filePath);
            byte[] bytes = Files.readAllBytes(filePath);
            LOGGER.debug("Successfully read document from: {}", filePath);
            return bytes;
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
            LOGGER.debug("Attempting to delete document from: {}", filePath);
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
