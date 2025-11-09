package org.jala.university.infrastructure.persistence.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.jala.university.domain.entity.CreditCardApplication;

import java.util.List;
import java.util.UUID;

@Transactional
public class CreditCardApplicationDAOImpl implements CreditCardApplicationDAO {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public final List<CreditCardApplication> findAllSentApplications() {
        return entityManager.createQuery(
                "SELECT c FROM CreditCardApplication c WHERE c.enviada = true",
                CreditCardApplication.class
        ).getResultList();
    }

    @Override
    public final void updateApplicationStatus(UUID requestId, String newStatus) {
        CreditCardApplication app = entityManager.find(CreditCardApplication.class, requestId);
        if (app != null) {
            app.setStatus(newStatus);
            entityManager.merge(app);
        }
    }
}
