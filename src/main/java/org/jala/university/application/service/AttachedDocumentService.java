package org.jala.university.application.service;

import org.jala.university.application.dto.AttachedDocumentDto;

import java.util.List;
import java.util.UUID;

public interface AttachedDocumentService {
    AttachedDocumentDto save (AttachedDocumentDto documentDto);
    List<AttachedDocumentDto> findBySolicitudId(UUID solicitudId);
    AttachedDocumentDto findByDocumentId(UUID documentId);
}
