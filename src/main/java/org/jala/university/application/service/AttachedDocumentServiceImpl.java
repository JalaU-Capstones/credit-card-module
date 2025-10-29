package org.jala.university.application.service;

import lombok.AllArgsConstructor;
import org.jala.university.application.dto.AttachedDocumentDto;
import org.jala.university.application.mapper.AttachedDocumentMapper;
import org.jala.university.domain.entity.AttachedDocument;
import org.jala.university.domain.entity.DocumentFormat;
import org.jala.university.domain.repository.AttachedDocumentRepository;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;

@AllArgsConstructor
public final class AttachedDocumentServiceImpl implements AttachedDocumentService{

    private final AttachedDocumentRepository attachedDocumentRepository;
    private final AttachedDocumentMapper attachedDocumentMapper;

    private static final long MAX_FILE_SIZE = 5 *1024 *1024;

    @Override
    public AttachedDocumentDto save(AttachedDocumentDto documentDto) {
        validateDocument(documentDto);
        AttachedDocument documentEntity = attachedDocumentMapper.mapFrom(documentDto);
        AttachedDocument saveDocumentEntity = attachedDocumentRepository.save(documentEntity);
        return attachedDocumentMapper.mapTo(saveDocumentEntity);
    }

    private void validateDocument(AttachedDocumentDto documentDto){
        if(documentDto.getDocumentSize() > MAX_FILE_SIZE){
            throw new IllegalArgumentException("El archivo excede el tamaño máximo permitido de 5 MB");
        }
        DocumentFormat format = documentDto.getDocumentFormat();
        if(format == null || ! (format == DocumentFormat.PDF || format == DocumentFormat.JPG || format == DocumentFormat.PNG)){
            throw new IllegalArgumentException("Formato de documento no permitido.");
        }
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
