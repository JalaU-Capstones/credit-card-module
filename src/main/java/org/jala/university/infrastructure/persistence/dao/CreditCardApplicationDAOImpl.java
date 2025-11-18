package org.jala.university.infrastructure.persistence.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.jala.university.domain.entity.CreditCardApplication;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
@Transactional
public class CreditCardApplicationDAOImpl implements CreditCardApplicationDAO {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Finds all credit card applications with "SENT" status.
     *
     * <p>This method is designed for extension. Subclasses may override this method
     * to customize the query or add additional filtering logic. When overriding:
     * <ul>
     *   <li>Ensure the EntityManager is properly initialized.</li>
     *   <li>Maintain the return type as {@code List<CreditCardApplication>}.</li>
     *   <li>Handle potential {@code jakarta.persistence.PersistenceException} or other
     *       {@code RuntimeException}s that may arise from database interactions.</li>
     *   <li>Consider the transactional context provided by {@code @Transactional}.</li>
     * </ul>
     *
     * @return A list of {@link CreditCardApplication} entities that have been sent.
     *         Returns an empty list if no sent applications are found.
     */
    @Override
    public List<CreditCardApplication> findAllSentApplications() {
        return entityManager.createQuery(
                "SELECT c FROM CreditCardApplication c WHERE c.enviada = true",
                CreditCardApplication.class
        ).getResultList();
    }

    /**
     * Updates the status of a specific credit card application.
     *
     * <p>This method is designed for extension. Subclasses may override this method
     * to customize the update logic, add additional validations, or integrate with
     * other systems. When overriding:
     * <ul>
     *   <li>Ensure the EntityManager is properly initialized.</li>
     *   <li>The method should be executed within a transactional context.</li>
     *   <li>Handle cases where the application with the given {@code requestId} is not found.</li>
     *   <li>Maintain the void return type.</li>
     *   <li>Handle potential {@code jakarta.persistence.PersistenceException} or other
     *       {@code RuntimeException}s that may arise from database interactions.</li>
     * </ul>
     *
     * @param requestId The unique identifier (UUID) of the credit card application to update.
     * @param newStatus The new status to set for the application (e.g., "APPROVED", "REJECTED").
     */
    @Override
    public void updateApplicationStatus(UUID requestId, String newStatus) {
        CreditCardApplication app = entityManager.find(CreditCardApplication.class, requestId);
        if (app != null) {
            app.setStatus(newStatus);
            entityManager.merge(app);
        }
    }
}
