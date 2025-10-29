package org.jala.university.application.mapper;

import org.jala.university.application.dto.AttachedDocumentDto;
import org.jala.university.commons.application.mapper.Mapper;
import org.jala.university.domain.entity.AttachedDocument;

public class AttachedDocumentMapper implements Mapper<AttachedDocument, AttachedDocumentDto> {
    public static AttachedDocumentMapper getInstance(){
        return new AttachedDocumentMapper();
    }
    @Override
    public AttachedDocumentDto mapTo(AttachedDocument document) {
        if(document == null){
            return null;
        }
        return AttachedDocumentDto.builder()
                .documentId(document.getDocumentId())
                .solicitudId(document.getSolicitudId())
                .documentType(document.getDocumentType())
                .urlStorage(document.getUrlStorage())
                .documentSize(document.getDocumentSize())
                .created(document.getCreated())
                .updated(document.getUpdated())
                .build();
    }

    @Override
    public AttachedDocument mapFrom(AttachedDocumentDto documentDto) {
        if(documentDto == null){
            return null;
        }
        return AttachedDocument.builder()
                .documentId(documentDto.getDocumentId())
                .solicitudId(documentDto.getSolicitudId())
                .documentType(documentDto.getDocumentType())
                .urlStorage(documentDto.getUrlStorage())
                .documentSize(documentDto.getDocumentSize())
                .created(documentDto.getCreated())
                .updated(documentDto.getUpdated())
                .build();
    }

}
