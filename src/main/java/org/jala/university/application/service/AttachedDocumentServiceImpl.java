package org.jala.university.application.service;

import lombok.AllArgsConstructor;
import org.jala.university.application.dto.AttachedDocumentDto;
import org.jala.university.application.mapper.AttachedDocumentMapper;
import org.jala.university.domain.entity.AttachedDocument;
import org.jala.university.domain.repository.AttachedDocumentRepository;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;

@AllArgsConstructor
public final class AttachedDocumentServiceImpl implements AttachedDocumentService{

    private final AttachedDocumentRepository attachedDocumentRepository;
    private final AttachedDocumentMapper attachedDocumentMapper;

    @Override
    public AttachedDocumentDto save(AttachedDocumentDto documentDto) {
        AttachedDocument documentEntity = attachedDocumentMapper.mapFrom(documentDto);
        AttachedDocument saveDocuemntEntity = attachedDocumentRepository.save(documentEntity);
        return attachedDocumentMapper.mapTo(saveDocuemntEntity);
    }

    @Override
    public List<AttachedDocumentDto> findBySolicitudId(UUID solicitudId) {
        return attachedDocumentRepository
                .findBySolicitudId(solicitudId)
                .stream()
                .map(attachedDocumentMapper::mapTo)
                .toList();
    }


    @Override
    public AttachedDocumentDto findByDocumentId(UUID documentId) {
        AttachedDocument attachedDocument = attachedDocumentRepository.findById(documentId);
        if(attachedDocument == null){
            throw new NoSuchElementException("Document not found");
        }
        return attachedDocumentMapper.mapTo(attachedDocument);
    }
}
