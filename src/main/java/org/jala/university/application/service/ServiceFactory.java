package org.jala.university.application.service;

import jakarta.persistence.EntityManager;
import org.jala.university.application.mapper.AttachedDocumentMapper;
import org.jala.university.config.CreditCardServiceDependencies;
import org.jala.university.domain.repository.AttachedDocumentRepository;
import org.jala.university.infrastructure.persistence.dao.CreditCardApplicationDAO;
import org.jala.university.infrastructure.persistence.dao.CreditCardDAO;
import org.jala.university.infrastructure.persistence.dao.TransactionDAO;
import org.jala.university.infrastructure.persistence.storage.LocalDocumentStorage;

/**
 * Factory class for creating services for the credit card module.
 * <p>
 * This class provides static methods to obtain service instances.
 * It is not designed to be instantiated or extended.
 * </p>
 */
public final class ServiceFactory {

    /**
     * Private constructor to prevent instantiation.
     * <p>
     * This is a utility class and should only be used through its static methods.
     * </p>
     */
    private ServiceFactory() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    /**
     * Configuration class for creating the CreditCardService.
     * This class encapsulates all the dependencies required to build a CreditCardService
     * instance, helping to manage a large number of parameters.
     */
    public static class CreditCardConfig {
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

        /**
         * Constructs a new CreditCardConfig with all required parameters.
         *
         * @param entityManager              The JPA EntityManager.
         * @param auditService               The audit service.
         * @param documentStorageService     The document storage service.
         * @param attachedDocumentRepository The attached document repository.
         * @param attachedDocumentMapper     The attached document mapper.
         * @param localDocumentStorage       The local document storage.
         * @param notificationService        The notification service.
         * @param creditCardApplicationDAO   The credit card application DAO.
         * @param creditCardDAO              The credit card DAO.
         * @param transactionDAO             The transaction DAO.
         */
        @SuppressWarnings("checkstyle:parameterNumber")
        public CreditCardConfig(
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
         * Obtiene el EntityManager configurado para el servicio.
         * <p>
         * Este getter proporciona acceso al EntityManager utilizado para operaciones
         * de persistencia. Las subclases que sobrescriban este método deben garantizar
         * que el EntityManager retornado maneje correctamente las transacciones y
         * sea compatible con las entidades del módulo de tarjetas.
         * </p>
         *
         * @return instancia configurada de EntityManager, nunca {@code null}
         */
        public EntityManager getEntityManager() {
            return entityManager;
        }

        /**
         * Obtiene el servicio de auditoría configurado.
         * <p>
         * Este getter proporciona acceso al servicio responsable del registro de
         * actividades de auditoría. Las subclases que extiendan este comportamiento
         * deben mantener las garantías de registro y documentar cualquier formato
         * adicional o destino de auditoría implementado.
         * </p>
         *
         * @return instancia configurada del servicio de auditoría, nunca {@code null}
         */
        public AuditService getAuditService() {
            return auditService;
        }

        /**
         * Obtiene el servicio de almacenamiento de documentos configurado.
         * <p>
         * Este getter proporciona acceso al servicio encargado del almacenamiento
         * y recuperación de documentos. Las subclases que sobrescriban este método
         * deben garantizar la compatibilidad con los formatos de documento existentes
         * y mantener las garantías de integridad de datos.
         * </p>
         *
         * @return instancia configurada del servicio de almacenamiento, nunca {@code null}
         */
        public DocumentStorageService getDocumentStorageService() {
            return documentStorageService;
        }

        /**
         * Obtiene el repositorio de documentos adjuntos configurado.
         * <p>
         * Este getter proporciona acceso al repositorio para operaciones CRUD de
         * documentos adjuntos. Las subclases que extiendan este comportamiento
         * deben mantener la consistencia transaccional y documentar cualquier
         * consulta personalizada adicional implementada.
         * </p>
         *
         * @return instancia configurada del repositorio de documentos, nunca {@code null}
         */
        public AttachedDocumentRepository getAttachedDocumentRepository() {
            return attachedDocumentRepository;
        }

        /**
         * Obtiene el mapper de documentos adjuntos configurado.
         * <p>
         * Este getter proporciona acceso al mapper responsable de la transformación
         * entre entidades y DTOs de documentos. Las subclases que sobrescriban este
         * método deben garantizar la compatibilidad bidireccional con los formatos
         * existentes y documentar cualquier mapeo adicional implementado.
         * </p>
         *
         * @return instancia configurada del mapper de documentos, nunca {@code null}
         */
        public AttachedDocumentMapper getAttachedDocumentMapper() {
            return attachedDocumentMapper;
        }

        /**
         * Obtiene el almacenamiento local de documentos configurado.
         * <p>
         * Este getter proporciona acceso al componente de almacenamiento local
         * de archivos. Las subclases que extiendan este comportamiento deben
         * mantener la estructura de directorios esperada y documentar cualquier
         * política de almacenamiento adicional implementada.
         * </p>
         *
         * @return instancia configurada del almacenamiento local, nunca {@code null}
         */
        public LocalDocumentStorage getLocalDocumentStorage() {
            return localDocumentStorage;
        }

        /**
         * Obtiene el servicio de notificaciones configurado.
         * <p>
         * Este getter proporciona acceso al servicio encargado del envío de
         * notificaciones. Las subclases que sobrescriban este método deben
         * garantizar la entrega confiable de notificaciones y documentar
         * cualquier canal adicional o formato de notificación implementado.
         * </p>
         *
         * @return instancia configurada del servicio de notificaciones, nunca {@code null}
         */
        public NotificationService getNotificationService() {
            return notificationService;
        }

        /**
         * Obtiene el DAO de aplicaciones de tarjeta configurado.
         * <p>
         * Este getter proporciona acceso al Data Access Object para operaciones
         * de persistencia de aplicaciones de tarjeta. Las subclases que extiendan
         * este comportamiento deben mantener la integridad referencial y documentar
         * cualquier consulta optimizada adicional implementada.
         * </p>
         *
         * @return instancia configurada del DAO de aplicaciones, nunca {@code null}
         */
        public CreditCardApplicationDAO getCreditCardApplicationDAO() {
            return creditCardApplicationDAO;
        }

        /**
         * Obtiene el DAO de tarjetas de crédito configurado.
         * <p>
         * Este getter proporciona acceso al Data Access Object para operaciones
         * de persistencia de tarjetas de crédito. Las subclases que sobrescriban
         * este método deben garantizar la consistencia de los datos de tarjetas
         * y documentar cualquier índice o consulta personalizada adicional.
         * </p>
         *
         * @return instancia configurada del DAO de tarjetas, nunca {@code null}
         */
        public CreditCardDAO getCreditCardDAO() {
            return creditCardDAO;
        }

        /**
         * Obtiene el DAO de transacciones configurado.
         * <p>
         * Este getter proporciona acceso al Data Access Object para operaciones
         * de persistencia de transacciones. Las subclases que extiendan este
         * comportamiento deben mantener el registro auditado de transacciones
         * y documentar cualquier cálculo agregado adicional implementado.
         * </p>
         *
         * @return instancia configurada del DAO de transacciones, nunca {@code null}
         */
        public TransactionDAO getTransactionDAO() {
            return transactionDAO;
        }
    }

    /**
     * Creates and configures a {@link CreditCardService} with all its required dependencies.
     * <p>
     * Internally uses a configuration pattern to handle the multiple
     * parameters required while maintaining compatibility with existing code.
     * </p>
     *
     * @param entityManager              The JPA EntityManager.
     * @param auditService               The audit service.
     * @param documentStorageService     The document storage service.
     * @param attachedDocumentRepository The attached document repository.
     * @param attachedDocumentMapper     The attached document mapper.
     * @param localDocumentStorage       The local document storage.
     * @param notificationService        The notification service.
     * @param creditCardApplicationDAO   The credit card application DAO.
     * @param creditCardDAO              The credit card DAO.
     * @param transactionDAO             The transaction DAO.
     * @return A fully configured instance of {@link CreditCardServiceImpl}.
     */
    public static CreditCardService createCreditCardService(
            EntityManager entityManager,
            AuditService auditService,
            DocumentStorageService documentStorageService,
            AttachedDocumentRepository attachedDocumentRepository,
            AttachedDocumentMapper attachedDocumentMapper,
            LocalDocumentStorage localDocumentStorage,
            NotificationService notificationService,
            CreditCardApplicationDAO creditCardApplicationDAO,
            CreditCardDAO creditCardDAO,
            TransactionDAO transactionDAO
    ) {
        CreditCardConfig config = new CreditCardConfig(
                entityManager,
                auditService,
                documentStorageService,
                attachedDocumentRepository,
                attachedDocumentMapper,
                localDocumentStorage,
                notificationService,
                creditCardApplicationDAO,
                creditCardDAO,
                transactionDAO
        );
        return createCreditCardServiceInternal(config);
    }

    /**
     * Internal implementation for creating a {@link CreditCardService} that complies with Checkstyle.
     *
     * @param config The {@link CreditCardConfig} containing all necessary dependencies.
     * @return A fully configured instance of {@link CreditCardServiceImpl}.
     */
    private static CreditCardService createCreditCardServiceInternal(CreditCardConfig config) {
        CreditCardServiceDependencies dependencies = new CreditCardServiceDependencies(
                config.getEntityManager(),
                config.getAuditService(),
                config.getDocumentStorageService(),
                config.getAttachedDocumentRepository(),
                config.getAttachedDocumentMapper(),
                config.getLocalDocumentStorage(),
                config.getNotificationService(),
                config.getCreditCardApplicationDAO(),
                config.getCreditCardDAO(),
                config.getTransactionDAO()
        );

        return new CreditCardServiceImpl(dependencies);
    }
}
