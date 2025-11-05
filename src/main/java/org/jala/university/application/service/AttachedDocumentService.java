package org.jala.university.application.service;

import org.jala.university.application.dto.AttachedDocumentDto;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.entity.DocumentType;

import java.io.File;
import java.util.List;
import java.util.UUID;

/**
 * Defines the contract for managing attached documents related to credit card applications.
 * Implementations of this interface provide business logic for document operations.
 */
public interface AttachedDocumentService {

    /**
     * Saves an attached document.
     *
     * @param documentDto The {@link AttachedDocumentDto} containing the document details to save.
     * @return The saved {@link AttachedDocumentDto} with updated information, such as document ID.
     */
    AttachedDocumentDto save(AttachedDocumentDto documentDto);

    /**
     * Retrieves a list of attached documents for a given solicitud ID.
     *
     * @param solicitudId The unique identifier of the solicitud.
     * @return A list of {@link AttachedDocumentDto} associated with the solicitud, or an empty list if none are found.
     */
    List<AttachedDocumentDto> findBySolicitudId(UUID solicitudId);

    /**
     * Retrieves an attached document by its unique document ID.
     *
     * @param documentId The unique identifier of the document.
     * @return The {@link AttachedDocumentDto} corresponding to the document ID, or {@code null} if not found.
     */
    AttachedDocumentDto findByDocumentId(UUID documentId);

    /**
     * Uploads a document associated with a client and a specific document type.
     * This method handles the storage of the file and returns its DTO representation.
     *
     * @param clienteId The unique identifier of the client.
     * @param type The {@link DocumentType} of the document being uploaded.
     * @param file The {@link File} object representing the document to upload.
     * @return The {@link AttachedDocumentDto} representing the uploaded document.
     */
    AttachedDocumentDto uploadDocument(UUID clienteId, DocumentType type, File file);

    /**
     * Validates that all required documents for the given credit card application are present.
     *
     * @param application The credit card application to validate.
     * @return A list of error messages, or an empty list if all documents are valid.
     */
    List<String> validateApplicationDocuments(CreditCardApplication application);
}
