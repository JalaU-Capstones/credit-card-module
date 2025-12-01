package org.jala.university.application.service;

import org.jala.university.application.dto.AttachedDocumentDto;
import org.jala.university.domain.entity.AttachedDocument;
import org.jala.university.domain.entity.CreditCardApplication;

import java.util.List;

/**
 * Interfaz para el servicio de gestión de documentos adjuntos.
 * Define las operaciones disponibles para manejar documentos adjuntos
 * a solicitudes de tarjeta de crédito.
 *
 * @author Equipo de Desarrollo - Jala University
 * @version 1.0
 * @since 2024-01
 */
public interface AttachedDocumentService {

    /**
     * Saves a document for the specified application using a fully managed
     * application entity to prevent detached entity version issues.
     * This method ensures the application entity is retrieved fresh from
     * the database to maintain persistence context integrity.
     *
     * @param application the application entity (may be detached)
     * @param document the document entity to save
     * @return the saved attached document entity
     * @throws jakarta.persistence.EntityNotFoundException if the application cannot be found
     */
    AttachedDocument saveDocumentForApplication(CreditCardApplication application, AttachedDocument document);

    /**
     * Saves all documents for the application using a fully managed
     * application entity to prevent detached entity version issues.
     * This method ensures batch document saving with proper entity state management.
     *
     * @param application the application entity
     * @param documents list of documents to save
     * @return list of saved attached document entities
     * @throws jakarta.persistence.EntityNotFoundException if the application cannot be found
     */
    List<AttachedDocument> saveAllDocumentsForApplication(CreditCardApplication application,
                                                           List<AttachedDocument> documents);

    /**
     * Guarda un DTO de documento adjunto. Este método es para operaciones directas
     * con DTOs y no maneja el almacenamiento físico de archivos.
     *
     * @param documentDto El DTO del documento a guardar.
     * @return El DTO del documento guardado.
     */
    AttachedDocumentDto save(AttachedDocumentDto documentDto);
}
