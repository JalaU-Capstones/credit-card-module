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

import java.util.UUID;

@Primary
@Component
public final class LocalDocumentStorage implements DocumentStorageService {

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

    @Override
    public byte[] read(Path filePath) {
        try {
            return Files.readAllBytes(filePath);
        } catch (IOException e) {
            LOGGER.error("Error reading document from {}: {}", filePath, e.getMessage(), e);
            throw new RuntimeException("Error leyendo el documento: " + filePath, e);
        }
    }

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
