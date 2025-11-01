package org.jala.university.application.service;

import lombok.AllArgsConstructor;
import org.jala.university.application.dto.AttachedDocumentDto;
import org.jala.university.application.mapper.AttachedDocumentMapper;
import org.jala.university.domain.entity.AttachedDocument;
import org.jala.university.domain.entity.DocumentFormat;
import org.jala.university.domain.entity.DocumentType;
import org.jala.university.domain.repository.AttachedDocumentRepository;
import org.jala.university.infrastructure.persistance.storage.LocalDocumentStorage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@AllArgsConstructor
public final class AttachedDocumentServiceImpl implements AttachedDocumentService {

    private final AttachedDocumentRepository attachedDocumentRepository;
    private final AttachedDocumentMapper attachedDocumentMapper;
    private final LocalDocumentStorage localDocumentStorage;

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    @Override
    public AttachedDocumentDto save(AttachedDocumentDto documentDto) {
        validateDocumentDto(documentDto);
        AttachedDocument documentEntity = attachedDocumentMapper.mapFrom(documentDto);
        AttachedDocument saveDocumentEntity = attachedDocumentRepository.save(documentEntity);
        return attachedDocumentMapper.mapTo(saveDocumentEntity);
    }

    private void validateDocumentDto(AttachedDocumentDto documentDto) {
        if (documentDto.getDocumentSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("El archivo excede el tamaño máximo permitido de 5 MB");
        }
        DocumentFormat format = documentDto.getDocumentFormat();
        if (format == null
                || !(format == DocumentFormat.PDF
                || format == DocumentFormat.JPG
                || format == DocumentFormat.PNG)) {
            throw new IllegalArgumentException("Formato de documento no permitido. SOlo se acepta PDF, JPG o PNG");
        }
    }

    private void validateDocument(File file, DocumentType type) {
        if (file == null || !file.exists()) {
            throw new IllegalArgumentException("El archivo no existe o es nulo");
        }
        if (file.length() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("El archivo excede el tamaño permitiedo de 5 MB");
        }
        String nameDocument = file.getName().toLowerCase();
        if (!(nameDocument.endsWith(".pdf") || nameDocument.endsWith(".jpg") || nameDocument.endsWith(".png"))) {
            throw new IllegalArgumentException("Formato de archivo no permitido. Solo se acepta PDF, JPG o PNG");
        }
        if (type == null) {
            throw new IllegalArgumentException("Debe especificarse el tipo de documento a adjuntar");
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
        if (attachedDocument == null) {
            throw new NoSuchElementException("Document not found");
        }
        return attachedDocumentMapper.mapTo(attachedDocument);
    }

    @Override
    public AttachedDocumentDto uploadDocument(UUID clienteId, DocumentType type, File file) {
        validateDocument(file, type);
        DocumentFormat format = findFormatFromFileName(file.getName());

        try {
            byte[] fileBytes = Files.readAllBytes(file.toPath());
            Path filePath = localDocumentStorage.store(clienteId, type, format, file.getName(), fileBytes);

            AttachedDocument documentEntity = new AttachedDocument();
            documentEntity.setClienteId(clienteId);
            documentEntity.setDocumentType(type);
            documentEntity.setDocumentFormat(format);
            documentEntity.setUrlStorage(filePath.toString());
            documentEntity.setDocumentSize(file.length());

            AttachedDocument saved = attachedDocumentRepository.save(documentEntity);
            return attachedDocumentMapper.mapTo(saved);
        } catch (IOException e) {
            throw new RuntimeException("Error al leer o almacenar el archivo: " + e.getMessage(), e);
        }
    }

    private DocumentFormat findFormatFromFileName(String fileName) {
        String extension = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
        return switch (extension) {
            case "pdf" -> DocumentFormat.PDF;
            case "jpg", "jpeg" -> DocumentFormat.JPG;
            case "png" -> DocumentFormat.PNG;
            default -> throw new IllegalArgumentException(
                    "Formato de archivo no válido, solo se permite PDF, JPG o PNG");
        };
    }
}
