package org.jala.university.application.mapper;

import org.jala.university.application.dto.AttachedDocumentDto;
import org.jala.university.domain.entity.AttachedDocument;
import org.springframework.stereotype.Component;

/**
 * Mapper para convertir entre entidades AttachedDocument y DTOs.
 * Proporciona métodos para mapear en ambas direcciones.
 */
@Component
public class AttachedDocumentMapper {

    /**
     * Convierte una entidad AttachedDocument a su DTO correspondiente.
     *
     * @param document la entidad documento a convertir
     * @return el DTO del documento
     */
    public AttachedDocumentDto toDto(AttachedDocument document) {
        if (document == null) {
            return null;
        }

        AttachedDocumentDto dto = new AttachedDocumentDto();
        dto.setId(document.getId());
        // Corrected: Get solicitudId from the associated CreditCardApplication entity
        dto.setSolicitudId(document.getSolicitud() != null ? document.getSolicitud().getId() : null);
        dto.setClienteId(document.getClienteId());
        dto.setDocumentType(document.getDocumentType());
        dto.setDocumentFormat(document.getDocumentFormat());
        dto.setFileName(document.getFileName());
        dto.setStoragePath(document.getStoragePath());
        dto.setFileSize(document.getFileSize());
        dto.setContentType(document.getContentType());
        dto.setUploadedAt(document.getUploadedAt());
        dto.setCreated(document.getCreatedAt());
        dto.setUpdated(document.getUpdatedAt());

        return dto;
    }

    /**
     * Convierte un DTO AttachedDocumentDto a su entidad correspondiente.
     *
     * @param dto el DTO a convertir
     * @return la entidad documento
     */
    public AttachedDocument toEntity(AttachedDocumentDto dto) {
        if (dto == null) {
            return null;
        }

        AttachedDocument entity = new AttachedDocument();
        entity.setId(dto.getId());
        // Removed: AttachedDocument entity does not have a setSolicitudId(UUID) method.
        // The 'solicitud' relationship should be set by providing a CreditCardApplication object.
        entity.setClienteId(dto.getClienteId());
        entity.setDocumentType(dto.getDocumentType());
        entity.setDocumentFormat(dto.getDocumentFormat());
        entity.setFileName(dto.getFileName());
        entity.setStoragePath(dto.getStoragePath());
        entity.setFileSize(dto.getFileSize());
        entity.setContentType(dto.getContentType());
        entity.setUploadedAt(dto.getUploadedAt());
        entity.setCreatedAt(dto.getCreated());
        entity.setUpdatedAt(dto.getUpdated());

        return entity;
    }
}
