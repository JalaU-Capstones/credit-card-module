package org.jala.university.infrastructure.persistence;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.util.Optional;
import org.jala.university.domain.entity.AuditLog;
import org.jala.university.infrastructure.util.JpaUtil;

/**
 * Implementation of the {@link AuditRepository} interface for persisting {@link AuditLog} entities.
 * This class uses JPA/Hibernate for database interactions.
 */
public final class AuditRepositoryImpl implements AuditRepository {

    private final EntityManager entityManager;

    /**
     * Constructs an {@code AuditRepositoryImpl} and initializes the {@link EntityManager}.
     */
    public AuditRepositoryImpl() {
        this.entityManager = JpaUtil.getEntityManager();
    }

    /**
     * Saves a given {@link AuditLog} entity to the database.
     *
     * @param auditLog The audit log to save.
     * @throws RuntimeException if the audit log fails to be saved.
     */
    @Override
    public void save(final AuditLog auditLog) {
        try {
            entityManager.getTransaction().begin();
            entityManager.persist(auditLog);
            entityManager.getTransaction().commit();
        } catch (final Exception e) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            throw new RuntimeException("Failed to save audit log", e);
        }
    }

    /**
     * Finds a recent {@link AuditLog} entry based on user ID, operation type, request reference,
     * and a timestamp after which the log must have occurred.
     *
     * @param userId           The ID of the user.
     * @param operationType    The type of operation.
     * @param requestReference A reference to the related entity or request.
     * @param after            The timestamp after which to search for logs.
     * @return An {@link Optional} containing the most recent matching {@link AuditLog} if found,
     *         or {@link Optional#empty()} otherwise.
     */
    @Override
    public Optional<AuditLog> findRecent(final String userId, final String operationType,
                                         final String requestReference, final LocalDateTime after) {
        try {
            TypedQuery<AuditLog> query = entityManager.createQuery(
                    "SELECT a FROM AuditLog a "
                            + "WHERE a.userId = :userId "
                            + "AND a.operationType = :operationType "
                            + "AND a.requestReference = :requestReference "
                            + "AND a.operationDate > :after "
                            + "ORDER BY a.operationDate DESC",
                    AuditLog.class);

            query.setParameter("userId", userId);
            query.setParameter("operationType", operationType);
            query.setParameter("requestReference", requestReference);
            query.setParameter("after", after);
            query.setMaxResults(1);

            return Optional.of(query.getSingleResult());
        } catch (final NoResultException e) {
            return Optional.empty();
        }
    }
}
