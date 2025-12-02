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
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.UUID;

/**
 * Implementación de {@link DocumentStorageService} que almacena documentos en el
 * sistema de archivos local.
 * <p>
 * Gestiona la persistencia de documentos adjuntos a solicitudes de tarjetas de crédito
 * en una estructura de directorios basada en el ID del cliente.
 * </p>
 *
 * @author Equipo de Desarrollo - Jala University
 * @version 1.0
 * @since 2024-01
 */
@Primary
@Component
public class LocalDocumentStorage implements DocumentStorageService {

    private static final Logger LOGGER = LoggerFactory.getLogger(LocalDocumentStorage.class);
    private static final int UNIQUE_ID_SUBSTRING_LENGTH = 8;
    private final Path baseStoragePath;

    public LocalDocumentStorage(@Value("${app.storage.documents.path:storage/documents}") String storagePath) {
        this.baseStoragePath = Paths.get(storagePath).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.baseStoragePath);
            LOGGER.info("Document storage initialized at: {}", this.baseStoragePath);
        } catch (IOException e) {
            LOGGER.error("Failed to initialize document storage directory at {}: {}",
                    this.baseStoragePath, e.getMessage(), e);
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
     * @param clientId         El ID del cliente al que pertenece el documento.
     * @param documentType     El tipo de documento (ej. IDENTIFICACION, COMPROBANTE_INGRESOS).
     * @param documentFormat   El formato del documento (ej. PDF, JPG).
     * @param originalFileName El nombre original del archivo.
     * @param fileBytes        El contenido del archivo en bytes.
     * @param uploadedAt       La fecha y hora de subida del documento.
     * @return La ruta {@link Path} donde se almacenó el documento.
     * @throws IllegalArgumentException Si el contenido del archivo está vacío, o si el ID del cliente,
     *                                  tipo de documento o formato son nulos.
     * @throws RuntimeException         Si ocurre un error de E/S al almacenar el documento.
     */
    @Override
    public Path store(UUID clientId,
                      DocumentType documentType,
                      DocumentFormat documentFormat,
                      String originalFileName,
                      byte[] fileBytes,
                      LocalDateTime uploadedAt) {
        if (fileBytes == null || fileBytes.length == 0) {
            throw new IllegalArgumentException("File content cannot be empty.");
        }
        if (clientId == null) {
            throw new IllegalArgumentException("Client ID cannot be null.");
        }
        if (documentType == null) {
            throw new IllegalArgumentException("Document type cannot be null.");
        }
        if (documentFormat == null) {
            throw new IllegalArgumentException("Document format cannot be null.");
        }
        if (uploadedAt == null) {
            throw new IllegalArgumentException("Uploaded date cannot be null.");
        }

        try {
            Path clientPath = baseStoragePath.resolve(clientId.toString());
            Files.createDirectories(clientPath);

            String timestamp = uploadedAt.format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String extension = getFileExtension(originalFileName);
            if (extension == null || extension.isEmpty()) {
                extension = documentFormat.name().toLowerCase();
            }

            String newFileName = String.format("%s_%s_%s_%s.%s",
                    timestamp,
                    documentType.name().toLowerCase(),
                    UUID.randomUUID().toString().substring(0, UNIQUE_ID_SUBSTRING_LENGTH),
                    originalFileName.replaceAll("[^a-zA-Z0-9.-]", "_"),
                    extension);

            Path filePath = clientPath.resolve(newFileName);
            Files.write(filePath, fileBytes, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            LOGGER.info("Document stored successfully at: {}", filePath);
            return filePath;
        } catch (IOException e) {
            LOGGER.error("Error storing document '{}' for client {} and type {}: {}",
                    originalFileName, clientId, documentType, e.getMessage(), e);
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
            Path path = baseStoragePath.resolve(documentId);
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
        Path path = baseStoragePath.resolve(documentId);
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
            Path filePath = baseStoragePath.resolve(documentId);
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
            Path filePath = baseStoragePath.resolve(documentId);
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
     * Reads the content of a document from the specified storage path as a String.
     * This method is intended for text-based documents.
     *
     * @param storagePath The absolute path to the document in storage.
     * @return The content of the document as a String.
     * @throws IOException If an I/O error occurs while reading the document, or if the document is not text-based.
     * @throws IllegalArgumentException If the storagePath is null or empty.
     */
    @Override
    public String readDocumentContent(String storagePath) throws IOException { // Reverted signature
        if (storagePath == null || storagePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Storage path cannot be null or empty.");
        }
        Path filePath = Paths.get(storagePath).normalize();
        if (!Files.exists(filePath) || !Files.isReadable(filePath)) {
            LOGGER.warn("Attempted to read non-existent or unreadable file: {}", filePath);
            throw new IOException("Document not found or not readable at path: " + storagePath);
        }

        // Reverted to simply reading as text, as DocumentViewerController now handles format logic
        return Files.readString(filePath, StandardCharsets.UTF_8);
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
