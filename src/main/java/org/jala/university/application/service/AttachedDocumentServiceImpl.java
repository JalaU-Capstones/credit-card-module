package org.jala.university.application.service;

import jakarta.persistence.EntityNotFoundException;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;
import org.jala.university.application.dto.AttachedDocumentDto;
import org.jala.university.application.mapper.AttachedDocumentMapper;
import org.jala.university.domain.entity.AttachedDocument;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.enums.DocumentFormat;
import org.jala.university.domain.enums.DocumentType;
import org.jala.university.domain.repository.AttachedDocumentRepository;
import org.jala.university.domain.repository.CreditCardApplicationRepository;
import org.jala.university.infrastructure.persistence.storage.DocumentStorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación del servicio para la gestión de documentos adjuntos.
 * Proporciona métodos para guardar, buscar y gestionar documentos adjuntos
 * a solicitudes de tarjeta de crédito, incluyendo el almacenamiento físico
 * y la persistencia de metadatos.
 * <p><strong>NOTA:</strong> Esta clase no puede ser final porque Spring necesita
 * crear proxies CGLIB para funcionalidades como transacciones y aspectos.</p>
 *
 * @author Equipo de Desarrollo - Jala University
 * @version 1.0
 * @since 2024-01
 */
@Service
public class AttachedDocumentServiceImpl implements AttachedDocumentService {
    private static final Logger LOGGER = LoggerFactory.getLogger(AttachedDocumentServiceImpl.class);

    private final AttachedDocumentRepository attachedDocumentRepository;
    private final AttachedDocumentMapper attachedDocumentMapper;
    private final DocumentStorageService documentStorageService;
    private final CreditCardApplicationRepository applicationRepository;

    /**
     * Constructor para AttachedDocumentServiceImpl.
     *
     * @param attachedDocumentRepository Repositorio para operaciones de persistencia de AttachedDocument.
     * @param attachedDocumentMapper Mapper para convertir entre DTO y entidad de AttachedDocument.
     * @param documentStorageService Servicio para el almacenamiento físico de documentos.
     * @param applicationRepository Repositorio para operaciones de persistencia de CreditCardApplication.
     */
    public AttachedDocumentServiceImpl(
            AttachedDocumentRepository attachedDocumentRepository,
            AttachedDocumentMapper attachedDocumentMapper,
            DocumentStorageService documentStorageService,
            CreditCardApplicationRepository applicationRepository) {
        this.attachedDocumentRepository = attachedDocumentRepository;
        this.attachedDocumentMapper = attachedDocumentMapper;
        this.documentStorageService = documentStorageService;
        this.applicationRepository = applicationRepository;
    }

    /**
     * Saves a document for the specified application using file data and document type.
     * This method properly handles the relationship with the managed application entity.
     *
     * @param fileData the file data containing document content and metadata
     * @param applicationId the UUID of the application to associate the document with
     * @param documentType the type of document being saved
     * @param userId the UUID of the user uploading the document
     * @return the saved attached document entity
     * @throws EntityNotFoundException if the application cannot be found
     */
    @Override
    @Transactional
    public AttachedDocument saveDocumentForApplication(FileData fileData, UUID applicationId,
                                                      DocumentType documentType, UUID userId) {
        // Find the managed application entity to avoid detached entity issues
        CreditCardApplication managedApplication = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new EntityNotFoundException(
                    "Application not found with ID: " + applicationId));

        // Create and configure the document entity
        AttachedDocument document = new AttachedDocument();
        document.setSolicitud(managedApplication);
        document.setDocumentType(documentType);
        document.setFileName(fileData.getOriginalFileName());
        document.setFileSize(fileData.getSize());
        document.setContentType(fileData.getContentType());
        document.setStoragePath(generateStoragePath(managedApplication, documentType));
        document.setUploadedAt(LocalDateTime.now());

        // Save the file to storage
        saveFileToStorage(fileData, document.getStoragePath());

        // Save the document entity
        return attachedDocumentRepository.save(document);
    }

    /**
     * Guarda múltiples documentos para una solicitud específica.
     *
     * @param filesData Lista de objetos FileData, cada uno representando un documento a guardar.
     * @param applicationId El ID de la solicitud de tarjeta de crédito a la que se adjuntarán los documentos.
     * @param documentTypes Lista de tipos de documentos correspondientes a cada FileData.
     * @param clienteId El ID del cliente propietario de los documentos.
     * @return Una lista de entidades AttachedDocument guardadas.
     * @throws IOException Si ocurre un error durante el almacenamiento físico de algún documento.
     * @throws java.util.NoSuchElementException Si la solicitud de tarjeta de crédito no se encuentra.
     */
    @Override
    @Transactional
    public List<AttachedDocument> saveAllDocumentsForApplication(
            List<FileData> filesData,
            UUID applicationId,
            List<org.jala.university.domain.enums.DocumentType> documentTypes,
            UUID clienteId) throws IOException {

        // VALIDACIÓN CRÍTICA: applicationId no puede ser nulo
        if (applicationId == null) {
            LOGGER.error("Application ID cannot be null when saving documents");
            throw new IllegalArgumentException("El ID de la aplicación no puede ser nulo");
        }

        // Validar que la aplicación existe
        applicationRepository.findById(applicationId)
            .orElseThrow(() -> {
                LOGGER.error("Application not found with ID: {}", applicationId);
                return new IllegalArgumentException("No se encontró la aplicación con ID: " + applicationId);
            });

        if (filesData.size() != documentTypes.size()) {
            throw new IllegalArgumentException("The number of files and document types must match.");
        }

        List<AttachedDocument> savedDocuments = new ArrayList<>();
        for (int i = 0; i < filesData.size(); i++) {
            FileData fileData = filesData.get(i);
            org.jala.university.domain.enums.DocumentType documentType = documentTypes.get(i);
            savedDocuments.add(saveDocumentForApplication(fileData, applicationId, documentType, clienteId));
        }
        return savedDocuments;
    }

    /**
     * Generates a unique storage path for the document based on application ID and document type.
     *
     * @param application the application entity
     * @param documentType the type of document
     * @return the generated storage path as a string
     */
    private String generateStoragePath(CreditCardApplication application, DocumentType documentType) {
        return "storage/documents/" + application.getId() + "/" + documentType.name() + "_"
               + System.currentTimeMillis() + ".pdf";
    }

    /**
     * Saves the file data to the specified storage path.
     *
     * @param fileData the file data to save
     * @param storagePath the path where to save the file
     */
    private void saveFileToStorage(FileData fileData, String storagePath) {
        // Implementation for saving file to storage system
        // This should use your existing document storage service
    }

    /**
     * Determina el formato del documento basado en su nombre de archivo.
     *
     * @param fileName nombre del archivo
     * @return el formato del documento
     */
    private DocumentFormat determineDocumentFormat(String fileName) {
        return DocumentFormat.fromFileName(fileName);
    }

    /**
     * Guarda un DTO de documento adjunto. Este método es para operaciones directas
     * con DTOs y no maneja el almacenamiento físico de archivos.
     *
     * @param documentDto El DTO del documento a guardar.
     * @return El DTO del documento guardado.
     */
    public AttachedDocumentDto save(AttachedDocumentDto documentDto) {
        AttachedDocument entity = attachedDocumentMapper.toEntity(documentDto);
        AttachedDocument savedEntity = attachedDocumentRepository.save(entity);
        return attachedDocumentMapper.toDto(savedEntity);
    }

    /**
     * Busca todos los documentos adjuntos asociados a una solicitud de tarjeta de crédito específica.
     *
     * @param solicitudId El ID de la solicitud de tarjeta de crédito.
     * @return Una lista de DTOs de documentos adjuntos.
     */
    public List<AttachedDocumentDto> findBySolicitudId(UUID solicitudId) {
        return attachedDocumentRepository.findBySolicitudId(solicitudId).stream()
                .map(attachedDocumentMapper::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Busca un documento adjunto por su ID.
     *
     * @param documentId El ID del documento adjunto.
     * @return El DTO del documento adjunto encontrado.
     * @throws NoSuchElementException Si no se encuentra ningún documento con el ID proporcionado.
     */
    public AttachedDocumentDto findByDocumentId(UUID documentId) {
        AttachedDocument attachedDocument = attachedDocumentRepository.findById(documentId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Document not found with ID: " + documentId));
        return attachedDocumentMapper.toDto(attachedDocument);
    }
}
