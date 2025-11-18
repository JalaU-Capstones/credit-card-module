package org.jala.university;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.jala.university.application.mapper.AttachedDocumentMapper;
import org.jala.university.application.mapper.TransactionRecordMapper;
import org.jala.university.application.service.*;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.repository.*;
import org.jala.university.infrastructure.persistence.storage.LocalDocumentStorage;
import org.jala.university.infrastructure.persistence.storage.FileSystemDocumentStorageService;

/**
 * A factory class responsible for providing singleton instances of various service and utility classes.
 * This centralizes the creation and management of dependencies within the application.
 *
 * NOTE: This ServiceFactory is intended for non-Spring managed components or for bootstrapping
 * the application where Spring context is not fully initialized. Spring-managed components
 * like NotificationService and JpaRepositories should be injected directly by Spring.
 */
public final class ServiceFactory {
    private static final String PERSISTENCE_UNIT_NAME = "default";

    private static EntityManagerFactory emf;
    private static EntityManager entityManager;
    private static AttachedDocumentService attachedDocumentService;
    private static CreditCardApplication creditCardApplication;
    private static AuditService auditService;
    private static CreditCardService creditCardService;
    private static CreditCardService.DocumentStorageService documentStorageService;
    private static AttachedDocumentRepository attachedDocumentRepository;
    private static TransactionHistoryService transactionHistoryService;

    /**
     * Private constructor to prevent instantiation of this factory class.
     */
    private ServiceFactory() {
        // Private constructor for utility class
    }

    /**
     * Provides a singleton instance of {@link EntityManager}.
     * Initializes {@link EntityManagerFactory} and {@link EntityManager}
     * if they are not already set.
     *
     * @return A singleton instance of {@link EntityManager}.
     */
    public static EntityManager getEntityManager() {
        if (emf == null) {
            emf = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT_NAME);
        }
        if (entityManager == null || !entityManager.isOpen()) {
            entityManager = emf.createEntityManager();
        }
        return entityManager;
    }

    /**
     * Provides a singleton instance of {@link AttachedDocumentRepository}.
     * @return A singleton instance of {@link AttachedDocumentRepository}.
     */
    public static AttachedDocumentRepository getAttachedDocumentRepository() {
        if (attachedDocumentRepository == null) {
            attachedDocumentRepository = new AttachedDocumentRepositoryImpl(getEntityManager());
        }
        return attachedDocumentRepository;
    }

    /**
     * Provides a singleton instance of {@link AttachedDocumentService}.
     *
     * @return A singleton instance of {@link AttachedDocumentService}.
     */
    public static AttachedDocumentService getAttachedDocumentService() {
        if (attachedDocumentService == null) {
            AttachedDocumentRepository repository = getAttachedDocumentRepository();
            AttachedDocumentMapper mapper = new AttachedDocumentMapper();
            LocalDocumentStorage storage = new LocalDocumentStorage();

            attachedDocumentService = new AttachedDocumentServiceImpl(repository, mapper, storage);
        }
        return attachedDocumentService;
    }

    /**
     * Provides a singleton instance of {@link CreditCardApplication}.
     * If an instance does not exist, a new one is created.
     *
     * @return A singleton instance of {@link CreditCardApplication}.
     */
    public static CreditCardApplication getCreditCardApplication() {
        if (creditCardApplication == null) {
            creditCardApplication = new CreditCardApplication();
        }
        return creditCardApplication;
    }

    /**
     * Resets the current {@link CreditCardApplication} instance.
     */
    public static void resetCreditCardApplication() {
        creditCardApplication = new CreditCardApplication();
    }

    /**
     * Provides a singleton instance of {@link AuditService}.
     *
     * @return A singleton instance of {@link AuditService}.
     */
    public static AuditService getAuditService() {
        if (auditService == null) {
            auditService = new AuditServiceImpl(new AuditRepositoryImpl());
        }
        return auditService;
    }

    /**
     * Provides a singleton instance of {@link CreditCardService.DocumentStorageService}.
     *
     * @return A singleton instance of {@link CreditCardService.DocumentStorageService}.
     */
    public static CreditCardService.DocumentStorageService getDocumentStorageService() {
        if (documentStorageService == null) {
            // Provide a default path for document storage, or load from configuration
            documentStorageService = new FileSystemDocumentStorageService("./documents");
        }
        return documentStorageService;
    }

    /**
     * Provides a singleton instance of {@link CreditCardService}.
     * @return A singleton instance of {@link CreditCardService}.
     */
    public static CreditCardService getCreditCardService() {
        if (creditCardService == null) {
            // NOTE: NotificationService is a Spring-managed component.
            // It should be injected by Spring, not manually instantiated here.
            // For the purpose of this factory, we are removing its direct dependency.
            creditCardService = new CreditCardServiceImpl(
                    getEntityManager(),
                    getAuditService(),
                    getDocumentStorageService(),
                    getAttachedDocumentRepository(),
                    new AttachedDocumentMapper(),
                    new LocalDocumentStorage(),
                    null // NotificationService should be injected by Spring
            );
        }
        return creditCardService;
    }

    /**
     * Provides a singleton instance of {@link TransactionHistoryService}.
     * This method assembles the service and all its dependencies.
     * @return the singleton instance of TransactionHistoryService
     */
    public static TransactionHistoryService getTransactionHistoryService() {
        if (transactionHistoryService == null) {
            // Dependencies
            TransactionRecordRepository repository = new TransactionRecordRepositoryImpl(getEntityManager());
            TransactionRecordMapper mapper = new TransactionRecordMapper();

            // Service with its dependencies
            transactionHistoryService = new TransactionHistoryServiceImpl(repository, mapper);
        }
        return transactionHistoryService;
    }
}
