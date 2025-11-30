package org.jala.university.config;

import jakarta.persistence.EntityManager;
import lombok.Getter;
import org.jala.university.application.mapper.AttachedDocumentMapper;
import org.jala.university.application.service.AuditService;
import org.jala.university.application.service.DocumentStorageService;
import org.jala.university.application.service.NotificationService;
import org.jala.university.domain.repository.AttachedDocumentRepository;
import org.jala.university.infrastructure.persistence.dao.CreditCardApplicationDAO;
import org.jala.university.infrastructure.persistence.dao.CreditCardDAO;
import org.jala.university.infrastructure.persistence.dao.TransactionDAO;
import org.jala.university.infrastructure.persistence.storage.LocalDocumentStorage;
import org.springframework.stereotype.Component;

@Getter
@Component
public class CreditCardServiceDependencies {

    private final EntityManager entityManager;
    private final AuditService auditService;
    private final DocumentStorageService documentStorageService;
    private final AttachedDocumentRepository attachedDocumentRepository;
    private final AttachedDocumentMapper attachedDocumentMapper;
    private final LocalDocumentStorage localDocumentStorage;
    private final NotificationService notificationService;
    private final CreditCardApplicationDAO creditCardApplicationDAO;
    private final CreditCardDAO creditCardDAO;
    private final TransactionDAO transactionDAO;

    @SuppressWarnings("checkstyle:parameterNumber")
    public CreditCardServiceDependencies(
            EntityManager entityManager,
            AuditService auditService,
            DocumentStorageService documentStorageService,
            AttachedDocumentRepository attachedDocumentRepository,
            AttachedDocumentMapper attachedDocumentMapper,
            LocalDocumentStorage localDocumentStorage,
            NotificationService notificationService,
            CreditCardApplicationDAO creditCardApplicationDAO,
            CreditCardDAO creditCardDAO,
            TransactionDAO transactionDAO) {

        this.entityManager = entityManager;
        this.auditService = auditService;
        this.documentStorageService = documentStorageService;
        this.attachedDocumentRepository = attachedDocumentRepository;
        this.attachedDocumentMapper = attachedDocumentMapper;
        this.localDocumentStorage = localDocumentStorage;
        this.notificationService = notificationService;
        this.creditCardApplicationDAO = creditCardApplicationDAO;
        this.creditCardDAO = creditCardDAO;
        this.transactionDAO = transactionDAO;
    }

    /**
     * Obtiene la instancia de {@link EntityManager}.
     *
     * @return La instancia de EntityManager.
     */
    public EntityManager getEntityManager() {
        return entityManager;
    }

    /**
     * Obtiene la instancia de {@link AuditService}.
     *
     * @return La instancia de AuditService.
     */
    public AuditService getAuditService() {
        return auditService;
    }

    /**
     * Obtiene la instancia de {@link DocumentStorageService}.
     *
     * @return La instancia de DocumentStorageService.
     */
    public DocumentStorageService getDocumentStorageService() {
        return documentStorageService;
    }

    /**
     * Obtiene la instancia de {@link AttachedDocumentRepository}.
     *
     * @return La instancia de AttachedDocumentRepository.
     */
    public AttachedDocumentRepository getAttachedDocumentRepository() {
        return attachedDocumentRepository;
    }

    /**
     * Obtiene la instancia de {@link AttachedDocumentMapper}.
     *
     * @return La instancia de AttachedDocumentMapper.
     */
    public AttachedDocumentMapper getAttachedDocumentMapper() {
        return attachedDocumentMapper;
    }
}
