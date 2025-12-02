package org.jala.university.application.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import java.nio.file.Path;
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
import org.jala.university.domain.repository.AttachedDocumentRepository;
import org.jala.university.infrastructure.persistence.dao.CreditCardApplicationDAO;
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
    private final CreditCardApplicationDAO applicationRepository;
    private final EntityManager entityManager;

    /**
     * Constructor para AttachedDocumentServiceImpl.
     *
     * @param attachedDocumentRepository Repositorio para operaciones de persistencia de AttachedDocument.
     * @param attachedDocumentMapper Mapper para convertir entre DTO y entidad de AttachedDocument.
     * @param documentStorageService Servicio para el almacenamiento físico de documentos.
     * @param applicationRepository Repositorio para operaciones de persistencia de CreditCardApplication.
     * @param entityManager Gestor de entidades de JPA para operaciones de contexto de persistencia.
     */
    public AttachedDocumentServiceImpl(
            AttachedDocumentRepository attachedDocumentRepository,
            AttachedDocumentMapper attachedDocumentMapper,
            DocumentStorageService documentStorageService,
            CreditCardApplicationDAO applicationRepository,
            EntityManager entityManager) {
        this.attachedDocumentRepository = attachedDocumentRepository;
        this.attachedDocumentMapper = attachedDocumentMapper;
        this.documentStorageService = documentStorageService;
        this.applicationRepository = applicationRepository;
        this.entityManager = entityManager;
    }

    /**
     * Saves a document for the specified application using a fully managed
     * application entity to prevent detached entity version issues.
     * This method ensures the application entity is retrieved fresh from
     * the database to maintain persistence context integrity.
     *
     * @param application the application entity (may be detached)
     * @param document the document entity to save
     * @return the saved attached document entity
     * @throws EntityNotFoundException if the application cannot be found
     */
    @Override
    @Transactional
    public AttachedDocument saveDocumentForApplication(CreditCardApplication application, AttachedDocument document) {
        CreditCardApplication managedApplication = applicationRepository.findById(application.getId())
                .orElseThrow(() -> {
                    String errorMsg = "Application not found with ID: " + application.getId();
                    LOGGER.error(errorMsg);
                    return new EntityNotFoundException(errorMsg);
                });

        LOGGER.info("Using managed application entity with ID: {} and version: {}",
                    managedApplication.getId(), managedApplication.getVersion());

        document.setSolicitud(managedApplication);
        document.setClienteId(managedApplication.getUserId());
        document.setUploadedAt(LocalDateTime.now());

        if (document.getFileContent() == null || document.getFileContent().length == 0) {
            LOGGER.warn("Document {} has no file content. Skipping physical storage.", document.getFileName());
        } else {
            try {
                Path storedPath = documentStorageService.store(
                        managedApplication.getId(),
                        document.getDocumentType(),
                        document.getDocumentFormat(),
                        document.getFileName(),
                        document.getFileContent(),
                        document.getUploadedAt());
                document.setStoragePath(storedPath.toString());
                LOGGER.info("Document physical file saved to: {}", storedPath);
            } catch (Exception e) {
                LOGGER.error("Error storing physical document for {}: {}", document.getFileName(), e.getMessage(), e);
                throw new RuntimeException("Failed to store physical document: " + document.getFileName(), e);
            }
        }

        AttachedDocument savedDocument = attachedDocumentRepository.save(document);
        LOGGER.info("Successfully saved document metadata with ID: {} for application ID: {}",
                    savedDocument.getId(), managedApplication.getId());
        return savedDocument;
    }

    /**
     * Saves all documents for the application using a fully managed
     * application entity to prevent detached entity version issues.
     * This method ensures batch document saving with proper entity state management.
     *
     * @param application the application entity
     * @param documents list of documents to save
     * @return list of saved attached document entities
     * @throws EntityNotFoundException if the application cannot be found
     */
    @Override
    @Transactional
    public List<AttachedDocument> saveAllDocumentsForApplication(
            CreditCardApplication application, List<AttachedDocument> documents) {
        final UUID applicationId = application.getId();
        CreditCardApplication managedApplication = applicationRepository.findById(applicationId)
                .orElseThrow(() -> {
                    String errorMsg = "Application not found with ID: " + applicationId;
                    LOGGER.error(errorMsg);
                    return new EntityNotFoundException(errorMsg);
                });

        LOGGER.info("Saving {} documents for managed application ID: {} with version: {}",
                documents.size(), managedApplication.getId(), managedApplication.getVersion());

        if (managedApplication.getVersion() == null) {
            LOGGER.warn("Application version is null for ID: {}. Initializing to 0.",
                        managedApplication.getId());
            managedApplication.setVersion(0);
            managedApplication = applicationRepository.save(managedApplication);
            entityManager.flush();
            entityManager.refresh(managedApplication);
            LOGGER.info("Application version after flush and refresh: {}", managedApplication.getVersion());
        }

        List<AttachedDocument> savedDocuments = new ArrayList<>();
        for (AttachedDocument document : documents) {
            document.setSolicitud(managedApplication);
            document.setClienteId(managedApplication.getUserId());
            document.setUploadedAt(LocalDateTime.now());

            if (document.getFileContent() == null || document.getFileContent().length == 0) {
                LOGGER.warn("Document {} has no file content. Skipping physical storage.", document.getFileName());
            } else {
                try {
                    Path storedPath = documentStorageService.store(
                            managedApplication.getId(), // clientId
                            document.getDocumentType(),
                            document.getDocumentFormat(),
                            document.getFileName(),
                            document.getFileContent(),
                            document.getUploadedAt());
                    document.setStoragePath(storedPath.toString());
                    LOGGER.info("Document physical file saved to: {}", storedPath);
                } catch (Exception e) {
                    LOGGER.error("Error storing physical document for {}: {}",
                            document.getFileName(), e.getMessage(), e);
                    throw new RuntimeException("Failed to store physical document: " + document.getFileName(), e);
                }
            }
            AttachedDocument savedDocument = attachedDocumentRepository.save(document);
            savedDocuments.add(savedDocument);
            LOGGER.debug("Saved document metadata with ID: {} for application ID: {}",
                        savedDocument.getId(), managedApplication.getId());
        }
        LOGGER.info("Successfully saved all {} documents for application ID: {}",
                    savedDocuments.size(), managedApplication.getId());
        return savedDocuments;
    }

    /**
     * Determines the format of the document based on its file name.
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
