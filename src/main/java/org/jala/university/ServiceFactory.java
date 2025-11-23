package org.jala.university;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.jala.university.application.mapper.AccountMapper;
import org.jala.university.application.mapper.AttachedDocumentMapper;
import org.jala.university.application.mapper.UserMapper;
import org.jala.university.application.service.*;
import org.jala.university.domain.repository.*;
import org.jala.university.infrastructure.persistance.AccountRepositoryImpl;
import org.jala.university.infrastructure.persistance.UserRepositoryImpl;
import org.jala.university.infrastructure.persistence.storage.FileSystemDocumentStorageService;
import org.jala.university.infrastructure.persistence.storage.LocalDocumentStorage;

public final class ServiceFactory {
    private static final String PERSISTENCE_UNIT_NAME = "default";

    private static ServiceFactory instance;

    private final EntityManagerFactory emf;
    private final EntityManager entityManager;

    private final UserService userService;
    private final SessionService sessionService;
    private final AccountService accountService;
    private final AttachedDocumentService attachedDocumentService;
    private final AuditService auditService;
    private final CreditCardService creditCardService;

    private ServiceFactory() {
        this.emf = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT_NAME);
        this.entityManager = emf.createEntityManager();

        // Mappers
        UserMapper userMapper = new UserMapper();
        AccountMapper accountMapper = new AccountMapper();

        // Repositories
        UserRepository userRepository = new UserRepositoryImpl(entityManager);
        AccountRepository accountRepository = new AccountRepositoryImpl(entityManager);

        // Account Module Services (con el orden de dependencias correcto)
        this.accountService = new AccountServiceImpl(accountRepository, accountMapper);
        this.userService = new UserServiceImpl(userRepository, userMapper, this.accountService, accountMapper);

        // SessionService ahora usa la implementación Mock
        this.sessionService = new SessionServiceMock(this.userService);

        // Credit Card Module Services
        AttachedDocumentRepository attachedDocumentRepository = new AttachedDocumentRepositoryImpl(entityManager);
        AttachedDocumentMapper attachedDocumentMapper = new AttachedDocumentMapper();
        LocalDocumentStorage localDocumentStorage = new LocalDocumentStorage();
        this.attachedDocumentService = new AttachedDocumentServiceImpl(attachedDocumentRepository,
                attachedDocumentMapper, localDocumentStorage);
        this.auditService = new AuditServiceImpl(new AuditRepositoryImpl());
        CreditCardService.DocumentStorageService documentStorageService =
                new FileSystemDocumentStorageService("./documents");
        this.creditCardService = new CreditCardServiceImpl(
                entityManager,
                this.auditService,
                documentStorageService,
                attachedDocumentRepository,
                attachedDocumentMapper,
                localDocumentStorage,
                null // NotificationService debe ser inyectado por Spring
        );
    }

    public static synchronized ServiceFactory getInstance() {
        if (instance == null) {
            instance = new ServiceFactory();
        }
        return instance;
    }

    public UserService createUserService() {
        return userService;
    }

    public SessionService createSessionService() {
        return sessionService;
    }

    public AccountService createAccountService() {
        return accountService;
    }

    public AttachedDocumentService createAttachedDocumentService() {
        return attachedDocumentService;
    }

    public AuditService createAuditService() {
        return auditService;
    }

    public CreditCardService createCreditCardService() {
        return creditCardService;
    }

    public EntityManager getEntityManager() {
        return entityManager;
    }

    public void close() {
        if (entityManager.isOpen()) {
            entityManager.close();
        }
        if (emf.isOpen()) {
            emf.close();
        }
    }
}
