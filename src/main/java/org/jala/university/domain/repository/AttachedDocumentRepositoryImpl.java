package org.jala.university.domain.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.jala.university.domain.entity.AttachedDocument;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * JPA-based implementation of the {@link AttachedDocumentRepository}.
 * This class provides concrete data access operations for {@link AttachedDocument} entities
 * using an {@link EntityManager}.
 */
@Repository
public class AttachedDocumentRepositoryImpl implements AttachedDocumentRepository {

    @PersistenceContext
    private EntityManager entityManager;

    // No-argument constructor for Spring to use with @PersistenceContext
    public AttachedDocumentRepositoryImpl() {
    }

    /**
     * Saves a given attached document entity.
     *
     * @param entity The attached document to be saved.
     * @return The saved attached document entity.
     */
    @Override
    public AttachedDocument save(AttachedDocument entity) {
        if (entity.getId() == null) {
            entityManager.persist(entity);
            return entity;
        } else {
            return entityManager.merge(entity);
        }
    }

    /**
     * Retrieves an attached document by its ID.
     *
     * @param id The ID of the attached document to retrieve.
     * @return An {@link Optional} containing the attached document if found, or an empty {@link Optional} if not found.
     */
    @Override
    public Optional<AttachedDocument> findById(UUID id) {
        return Optional.ofNullable(entityManager.find(AttachedDocument.class, id));
    }

    /**
     * Deletes an attached document by its ID.
     *
     * @param id The ID of the attached document to delete.
     */
    @Override
    public void deleteById(UUID id) {
        AttachedDocument attachedDocument = entityManager.find(AttachedDocument.class, id);
        if (attachedDocument != null) {
            entityManager.remove(attachedDocument);
        }
    }

    /**
     * Deletes a given attached document entity.
     *
     * @param entity The attached document to be deleted.
     */
    @Override
    public void delete(AttachedDocument entity) {
        if (entityManager.contains(entity)) {
            entityManager.remove(entity);
        } else {
            // If the entity is detached, find it by ID and then remove
            AttachedDocument attachedDocument = entityManager.find(AttachedDocument.class, entity.getId());
            if (attachedDocument != null) {
                entityManager.remove(attachedDocument);
            }
        }
    }

    /**
     * Finds all {@link AttachedDocument} entities.
     *
     * @return A list of all attached documents.
     */
    @Override
    public List<AttachedDocument> findAll() {
        return entityManager.createQuery("SELECT doc FROM AttachedDocument doc",
                AttachedDocument.class).getResultList();
    }

    /**
     * Finds all {@link AttachedDocument} entities associated with a specific solicitud ID.
     *
     * @param solicitudId The unique identifier of the solicitud.
     * @return A list of attached documents for the given solicitud ID, or an empty list if none are found.
     */
    @Override
    public List<AttachedDocument> findBySolicitudId(UUID solicitudId) {
        return entityManager
                .createQuery(
                        "SELECT doc FROM AttachedDocument doc WHERE doc.solicitudId = :solicitudId",
                        AttachedDocument.class)
                .setParameter("solicitudId", solicitudId)
                .getResultList();
    }

    /**
     * Deletes all entities.
     */
    // Removed @Override as commons.Repository does not seem to have deleteAll()
    public void deleteAll() {
        entityManager.createQuery("DELETE FROM AttachedDocument").executeUpdate();
    }
}
