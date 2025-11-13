package org.jala.university;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.jala.university.application.mapper.AttachedDocumentMapper;
import org.jala.university.application.service.*;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.repository.NotificationGateway;
import org.jala.university.domain.repository.ResultCardApplicationRepository;
import org.jala.university.domain.repository.AttachedDocumentRepository; // Added import
import org.jala.university.domain.repository.AttachedDocumentRepositoryImpl;
import org.jala.university.domain.repository.AuditRepositoryImpl;
import org.jala.university.domain.repository.ResultCardApplicationRepositoryImpl;
import org.jala.university.infrastructure.persistence.storage.LocalDocumentStorage;
import org.jala.university.infrastructure.persistence.storage.FileSystemDocumentStorageService;

import java.util.Arrays;
import java.util.List;

/**
 * A factory class responsible for providing singleton instances of various service and utility classes.
 * This centralizes the creation and management of dependencies within the application.
 */
public final class ServiceFactory {
    private static final String PERSISTENCE_UNIT_NAME = "default";

    private static EntityManagerFactory emf;
    private static EntityManager entityManager;
    private static AttachedDocumentService attachedDocumentService;
    private static CreditCardApplication creditCardApplication;
    private static AuditService auditService;
    private static CreditCardService creditCardService;
    private static NotificationGateway notificationGateway;
    private static NotificationService notificationService;
    private static ResultCardApplicationRepository resultCardApplicationRepository;
    private static CreditCardService.DocumentStorageService documentStorageService;
    private static AttachedDocumentRepository attachedDocumentRepository; // Added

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
            EntityManager em = getEntityManager();
            AttachedDocumentRepository repository = getAttachedDocumentRepository(); // Use the new getter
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
            creditCardService = new CreditCardServiceImpl(
                    getEntityManager(),
                    getAuditService(),
                    getDocumentStorageService(),
                    getAttachedDocumentRepository(), // Added
                    new AttachedDocumentMapper(),    // Added
                    new LocalDocumentStorage()       // Added
            );
        }
        return creditCardService;
    }

    /**
     * Provides a singleton instance of the {@link ResultCardApplicationRepository}.
     * @return A singleton instance of the repository.
     */
    private static ResultCardApplicationRepository getResultCardApplicationRepository() {
        if (resultCardApplicationRepository == null) {
            resultCardApplicationRepository = new ResultCardApplicationRepositoryImpl(getEntityManager());
        }
        return resultCardApplicationRepository;
    }

    /**
     * Provides a singleton instance of the {@link NotificationGateway}.
     * @return A singleton instance of the gateway.
     */
    public static NotificationGateway getNotificationGateway() {
        if (notificationGateway == null) {
            NotificationSenderStrategy appSender = new AppNotificationSender();
            NotificationSenderStrategy emailSender = new EmailNotificationSender();
            NotificationSenderStrategy smsSender = new SmsNotificationSender();

            List<NotificationSenderStrategy> strategies = Arrays.asList(
                    appSender,
                    emailSender,
                    smsSender);
            notificationGateway = new NotificationGatewayImpl(strategies);
        }
        return notificationGateway;
    }

    /**
     * Provides a singleton instance of {@link NotificationService}.
     * This method assembles the service and all its dependencies.
     * @return the singleton instance of NotificationService
     */
    public static NotificationService getNotificationService() {
        if (notificationService == null) {
            NotificationGateway gateway = getNotificationGateway();
            ResultCardApplicationRepository repository = getResultCardApplicationRepository();
            notificationService = new NotificationServiceImpl(gateway, repository);
        }
        return notificationService;
    }
}
