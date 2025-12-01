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
        dto.setFileName(document.getFileName());
        dto.setStoragePath(document.getStoragePath()); // Reemplazar getUrlStorage()
        dto.setFileSize(document.getFileSize()); // Reemplazar getDocumentSize()
        dto.setContentType(document.getContentType());
        dto.setUploadedAt(document.getUploadedAt());
        // ... otros campos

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
        entity.setFileName(dto.getFileName());
        entity.setStoragePath(dto.getStoragePath()); // Reemplazar setUrlStorage()
        entity.setFileSize(dto.getFileSize()); // Reemplazar setDocumentSize()
        entity.setContentType(dto.getContentType());
        entity.setUploadedAt(dto.getUploadedAt());
        // ... otros campos

        return entity;
    }
}
