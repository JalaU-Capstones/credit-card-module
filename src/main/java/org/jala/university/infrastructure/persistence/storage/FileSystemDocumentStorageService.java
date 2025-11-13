package org.jala.university.infrastructure.persistence.storage;

import org.jala.university.application.service.CreditCardService;
import org.jala.university.domain.enums.DocumentFormat;
import org.jala.university.domain.enums.DocumentType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime; // Import LocalDateTime
import java.time.format.DateTimeFormatter; // Import DateTimeFormatter
import java.util.UUID;

@Service
public final class FileSystemDocumentStorageService implements CreditCardService.DocumentStorageService {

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

    @Override
    public Path store(UUID clientId, DocumentType documentType, DocumentFormat documentFormat,
                      String originalFileName, byte[] fileBytes, LocalDateTime uploadedAt) { // Added uploadedAt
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

            String timestamp = uploadedAt.format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")); // Format timestamp
            String extension = getFileExtension(originalFileName);
            if (extension == null || extension.isEmpty()) {
                extension = documentFormat.name().toLowerCase();
            }

            String fileName = String.format("%s_%s_%s_%s.%s", // Updated filename format
                    timestamp,
                    documentType.name().toLowerCase(),
                    UUID.randomUUID().toString().substring(0, UNIQUE_ID_SUBSTRING_LENGTH),
                    originalFileName.replaceAll("[^a-zA-Z0-9.-]", "_"), // Sanitize filename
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

    @Override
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

    @Override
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
