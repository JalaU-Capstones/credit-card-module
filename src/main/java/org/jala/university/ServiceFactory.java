package org.jala.university;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.jala.university.application.mapper.AttachedDocumentMapper;
import org.jala.university.application.service.AttachedDocumentService;
import org.jala.university.application.service.AttachedDocumentServiceImpl;
import org.jala.university.application.service.AuditService;
import org.jala.university.application.service.AuditServiceImpl;
import org.jala.university.application.service.CreditCardService;
import org.jala.university.application.service.CreditCardServiceImpl;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.infrastructure.persistance.AttachedDocumentRepositoryImpl;
import org.jala.university.infrastructure.persistance.storage.LocalDocumentStorage;

public final class ServiceFactory {
    private static final String PERSISTENCE_UNIT_NAME = "default";

    private static EntityManagerFactory emf;
    private static EntityManager entityManager;
    private static AttachedDocumentService attachedDocumentService;
    private static CreditCardApplication creditCardApplication;
    private static AuditService auditService;
    private static CreditCardService creditCardService;

    private ServiceFactory() {

    }

    private static EntityManager getEntityManager() {
        if (emf == null) {
            emf = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT_NAME);
        }
        if (entityManager == null || !entityManager.isOpen()) {
            entityManager = emf.createEntityManager();
        }
        return entityManager;
    }

    public static AttachedDocumentService getAttachedDocumentService() {
        if (attachedDocumentService == null) {
            EntityManager em = getEntityManager();
            AttachedDocumentRepositoryImpl repository = new AttachedDocumentRepositoryImpl(em);
            AttachedDocumentMapper mapper = new AttachedDocumentMapper();
            LocalDocumentStorage storage = new LocalDocumentStorage();

            attachedDocumentService = new AttachedDocumentServiceImpl(repository, mapper, storage);
        }
        return attachedDocumentService;
    }

    public static CreditCardApplication getCreditCardApplication() {
        if (creditCardApplication == null) {
            creditCardApplication = new CreditCardApplication();
        }
        return creditCardApplication;
    }

    public static AuditService getAuditService() {
        if (auditService == null) {
            auditService = new AuditServiceImpl();
        }
        return auditService;
    }

    public static CreditCardService getCreditCardService() {
        if (creditCardService == null) {
            EntityManager em = getEntityManager();
            // For SampleEntityRepository and SampleEntityMapper, we pass null as they are not used for CreditCardApplication persistence
            creditCardService = new CreditCardServiceImpl(em, null, null, getAuditService());
        }
        return creditCardService;
    }
}
