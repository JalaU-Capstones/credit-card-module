package org.jala.university.config;

import jakarta.persistence.EntityManager;
import lombok.Getter;
import org.jala.university.application.mapper.AttachedDocumentMapper;
import org.jala.university.application.service.AuditService;
import org.jala.university.application.service.CreditCardService;
import org.jala.university.application.service.NotificationService;
import org.jala.university.domain.repository.AttachedDocumentRepository;
import org.jala.university.infrastructure.persistence.dao.CreditCardApplicationDAO;
import org.jala.university.infrastructure.persistence.storage.LocalDocumentStorage;
import org.springframework.stereotype.Component;

/**
 * A container class (Dependency DTO) for holding all dependencies required by CreditCardServiceImpl.
 * This pattern is used to simplify the constructor of CreditCardServiceImpl and avoid having
 * an excessive number of parameters, which would violate Checkstyle rules in the service itself.
 *
 * The constructor of this class intentionally has many parameters, and the ParameterNumber
 * Checkstyle rule is suppressed for it, as this is a legitimate and documented exception.
 */
@Getter
@Component
public class CreditCardServiceDependencies {

    private final EntityManager entityManager;
    private final AuditService auditService;
    private final CreditCardService.DocumentStorageService documentStorageService;
    private final AttachedDocumentRepository attachedDocumentRepository;
    private final AttachedDocumentMapper attachedDocumentMapper;
    private final LocalDocumentStorage localDocumentStorage;
    private final NotificationService notificationService;
    private final CreditCardApplicationDAO creditCardApplicationDAO;

    /**
     * Constructs a new dependencies container.
     * The high number of parameters is by design, as this class acts as a
     * dependency group for CreditCardServiceImpl. The ParameterNumber Checkstyle
     * rule is suppressed for this specific constructor.
     *
     * @param entityManager the entity manager
     * @param auditService the audit service
     * @param documentStorageService the document storage service
     * @param attachedDocumentRepository the attached document repository
     * @param attachedDocumentMapper the attached document mapper
     * @param localDocumentStorage the local document storage
     * @param notificationService the notification service
     * @param creditCardApplicationDAO the credit card application DAO
     */
    @SuppressWarnings("checkstyle:parameterNumber")
    public CreditCardServiceDependencies(
            EntityManager entityManager,
            AuditService auditService,
            CreditCardService.DocumentStorageService documentStorageService,
            AttachedDocumentRepository attachedDocumentRepository,
            AttachedDocumentMapper attachedDocumentMapper,
            LocalDocumentStorage localDocumentStorage,
            NotificationService notificationService,
            CreditCardApplicationDAO creditCardApplicationDAO) {

        this.entityManager = entityManager;
        this.auditService = auditService;
        this.documentStorageService = documentStorageService;
        this.attachedDocumentRepository = attachedDocumentRepository;
        this.attachedDocumentMapper = attachedDocumentMapper;
        this.localDocumentStorage = localDocumentStorage;
        this.notificationService = notificationService;
        this.creditCardApplicationDAO = creditCardApplicationDAO;
    }
}
