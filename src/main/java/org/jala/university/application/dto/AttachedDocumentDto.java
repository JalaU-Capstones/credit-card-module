package org.jala.university.application.dto;

import java.time.LocalDateTime;
import java.util.UUID;
import org.jala.university.domain.enums.DocumentFormat;
import org.jala.university.domain.enums.DocumentType;

/**
 * DTO (Data Transfer Object) para transferir información de documentos adjuntos.
 * <p>
 * Este record encapsula los datos esenciales de un documento adjunto,
 * incluyendo metadatos y referencias a la solicitud y cliente asociados.
 * </p>
 *
 * @param id Identificador único del documento adjunto.
 * @param solicitudId Identificador único de la solicitud de tarjeta de crédito asociada.
 * @param clienteId Identificador único del cliente propietario del documento.
 * @param documentType El tipo de documento (por ejemplo, IDENTIFICACION, COMPROBANTE_INGRESOS).
 * @param documentFormat El formato del documento (por ejemplo, PDF, JPG, PNG).
 * @param fileName El nombre original del archivo del documento.
 * @param urlStorage La URL o ruta donde el documento está almacenado.
 * @param documentSize El tamaño del documento en bytes.
 * @param uploadedAt La marca de tiempo cuando el documento fue subido.
 * @param created La fecha y hora de creación del registro del documento.
 * @param updated La fecha y hora de la última actualización del registro del documento.
 *
 * @author Equipo de Desarrollo - Jala University
 * @version 1.0
 * @since 2024-01
 */
public record AttachedDocumentDto(
    UUID id,
    UUID solicitudId,
    UUID clienteId,
    DocumentType documentType,
    DocumentFormat documentFormat,
    String fileName,
    String urlStorage,
    Long documentSize,
    LocalDateTime uploadedAt,
    LocalDateTime created,
    LocalDateTime updated
) { } // Se añadió un espacio aquí
