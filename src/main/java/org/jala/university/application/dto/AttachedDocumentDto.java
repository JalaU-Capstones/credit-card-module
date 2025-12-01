package org.jala.university.application.dto;

import java.time.LocalDateTime;
import java.util.UUID;
import org.jala.university.domain.enums.DocumentFormat;
import org.jala.university.domain.enums.DocumentType;

/**
 * DTO (Data Transfer Object) para transferir información de documentos adjuntos.
 * <p>
 * Esta clase encapsula los datos esenciales de un documento adjunto,
 * incluyendo metadatos y referencias a la solicitud y cliente asociados.
 * </p>
 *
 * @author Equipo de Desarrollo - Jala University
 * @version 1.1
 * @since 2024-01
 */
public class AttachedDocumentDto {

    private UUID id;
    private UUID solicitudId;
    private UUID clienteId;
    private DocumentType documentType;
    private DocumentFormat documentFormat;
    private String fileName;
    private String storagePath;
    private Long fileSize;
    private String contentType;
    private LocalDateTime uploadedAt;
    private LocalDateTime created;
    private LocalDateTime updated;

    /**
     * Obtiene el ID del documento.
     * @return el ID del documento.
     */
    public UUID getId() {
        return id;
    }

    /**
     * Establece el ID del documento.
     * @param id el ID del documento.
     */
    public void setId(UUID id) {
        this.id = id;
    }

    /**
     * Obtiene el ID de la solicitud.
     * @return el ID de la solicitud.
     */
    public UUID getSolicitudId() {
        return solicitudId;
    }

    /**
     * Establece el ID de la solicitud.
     * @param solicitudId el ID de la solicitud.
     */
    public void setSolicitudId(UUID solicitudId) {
        this.solicitudId = solicitudId;
    }

    /**
     * Obtiene el ID del cliente.
     * @return el ID del cliente.
     */
    public UUID getClienteId() {
        return clienteId;
    }

    /**
     * Establece el ID del cliente.
     * @param clienteId el ID del cliente.
     */
    public void setClienteId(UUID clienteId) {
        this.clienteId = clienteId;
    }

    /**
     * Obtiene el tipo de documento.
     * @return el tipo de documento.
     */
    public DocumentType getDocumentType() {
        return documentType;
    }

    /**
     * Establece el tipo de documento.
     * @param documentType el tipo de documento.
     */
    public void setDocumentType(DocumentType documentType) {
        this.documentType = documentType;
    }

    /**
     * Obtiene el formato del documento.
     * @return el formato del documento.
     */
    public DocumentFormat getDocumentFormat() {
        return documentFormat;
    }

    /**
     * Establece el formato del documento.
     * @param documentFormat el formato del documento.
     */
    public void setDocumentFormat(DocumentFormat documentFormat) {
        this.documentFormat = documentFormat;
    }

    /**
     * Obtiene el nombre del archivo.
     * @return el nombre del archivo.
     */
    public String getFileName() {
        return fileName;
    }

    /**
     * Establece el nombre del archivo.
     * @param fileName el nombre del archivo.
     */
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    /**
     * Obtiene la ruta de almacenamiento.
     * @return la ruta de almacenamiento.
     */
    public String getStoragePath() {
        return storagePath;
    }

    /**
     * Establece la ruta de almacenamiento.
     * @param storagePath la ruta de almacenamiento.
     */
    public void setStoragePath(String storagePath) {
        this.storagePath = storagePath;
    }

    /**
     * Obtiene el tamaño del archivo.
     * @return el tamaño del archivo.
     */
    public Long getFileSize() {
        return fileSize;
    }

    /**
     * Establece el tamaño del archivo.
     * @param fileSize el tamaño del archivo.
     */
    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    /**
     * Obtiene el tipo de contenido.
     * @return el tipo de contenido.
     */
    public String getContentType() {
        return contentType;
    }

    /**
     * Establece el tipo de contenido.
     * @param contentType el tipo de contenido.
     */
    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    /**
     * Obtiene la fecha de subida.
     * @return la fecha de subida.
     */
    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    /**
     * Establece la fecha de subida.
     * @param uploadedAt la fecha de subida.
     */
    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }

    /**
     * Obtiene la fecha de creación.
     * @return la fecha de creación.
     */
    public LocalDateTime getCreated() {
        return created;
    }

    /**
     * Establece la fecha de creación.
     * @param created la fecha de creación.
     */
    public void setCreated(LocalDateTime created) {
        this.created = created;
    }

    /**
     * Obtiene la fecha de actualización.
     * @return la fecha de actualización.
     */
    public LocalDateTime getUpdated() {
        return updated;
    }

    /**
     * Establece la fecha de actualización.
     * @param updated la fecha de actualización.
     */
    public void setUpdated(LocalDateTime updated) {
        this.updated = updated;
    }
}
