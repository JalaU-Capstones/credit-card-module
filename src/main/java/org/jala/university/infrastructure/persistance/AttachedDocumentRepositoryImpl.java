package org.jala.university.infrastructure.persistance;

import jakarta.persistence.EntityManager;
import org.jala.university.commons.infrastructure.persistance.CrudRepository;
import org.jala.university.domain.entity.AttachedDocument;
import org.jala.university.domain.repository.AttachedDocumentRepository;

import java.util.List;
import java.util.UUID;

public final class AttachedDocumentRepositoryImpl
        extends CrudRepository<AttachedDocument, UUID>
        implements AttachedDocumentRepository {

    public AttachedDocumentRepositoryImpl(EntityManager entityManager) {
        super(AttachedDocument.class, entityManager);
    }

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
