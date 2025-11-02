package org.jala.university.infrastructure.persistance.storage;

import org.jala.university.application.service.CreditCardService;
import org.jala.university.domain.entity.DocumentFormat;
import org.jala.university.domain.entity.DocumentType;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.UUID;

@Component
public final class LocalDocumentStorage implements CreditCardService.DocumentStorageService {
    private static final String STORAGE_ROOT = "storage/documents";
    public LocalDocumentStorage() {
        try {
            Files.createDirectories(Paths.get(STORAGE_ROOT));
        } catch (IOException e) {
            throw new IllegalArgumentException("No se puede inicializar el directorio de almacenamiento", e);
        }
    }

    @Override
    public Path store(UUID clienteId,
                      DocumentType documentType,
                      DocumentFormat documentFormat,
                      String originalFileName,
                      byte[] fileBytes) {
        try {
            String folderName = String.format("solicitud_temp_cliente-%s", clienteId); //Esto SE DEBE MODIFICAR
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

            return filePath;
        } catch (IOException e) {
            throw new RuntimeException("Error guardando documento: " + originalFileName, e);
        }
    }

    @Override
    public byte[] read(Path filePath) {
        try {
            return Files.readAllBytes(filePath);
        } catch (IOException e) {
            throw new RuntimeException("Error leyendo el documento: " + filePath, e);
        }
    }

    @Override
    public void delete(Path filePath) {
        try {
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            throw new RuntimeException("Error eliminando el documento: " + filePath, e);
        }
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
