package org.jala.university.application.service;

import org.jala.university.application.dto.AttachedDocumentDto;
import org.jala.university.application.mapper.AttachedDocumentMapper;
import org.jala.university.domain.entity.AttachedDocument;
import org.jala.university.domain.repository.AttachedDocumentRepository;
import org.jala.university.infrastructure.persistence.storage.LocalDocumentStorage;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implementation of the AttachedDocumentService.
 */
@Service
public final class AttachedDocumentServiceImpl implements AttachedDocumentService { // Made final

    private final AttachedDocumentRepository attachedDocumentRepository;
    private final AttachedDocumentMapper attachedDocumentMapper;
    private final LocalDocumentStorage localDocumentStorage;

    public AttachedDocumentServiceImpl(
            AttachedDocumentRepository attachedDocumentRepository,
            AttachedDocumentMapper attachedDocumentMapper,
            LocalDocumentStorage localDocumentStorage) {
        this.attachedDocumentRepository = attachedDocumentRepository;
        this.attachedDocumentMapper = attachedDocumentMapper;
        this.localDocumentStorage = localDocumentStorage;
    }

    public AttachedDocumentDto save(AttachedDocumentDto documentDto) {
        AttachedDocument entity = attachedDocumentMapper.mapFrom(documentDto);
        AttachedDocument savedEntity = attachedDocumentRepository.save(entity);
        return attachedDocumentMapper.mapTo(savedEntity);
    }

    public List<AttachedDocumentDto> findBySolicitudId(UUID solicitudId) {
        return attachedDocumentRepository.findBySolicitudId(solicitudId).stream()
                .map(attachedDocumentMapper::mapTo)
                .collect(Collectors.toList());
    }

    public AttachedDocumentDto findByDocumentId(UUID documentId) {
        AttachedDocument attachedDocument = attachedDocumentRepository.findById(documentId);
        if (attachedDocument == null) {
            throw new NoSuchElementException("Document not found");
        }
        return attachedDocumentMapper.mapTo(attachedDocument);
    }
}
