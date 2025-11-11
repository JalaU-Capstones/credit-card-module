package org.jala.university.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jala.university.commons.domain.entity.BaseEntity;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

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
public final class AttachedDocument implements BaseEntity<UUID> {

    /**
     * The unique identifier of the attached document.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID documentId;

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
     * The creation timestamp of the document.
     * Ensure Spring Data JPA auditing is configured for automatic population.
     */
    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime created;

    /**
     * The last update timestamp of the document.
     * Ensure Spring Data JPA auditing is configured for automatic population.
     */
    @LastModifiedDate
    private LocalDateTime updated;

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

    /**
     * Returns the unique identifier of the document.
     *
     * @return The document's UUID.
     */
    @Override
    public UUID getId() {
        return documentId;
    }
}
