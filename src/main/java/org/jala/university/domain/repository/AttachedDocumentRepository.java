package org.jala.university.domain.repository;

import org.jala.university.commons.domain.repository.Repository;
import org.jala.university.domain.entity.AttachedDocument;

import java.util.List;
import java.util.UUID;

/**
 * Defines the contract for data access operations related to {@link AttachedDocument} entities.
 * This interface extends a generic {@link Repository} for common CRUD operations
 * and adds specific methods for querying attached documents.
 */
public interface AttachedDocumentRepository extends Repository<AttachedDocument, UUID> {

    // Los métodos save y findById se asumen que vienen de Repository<AttachedDocument, UUID>.
    // Si no es así, también deberían declararse aquí.

    /**
     * Deletes an attached document by its ID.
     *
     * @param id The ID of the attached document to delete.
     */
    void deleteById(UUID id);

    /**
     * Deletes a given attached document entity.
     *
     * @param entity The attached document to be deleted.
     */
    void delete(AttachedDocument entity);

    /**
     * Finds all {@link AttachedDocument} entities.
     *
     * @return A list of all attached documents.
     */
    List<AttachedDocument> findAll();

    /**
     * Retrieves a list of {@link AttachedDocument} entities associated with a specific solicitud ID.
     *
     * @param solicitudId The unique identifier of the solicitud.
     * @return A list of attached documents for the given solicitud ID, or an empty list if none are found.
     */
    List<AttachedDocument> findBySolicitudId(UUID solicitudId);
}
