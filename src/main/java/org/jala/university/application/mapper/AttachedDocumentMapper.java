package org.jala.university.application.mapper;

import org.jala.university.application.dto.AttachedDocumentDto;
import org.jala.university.commons.application.mapper.Mapper;
import org.jala.university.domain.entity.AttachedDocument;

/**
 * Mapper for converting between {@link AttachedDocument} entity and {@link AttachedDocumentDto} DTO.
 * Implemented as a Singleton to ensure a single instance for mapping operations.
 */
public final class AttachedDocumentMapper implements Mapper<AttachedDocument, AttachedDocumentDto> {

    private static AttachedDocumentMapper instance;

    private AttachedDocumentMapper() {
        // Private constructor to prevent instantiation
    }

    /**
     * Returns the singleton instance of AttachedDocumentMapper.
     * @return The singleton instance.
     */
    public static synchronized AttachedDocumentMapper getInstance() {
        if (instance == null) {
            instance = new AttachedDocumentMapper();
        }
        return instance;
    }

    /**
     * Maps an {@link AttachedDocument} entity to an {@link AttachedDocumentDto}.
     * @param document The entity to map.
     * @return The mapped DTO, or null if the input entity is null.
     */
    @Override
    public AttachedDocumentDto mapTo(AttachedDocument document) {
        if (document == null) {
            return null;
        }
        return new AttachedDocumentDto(
                document.getDocumentId(),
                document.getSolicitudId(),
                document.getDocumentType(),
                document.getDocumentFormat(),
                document.getUrlStorage(),
                document.getDocumentSize(),
                document.getCreated(),
                document.getUpdated()
        );
    }

    /**
     * Maps an {@link AttachedDocumentDto} to an {@link AttachedDocument} entity.
     * @param documentDto The DTO to map.
     * @return The mapped entity, or null if the input DTO is null.
     */
    @Override
    public AttachedDocument mapFrom(AttachedDocumentDto documentDto) {
        if (documentDto == null) {
            return null;
        }
        AttachedDocument entity = new AttachedDocument();
        entity.setDocumentId(documentDto.documentId());
        entity.setSolicitudId(documentDto.solicitudId());
        entity.setDocumentType(documentDto.documentType());
        entity.setDocumentFormat(documentDto.documentFormat());
        entity.setUrlStorage(documentDto.urlStorage());
        entity.setDocumentSize(documentDto.documentSize());
        entity.setCreated(documentDto.created());
        entity.setUpdated(documentDto.updated());
        return entity;
    }
}
