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
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.UUID;

@Service
public final class FileSystemDocumentStorageService implements DocumentStorageService {

    private static final Logger LOGGER = LoggerFactory.getLogger(FileSystemDocumentStorageService.class);
    private static final int UNIQUE_ID_SUBSTRING_LENGTH = 8; // Constant for magic number 8
    private final Path baseStoragePath;

    public FileSystemDocumentStorageService(@Value("${app.document.storage.path:./storage/documents}")
                                            String baseStoragePath) {
        this.baseStoragePath = Paths.get(baseStoragePath).toAbsolutePath().normalize();
        try {
            // Ensure the 'storage' directory exists
            Path storagePath = this.baseStoragePath.getParent();
            if (storagePath != null) {
                Files.createDirectories(storagePath);
            }
            Files.createDirectories(this.baseStoragePath);
            LOGGER.info("Document storage initialized at: {}", this.baseStoragePath);
        } catch (IOException e) {
            LOGGER.error("Failed to create document storage directory: {}", this.baseStoragePath, e);
            throw new IllegalStateException("Could not initialize document storage", e);
        }
    }

    // --- Implementación de DocumentStorageService ---

    @Override
    public void saveDocument(String documentId, InputStream content) {
        Path filePath = baseStoragePath.resolve(documentId);
        try {
            Files.createDirectories(filePath.getParent()); // Ensure parent directories exist
            Files.copy(content, filePath, StandardCopyOption.REPLACE_EXISTING);
            LOGGER.info("Document saved to: {}", filePath);
        } catch (IOException e) {
            LOGGER.error("Error saving document {}: {}", documentId, e.getMessage(), e);
            throw new RuntimeException("Error saving document: " + documentId, e);
        }
    }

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

    @Override
    public boolean documentExists(String documentId) {
        Path filePath = baseStoragePath.resolve(documentId);
        return Files.exists(filePath);
    }

    // --- Métodos internos de FileSystemDocumentStorageService (mantenerlos sin @Override) ---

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
