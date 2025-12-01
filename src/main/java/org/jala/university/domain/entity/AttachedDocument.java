package org.jala.university.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.jala.university.domain.enums.DocumentFormat;
import org.jala.university.domain.enums.DocumentType;

/**
 * Entidad que representa un documento adjunto a una solicitud de tarjeta de crédito.
 * <p>
 * Los documentos pueden ser archivos PDF, imágenes u otros formatos que respalden
 * la información proporcionada por el solicitante (identificación, comprobantes de
 * ingresos, etc.).
 * </p>
 *
 * @author Equipo de Desarrollo - Jala University
 * @version 1.0
 * @since 2024-01
 */
@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "attached_documents")
@EqualsAndHashCode(callSuper = true)
public class AttachedDocument extends BaseEntity {

    /**
     * La solicitud de tarjeta de crédito a la que este documento está adjunto.
     * Esta es una relación Many-to-One con la entidad CreditCardApplication.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "solicitud_id", nullable = false)
    private CreditCardApplication solicitud;

    /**
     * El identificador único del cliente propietario de este documento.
     */
    @Column(nullable = false)
    private UUID clienteId;

    /**
     * El tipo de documento (por ejemplo, IDENTIFICACION, COMPROBANTE_INGRESOS).
     * Se almacena como String en la base de datos.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentType documentType;

    /**
     * El formato del documento (por ejemplo, PDF, JPG, PNG).
     * Se almacena como String en la base de datos.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentFormat documentFormat;

    /**
     * Nombre original del archivo cuando fue subido.
     */
    @Column(name = "file_name", nullable = false)
    private String fileName;

    /**
     * Ruta de almacenamiento del documento en el sistema de archivos.
     */
    @Column(name = "storage_path", nullable = false)
    private String storagePath;

    /**
     * Tamaño del archivo en bytes.
     */
    @Column(name = "file_size")
    private Long fileSize;

    /**
     * Tipo de contenido MIME del documento.
     */
    @Column(name = "content_type")
    private String contentType;

    /**
     * Fecha y hora en que el documento fue subido.
     */
    @Column(name = "uploaded_at")
    private LocalDateTime uploadedAt;

    /**
     * Campo transitorio para contener el contenido del archivo temporalmente antes de
     * almacenarlo en el sistema de archivos. Este campo no se persiste en la base de datos.
     */
    @Transient
    private byte[] fileContent;

    /**
     * Obtiene la solicitud de tarjeta de crédito a la que este documento está adjunto.
     *
     * @return La entidad {@link CreditCardApplication} asociada.
     */
    public CreditCardApplication getSolicitud() {
        return solicitud;
    }

    /**
     * Establece la solicitud de tarjeta de crédito a la que este documento está adjunto.
     *
     * @param solicitud La entidad {@link CreditCardApplication} a asociar.
     */
    public void setSolicitud(CreditCardApplication solicitud) {
        this.solicitud = solicitud;
    }

    /**
     * Obtiene el identificador único del cliente propietario de este documento.
     *
     * @return El {@link UUID} del cliente.
     */
    public UUID getClienteId() {
        return clienteId;
    }

    /**
     * Establece el identificador único del cliente propietario de este documento.
     *
     * @param clienteId El {@link UUID} del cliente.
     */
    public void setClienteId(UUID clienteId) {
        this.clienteId = clienteId;
    }

    /**
     * Obtiene el tipo de documento (por ejemplo, IDENTIFICACION, COMPROBANTE_INGRESOS).
     *
     * @return El {@link DocumentType} del documento.
     */
    public DocumentType getDocumentType() {
        return documentType;
    }

    /**
     * Establece el tipo de documento (por ejemplo, IDENTIFICACION, COMPROBANTE_INGRESOS).
     *
     * @param documentType El {@link DocumentType} del documento.
     */
    public void setDocumentType(DocumentType documentType) {
        this.documentType = documentType;
    }

    /**
     * Obtiene el formato del documento.
     *
     * @return el formato del documento.
     */
    public DocumentFormat getDocumentFormat() {
        return documentFormat;
    }

    /**
     * Establece el formato del documento.
     *
     * @param documentFormat el formato del documento.
     */
    public void setDocumentFormat(DocumentFormat documentFormat) {
        this.documentFormat = documentFormat;
    }

    /**
     * Obtiene el nombre original del archivo.
     *
     * @return el nombre original del archivo
     */
    public String getFileName() {
        return fileName;
    }

    /**
     * Establece el nombre original del archivo.
     *
     * @param fileName el nombre original del archivo
     */
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    /**
     * Obtiene la ruta de almacenamiento del documento.
     *
     * @return la ruta de almacenamiento
     */
    public String getStoragePath() {
        return storagePath;
    }

    /**
     * Establece la ruta de almacenamiento del documento.
     *
     * @param storagePath la ruta de almacenamiento
     */
    public void setStoragePath(String storagePath) {
        this.storagePath = storagePath;
    }

    /**
     * Obtiene el tamaño del archivo en bytes.
     *
     * @return el tamaño del archivo en bytes
     */
    public Long getFileSize() {
        return fileSize;
    }

    /**
     * Establece el tamaño del archivo en bytes.
     *
     * @param fileSize el tamaño del archivo en bytes
     */
    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    /**
     * Obtiene el tipo de contenido MIME del documento.
     *
     * @return el tipo de contenido MIME
     */
    public String getContentType() {
        return contentType;
    }

    /**
     * Establece el tipo de contenido MIME del documento.
     *
     * @param contentType el tipo de contenido MIME
     */
    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    /**
     * Obtiene la fecha y hora de subida del documento.
     *
     * @return la fecha y hora de subida
     */
    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    /**
     * Establece la fecha y hora de subida del documento.
     *
     * @param uploadedAt la fecha y hora de subida
     */
    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }

    /**
     * Obtiene el contenido del archivo.
     *
     * @return el contenido del archivo en un array de bytes.
     */
    public byte[] getFileContent() {
        return fileContent;
    }

    /**
     * Establece el contenido del archivo.
     *
     * @param fileContent el contenido del archivo en un array de bytes.
     */
    public void setFileContent(byte[] fileContent) {
        this.fileContent = fileContent;
    }
}
