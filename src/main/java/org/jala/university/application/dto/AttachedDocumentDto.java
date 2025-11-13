package org.jala.university.application.dto;

import org.jala.university.domain.enums.DocumentFormat;
import org.jala.university.domain.enums.DocumentType;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for representing an attached document.
 *
 * @param documentId The unique identifier of the document.
 * @param solicitudId The unique identifier of the solicitud this document is attached to.
 * @param clienteId The unique identifier of the client this document belongs to.
 * @param documentType The type of the document.
 * @param documentFormat The format of the document.
 * @param fileName The original file name of the document.
 * @param urlStorage The URL or path where the document is stored.
 * @param documentSize The size of the document in bytes.
 * @param created The creation timestamp of the document.
 * @param updated The last update timestamp of the document.
 * @param uploadedAt The timestamp when the document was uploaded.
 */
public record AttachedDocumentDto(
        UUID documentId,
        UUID solicitudId,
        UUID clienteId, // Added clienteId
        DocumentType documentType,
        DocumentFormat documentFormat,
        String fileName,
        String urlStorage,
        Long documentSize,
        LocalDateTime created,
        LocalDateTime updated,
        LocalDateTime uploadedAt
) {
}
