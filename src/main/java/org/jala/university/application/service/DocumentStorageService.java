package org.jala.university.application.service;

import java.nio.file.Path;
import java.time.LocalDateTime;
import org.jala.university.domain.enums.DocumentType;
import org.jala.university.domain.enums.DocumentFormat;
import java.util.UUID; // Added for store method
import java.io.InputStream; // Added for saveDocument, loadDocument

/**
 * Servicio para gestionar el almacenamiento de documentos.
 *
 * @author Equipo de Desarrollo - Jala University
 * @version 1.0
 * @since 2024-01
 */
public interface DocumentStorageService {

    /**
     * Guarda un documento con el identificador y contenido proporcionados.
     *
     * @param documentId El identificador único para el documento.
     * @param content    El InputStream que contiene el contenido del documento.
     */
    void saveDocument(String documentId, InputStream content);

    /**
     * Carga un documento con el identificador dado.
     *
     * @param documentId El identificador único para el documento.
     * @return Un Optional que contiene el InputStream del documento si se encuentra,
     *         o un Optional vacío en caso contrario.
     */
    java.util.Optional<InputStream> loadDocument(String documentId);

    /**
     * Elimina un documento con el identificador dado.
     *
     * @param documentId El identificador único para el documento.
     */
    void deleteDocument(String documentId);

    /**
     * Verifica si un documento con el identificador dado existe.
     *
     * @param documentId El identificador único para el documento.
     * @return {@code true} si el documento existe, {@code false} en caso contrario.
     */
    boolean documentExists(String documentId);

    /**
     * Almacena un documento en el sistema de archivos.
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
    Path store(UUID clientId, DocumentType documentType, DocumentFormat documentFormat,
               String originalFileName, byte[] fileBytes, LocalDateTime uploadedAt);
}
