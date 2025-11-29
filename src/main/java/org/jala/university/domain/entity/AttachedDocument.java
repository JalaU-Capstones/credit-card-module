package org.jala.university.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.jala.university.domain.enums.DocumentFormat;
import org.jala.university.domain.enums.DocumentType;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Represents an attached document entity in the domain layer.
 * This entity stores metadata about documents associated with credit card applications.
 */
@Entity
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "documents")
@EqualsAndHashCode(callSuper = true) // Added to include superclass fields in equals/hashCode
public final class AttachedDocument extends BaseEntity { // Extend the new BaseEntity

    /**
     * The unique identifier of the solicitud (credit card application) this document is attached to.
     */
    @Column(name = "solicitud_id")
    private UUID solicitudId;

    /**
     * The unique identifier of the client who owns this document.
     */
    @Column(nullable = false)
    private UUID clienteId;

    /**
     * The type of the document (e.g., IDENTIFICACION, COMPROBANTE_INGRESOS).
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentType documentType;

    /**
     * The format of the document (e.g., PDF, JPG, PNG).
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentFormat documentFormat;

    /**
     * The original file name of the document.
     */
    @Column(nullable = false)
    private String fileName;

    /**
     * The URL or path where the document is stored.
     */
    @Column(nullable = false)
    private String urlStorage;

    /**
     * The size of the document in bytes.
     */
    @Column(nullable = false)
    private Long documentSize;

    /**
     * The timestamp when the document was uploaded.
     */
    @Column(nullable = false)
    private LocalDateTime uploadedAt;

    /**
     * Transient field to hold the file content temporarily before storing it on the file system.
     * This field is not persisted to the database.
     */
    @Transient
    private byte[] fileContent;

    // Manually added getters and setters to resolve "cannot find symbol" errors
    public UUID getSolicitudId() {
        return solicitudId;
    }

    public void setSolicitudId(UUID solicitudId) {
        this.solicitudId = solicitudId;
    }

    public UUID getClienteId() {
        return clienteId;
    }

    public void setClienteId(UUID clienteId) {
        this.clienteId = clienteId;
    }

    public DocumentType getDocumentType() {
        return documentType;
    }

    public void setDocumentType(DocumentType documentType) {
        this.documentType = documentType;
    }

    public DocumentFormat getDocumentFormat() {
        return documentFormat;
    }

    public void setDocumentFormat(DocumentFormat documentFormat) {
        this.documentFormat = documentFormat;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getUrlStorage() {
        return urlStorage;
    }

    public void setUrlStorage(String urlStorage) {
        this.urlStorage = urlStorage;
    }

    public Long getDocumentSize() {
        return documentSize;
    }

    public void setDocumentSize(Long documentSize) {
        this.documentSize = documentSize;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }

    public byte[] getFileContent() {
        return fileContent;
    }

    public void setFileContent(byte[] fileContent) {
        this.fileContent = fileContent;
    }
}
