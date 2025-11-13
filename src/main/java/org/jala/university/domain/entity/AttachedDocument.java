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

    // No need to override getId() if BaseEntity provides it
}
