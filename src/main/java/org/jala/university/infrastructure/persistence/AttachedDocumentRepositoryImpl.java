package org.jala.university.infrastructure.persistence;

import jakarta.persistence.EntityManager;
import org.jala.university.commons.infrastructure.persistance.CrudRepository;
import org.jala.university.domain.entity.AttachedDocument;
import org.jala.university.domain.repository.AttachedDocumentRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * JPA-based implementation of the {@link AttachedDocumentRepository}.
 * This class provides concrete data access operations for {@link AttachedDocument} entities
 * using an {@link EntityManager}.
 */
@Repository
public class AttachedDocumentRepositoryImpl
        extends CrudRepository<AttachedDocument, UUID>
        implements AttachedDocumentRepository {

    /**
     * Constructs an {@code AttachedDocumentRepositoryImpl} with the given {@link EntityManager}.
     *
     * @param entityManager The {@link EntityManager} to be used for database operations.
     */
    public AttachedDocumentRepositoryImpl(EntityManager entityManager) {
        super(AttachedDocument.class, entityManager);
    }

    /**
     * Finds all {@link AttachedDocument} entities associated with a specific solicitud ID.
     *
     * @param solicitudId The unique identifier of the solicitud.
     * @return A list of attached documents for the given solicitud ID, or an empty list if none are found.
     */
    @Override
    public List<AttachedDocument> findBySolicitudId(UUID solicitudId) {
        return getEntityManager()
                .createQuery(
                        "SELECT doc FROM AttachedDocument doc WHERE doc.solicitudId = :solicitudId",
                        AttachedDocument.class)
                .setParameter("solicitudId", solicitudId)
                .getResultList();
    }
}
