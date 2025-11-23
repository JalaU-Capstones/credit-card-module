package org.jala.university.infrastructure.persistence.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.jala.university.domain.entity.CreditCardApplication;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Implementation of the CreditCardApplicationDAO interface.
 * This class is not intended for extension and is only non-final to allow
 * for Spring AOP proxying (e.g., for @Transactional behavior).
 */
@Repository
@Transactional
public class CreditCardApplicationDAOImpl implements CreditCardApplicationDAO {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Constructor for manual injection, used by ServiceFactory.
     * @param entityManager The entity manager to be used by this DAO.
     */
    public CreditCardApplicationDAOImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    /**
     * Default constructor for Spring's dependency injection.
     */
    public CreditCardApplicationDAOImpl() {
        // Spring will use this constructor and inject the EntityManager via @PersistenceContext
    }

    /**
     * {@inheritDoc}
     *
     * <p>This implementation is not designed for extension.
     */
    @Override
    public List<CreditCardApplication> findAllSentApplications() {
        return entityManager.createQuery(
                "SELECT c FROM CreditCardApplication c WHERE c.enviada = true",
                CreditCardApplication.class
        ).getResultList();
    }

    /**
     * {@inheritDoc}
     *
     * <p>This implementation is not designed for extension.
     */
    @Override
    public void updateApplicationStatus(UUID requestId, String newStatus) {
        CreditCardApplication app = entityManager.find(CreditCardApplication.class, requestId);
        if (app != null) {
            app.setStatus(newStatus);
            entityManager.merge(app);
        }
    }

    /**
     * {@inheritDoc}
     *
     * <p>This implementation is not designed for extension.
     */
    @Override
    public List<CreditCardApplication> findByUserId(UUID userId) {
        return entityManager.createQuery(
                        "SELECT c FROM CreditCardApplication c WHERE c.userId = :userId",
                        CreditCardApplication.class)
                .setParameter("userId", userId)
                .getResultList();
    }
}
