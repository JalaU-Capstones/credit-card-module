package org.jala.university.application.mapper;

import org.jala.university.application.dto.AttachedDocumentDto;
import org.jala.university.domain.entity.AttachedDocument;
import org.springframework.stereotype.Component;

@Component
public class AttachedDocumentMapper {

    /**
     * Maps an AttachedDocument entity to an AttachedDocumentDto.
     * This method is part of a Spring-managed component and should not be overridden directly.
     * If extension is required, consider using composition or a separate mapper.
     * @param document The AttachedDocument entity to map.
     * @return The mapped AttachedDocumentDto, or null if the input is null.
     */
    public AttachedDocumentDto mapTo(final AttachedDocument document) {
        if (document == null) {
            return null;
        }
        return new AttachedDocumentDto(
                document.getId(),
                document.getSolicitud() != null ? document.getSolicitud().getId() : null,
                document.getClienteId(),
                document.getDocumentType(),
                document.getDocumentFormat(),
                document.getFileName(),
                document.getUrlStorage(),
                document.getDocumentSize(),
                document.getCreatedAt(), // Use getCreatedAt from BaseEntity
                document.getUpdatedAt(), // Use getUpdatedAt from BaseEntity
                document.getUploadedAt()
        );
    }

    /**
     * Maps an AttachedDocumentDto to an AttachedDocument entity.
     * This method is part of a Spring-managed component and should not be overridden directly.
     * If extension is required, consider using composition or a separate mapper.
     * @param documentDto The AttachedDocumentDto to map.
     * @return The mapped AttachedDocument entity, or null if the input is null.
     */
    public AttachedDocument mapFrom(final AttachedDocumentDto documentDto) {
        if (documentDto == null) {
            return null;
        }
        AttachedDocument entity = new AttachedDocument();
        entity.setId(documentDto.documentId());
        entity.setClienteId(documentDto.clienteId());
        entity.setDocumentType(documentDto.documentType());
        entity.setDocumentFormat(documentDto.documentFormat());
        entity.setFileName(documentDto.fileName());
        entity.setUrlStorage(documentDto.urlStorage());
        entity.setDocumentSize(documentDto.documentSize());
        entity.setCreatedAt(documentDto.created()); // Use created from DTO
        entity.setUpdatedAt(documentDto.updated()); // Use updated from DTO
        entity.setUploadedAt(documentDto.uploadedAt());
        return entity;
    }
}
