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
@Data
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
     * El nombre original del archivo del documento.
     */
    @Column(nullable = false)
    private String fileName;

    /**
     * La URL o ruta donde el documento está almacenado.
     */
    @Column(nullable = false)
    private String urlStorage;

    /**
     * El tamaño del documento en bytes.
     */
    @Column(nullable = false)
    private Long documentSize;

    /**
     * La marca de tiempo cuando el documento fue subido.
     */
    @Column(nullable = false)
    private LocalDateTime uploadedAt;

    /**
     * Campo transitorio para contener el contenido del archivo temporalmente antes de
     * almacenarlo en el sistema de archivos. Este campo no se persiste en la base de datos.
     */
    @Transient // Línea dividida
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
}
