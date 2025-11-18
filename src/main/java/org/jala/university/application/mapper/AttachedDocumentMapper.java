package org.jala.university.application.mapper;

import org.jala.university.application.dto.AttachedDocumentDto;
import org.jala.university.domain.entity.AttachedDocument;
import org.springframework.stereotype.Component;

/**
 * Mapper for converting between {@link AttachedDocument} entities and {@link AttachedDocumentDto} DTOs.
 */
@Component
public class AttachedDocumentMapper {

    /**
     * Maps an {@link AttachedDocument} entity to an {@link AttachedDocumentDto} DTO.
     *
     * @param document The {@link AttachedDocument} entity to map.
     * @return A new {@link AttachedDocumentDto} instance.
     */
    public AttachedDocumentDto mapTo(final AttachedDocument document) {
        if (document == null) {
            return null;
        }
        return new AttachedDocumentDto(
                document.getId(),
                document.getSolicitudId(),
                document.getClienteId(), // Added clienteId
                document.getDocumentType(),
                document.getDocumentFormat(),
                document.getFileName(),
                document.getUrlStorage(),
                document.getDocumentSize(),
                document.getCreatedAt(),
                document.getUpdatedAt(),
                document.getUploadedAt()
        );
    }

    /**
     * Maps an {@link AttachedDocumentDto} DTO to an {@link AttachedDocument} entity.
     *
     * @param documentDto The {@link AttachedDocumentDto} DTO to map.
     * @return A new {@link AttachedDocument} instance.
     */
    public AttachedDocument mapFrom(final AttachedDocumentDto documentDto) {
        if (documentDto == null) {
            return null;
        }
        AttachedDocument entity = new AttachedDocument();
        entity.setId(documentDto.documentId());
        entity.setSolicitudId(documentDto.solicitudId());
        entity.setClienteId(documentDto.clienteId());
        entity.setDocumentType(documentDto.documentType());
        entity.setDocumentFormat(documentDto.documentFormat());
        entity.setFileName(documentDto.fileName());
        entity.setUrlStorage(documentDto.urlStorage());
        entity.setDocumentSize(documentDto.documentSize());
        entity.setCreatedAt(documentDto.created());
        entity.setUpdatedAt(documentDto.updated());
        entity.setUploadedAt(documentDto.uploadedAt());
        return entity;
    }
}
