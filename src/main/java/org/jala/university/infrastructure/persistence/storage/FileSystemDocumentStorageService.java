package org.jala.university.infrastructure.persistence.storage;

import org.jala.university.application.service.DocumentStorageService;
import org.jala.university.domain.enums.DocumentFormat;
import org.jala.university.domain.enums.DocumentType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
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
@Service
public class FileSystemDocumentStorageService implements DocumentStorageService {

    private static final Logger LOGGER = LoggerFactory.getLogger(FileSystemDocumentStorageService.class);
    private static final int UNIQUE_ID_SUBSTRING_LENGTH = 8;
    private final Path baseStoragePath;

    /**
     * Constructor para inicializar el servicio de almacenamiento de documentos.
     * Crea el directorio base de almacenamiento si no existe.
     *
     * @param baseStoragePath La ruta base donde se almacenarán los documentos.
     *                        Por defecto, es "./storage/documents".
     * @throws IllegalStateException Si no se puede inicializar el directorio de almacenamiento.
     */
    public FileSystemDocumentStorageService(
            @Value("${app.document.storage.path:./storage/documents}")
            String baseStoragePath) {
        this.baseStoragePath = Paths.get(baseStoragePath).toAbsolutePath().normalize();
        try {
            Path parentPath = this.baseStoragePath.getParent();
            if (parentPath != null) {
                Files.createDirectories(parentPath);
            }
            Files.createDirectories(this.baseStoragePath);
            LOGGER.info("Document storage initialized at: {}", this.baseStoragePath);
        } catch (IOException e) {
            LOGGER.error("Failed to create document storage directory: {}", this.baseStoragePath, e);
            throw new IllegalStateException("Could not initialize document storage", e);
        }
    }

    /**
     * Guarda un documento con el identificador y contenido proporcionados.
     *
     * @param documentId El identificador único para el documento.
     * @param content    El InputStream que contiene el contenido del documento.
     * @throws RuntimeException Si ocurre un error de E/S al guardar el documento.
     */
    @Override
    public void saveDocument(String documentId, InputStream content) {
        Path filePath = baseStoragePath.resolve(documentId);
        try {
            Files.createDirectories(filePath.getParent());
            Files.copy(content, filePath, StandardCopyOption.REPLACE_EXISTING);
            LOGGER.info("Document saved to: {}", filePath);
        } catch (IOException e) {
            LOGGER.error("Error saving document {}: {}", documentId, e.getMessage(), e);
            throw new RuntimeException("Error saving document: " + documentId, e);
        }
    }

    /**
     * Carga un documento con el identificador dado.
     *
     * @param documentId El identificador único para el documento.
     * @return Un Optional que contiene el InputStream del documento si se encuentra,
     * o un Optional vacío en caso contrario.
     * @throws RuntimeException Si ocurre un error de E/S al cargar el documento.
     */
    @Override
    public Optional<InputStream> loadDocument(String documentId) {
        Path filePath = baseStoragePath.resolve(documentId);
        if (Files.exists(filePath) && Files.isReadable(filePath)) {
            try {
                return Optional.of(Files.newInputStream(filePath));
            } catch (IOException e) {
                LOGGER.error("Error loading document {}: {}", documentId, e.getMessage(), e);
                throw new RuntimeException("Error loading document: " + documentId, e);
            }
        }
        return Optional.empty();
    }

    /**
     * Elimina un documento con el identificador dado.
     *
     * @param documentId El identificador único para el documento.
     * @throws RuntimeException Si ocurre un error de E/S al eliminar el documento.
     */
    @Override
    public void deleteDocument(String documentId) {
        Path filePath = baseStoragePath.resolve(documentId);
        try {
            Files.deleteIfExists(filePath);
            LOGGER.info("Document deleted: {}", filePath);
        } catch (IOException e) {
            LOGGER.error("Error deleting document {}: {}", documentId, e.getMessage(), e);
            throw new RuntimeException("Error deleting document: " + documentId, e);
        }
    }

    /**
     * Verifica si un documento con el identificador dado existe.
     *
     * @param documentId El identificador único para el documento.
     * @return {@code true} si el documento existe, {@code false} en caso contrario.
     */
    @Override
    public boolean documentExists(String documentId) {
        Path filePath = baseStoragePath.resolve(documentId);
        return Files.exists(filePath);
    }

    /**
     * Almacena un documento en el sistema de archivos local.
     * Genera una ruta de archivo única basada en el ID del cliente, tipo de documento,
     * formato, nombre original y fecha de subida.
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
    public Path store(UUID clientId, DocumentType documentType, DocumentFormat documentFormat,
                      String originalFileName, byte[] fileBytes, LocalDateTime uploadedAt) {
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

            String fileName = String.format("%s_%s_%s_%s.%s",
                    timestamp,
                    documentType.name().toLowerCase(),
                    UUID.randomUUID().toString().substring(0, UNIQUE_ID_SUBSTRING_LENGTH),
                    originalFileName.replaceAll("[^a-zA-Z0-9.-]", "_"),
                    extension);

            Path filePath = clientPath.resolve(fileName);
            Files.write(filePath, fileBytes);
            LOGGER.info("Document stored successfully at: {}", filePath);
            return filePath;
        } catch (IOException e) {
            LOGGER.error("Failed to store document for client {}: {}", clientId, e.getMessage(), e);
            throw new RuntimeException("Failed to store document", e);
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

    /**
     * Lee el contenido de un archivo en un array de bytes.
     *
     * @param filePath La ruta del archivo a leer.
     * @return Un array de bytes con el contenido del archivo, o null si el archivo no existe.
     * @throws RuntimeException Si ocurre un error de E/S al leer el archivo.
     */
    public byte[] read(Path filePath) {
        if (filePath == null || !Files.exists(filePath)) {
            LOGGER.warn("Attempted to read non-existent file: {}", filePath);
            return null;
        }
        try {
            return Files.readAllBytes(filePath);
        } catch (IOException e) {
            LOGGER.error("Failed to read document from: {}", filePath, e);
            throw new RuntimeException("Failed to read document", e);
        }
    }

    /**
     * Elimina un archivo del sistema de archivos.
     *
     * @param filePath La ruta del archivo a eliminar.
     * @throws RuntimeException Si ocurre un error de E/S al eliminar el archivo.
     */
    public void delete(Path filePath) {
        if (filePath == null || !Files.exists(filePath)) {
            LOGGER.warn("Attempted to delete non-existent file: {}", filePath);
            return;
        }
        try {
            Files.delete(filePath);
            LOGGER.info("Document deleted successfully from: {}", filePath);
        } catch (IOException e) {
            LOGGER.error("Failed to delete document from: {}", filePath, e);
            throw new RuntimeException("Failed to delete document", e);
        }
    }

    /**
     * Obtiene la extensión de un nombre de archivo.
     *
     * @param fileName El nombre del archivo.
     * @return La extensión del archivo en minúsculas, o null si no tiene extensión.
     */
    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return null;
        }
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot == -1 || lastDot == fileName.length() - 1) {
            return null;
        }
        return fileName.substring(lastDot + 1).toLowerCase();
    }
}
