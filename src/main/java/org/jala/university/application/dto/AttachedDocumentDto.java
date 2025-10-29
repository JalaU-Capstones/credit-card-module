package org.jala.university.application.dto;

import lombok.Builder;
import lombok.Data;
import org.jala.university.domain.entity.DocumentFormat;
import org.jala.university.domain.entity.DocumentType;

import java.util.Date;
import java.util.UUID;

@Builder
@Data
public class AttachedDocumentDto {
    private UUID documentId;
    private UUID solicitudId;
    private DocumentType documentType;
    private DocumentFormat documentFormat;
    private String urlStorage;
    private Long documentSize;
    private Date created;
    private Date updated;
}
