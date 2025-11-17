package org.jala.university.application.service;

import java.io.InputStream;
import java.util.Optional;

/**
 * Interface for document storage operations.
 */
public interface DocumentStorageService {
    /**
     * Saves a document with the given ID and content.
     * @param documentId The unique identifier for the document.
     * @param content The InputStream containing the document's content.
     */
    void saveDocument(String documentId, InputStream content);

    /**
     * Loads a document with the given ID.
     * @param documentId The unique identifier for the document.
     * @return An Optional containing the InputStream of the document if found, empty otherwise.
     */
    Optional<InputStream> loadDocument(String documentId);

    /**
     * Deletes a document with the given ID.
     * @param documentId The unique identifier for the document.
     */
    void deleteDocument(String documentId);

    /**
     * Checks if a document with the given ID exists.
     * @param documentId The unique identifier for the document.
     * @return true if the document exists, false otherwise.
     */
    boolean documentExists(String documentId);
}
