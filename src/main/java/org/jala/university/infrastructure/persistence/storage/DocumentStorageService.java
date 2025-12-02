package org.jala.university.infrastructure.persistence.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * Servicio encargado de almacenar físicamente los documentos adjuntos en el sistema de archivos.
 * Gestiona la creación de directorios, el guardado de archivos y la generación de rutas de almacenamiento.
 * Los documentos se guardan en un subdirectorio 'documents' dentro de la ruta base de almacenamiento configurada.
 *
 * @author Equipo de Desarrollo - Jala University
 * @version 1.0
 * @since 2024-01
 */
@Service
public class DocumentStorageService {

    @Value("${app.storage.base-path:storage}")
    private String baseStoragePath;

    private static final String DOCUMENTS_SUBDIRECTORY = "documents";

    /**
     * Almacena un documento en el sistema de archivos.
     * Genera un nombre de archivo único para evitar colisiones y organiza los archivos
     * en un subdirectorio 'documents' dentro de la ruta base de almacenamiento.
     *
     * @param fileContent El contenido del archivo como un array de bytes.
     * @param originalFileName El nombre original del archivo.
     * @return La ruta relativa del archivo almacenado dentro del directorio de almacenamiento base.
     * @throws IOException Si ocurre un error durante la operación de guardado del archivo.
     */
    public String storeDocument(byte[] fileContent, String originalFileName) throws IOException {
        if (fileContent == null || fileContent.length == 0) {
            throw new IOException("Failed to store empty file " + originalFileName);
        }

        // Crear la ruta completa al directorio de documentos
        Path documentStorageLocation = Paths.get(baseStoragePath, DOCUMENTS_SUBDIRECTORY)
                .toAbsolutePath().normalize();

        // Asegurarse de que el directorio exista
        Files.createDirectories(documentStorageLocation);

        // Generar un nombre de archivo único
        String fileExtension = "";
        int dotIndex = originalFileName.lastIndexOf('.');
        if (dotIndex > 0 && dotIndex < originalFileName.length() - 1) {
            fileExtension = originalFileName.substring(dotIndex);
        }
        String uniqueFileName = UUID.randomUUID().toString() + fileExtension;

        // Resolver la ruta de destino del archivo
        Path targetLocation = documentStorageLocation.resolve(uniqueFileName);

        // Copiar el archivo al destino
        Files.write(targetLocation, fileContent);

        // Devolver la ruta relativa para almacenar en la base de datos
        // Esto permite que la aplicación sea más flexible si la ruta base cambia
        return Paths.get(DOCUMENTS_SUBDIRECTORY, uniqueFileName).toString();
    }

    /**
     * Carga un documento almacenado físicamente.
     *
     * @param storagePath La ruta relativa del documento almacenado.
     * @return Los bytes del archivo.
     * @throws IOException Si ocurre un error al leer el archivo.
     */
    public byte[] loadDocumentAsBytes(String storagePath) throws IOException {
        Path filePath = Paths.get(baseStoragePath, storagePath).toAbsolutePath().normalize();
        if (!Files.exists(filePath)) {
            throw new IOException("File not found: " + storagePath);
        }
        return Files.readAllBytes(filePath);
    }

    /**
     * Elimina un documento almacenado físicamente.
     *
     * @param storagePath La ruta relativa del documento a eliminar.
     * @return true si el archivo fue eliminado exitosamente, false en caso contrario.
     * @throws IOException Si ocurre un error durante la eliminación del archivo.
     */
    public boolean deleteDocument(String storagePath) throws IOException {
        Path filePath = Paths.get(baseStoragePath, storagePath).toAbsolutePath().normalize();
        if (Files.exists(filePath)) {
            return Files.deleteIfExists(filePath);
        }
        return false;
    }
}
