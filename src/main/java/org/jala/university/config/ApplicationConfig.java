package org.jala.university.config;

import jakarta.persistence.EntityManager;
import org.jala.university.application.mapper.AccountMapper;
import org.jala.university.application.mapper.AttachedDocumentMapper;
import org.jala.university.application.mapper.UserMapper;
import org.jala.university.application.service.*;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.repository.*;
import org.jala.university.infrastructure.persistence.dao.CreditCardApplicationDAO;
import org.jala.university.infrastructure.persistence.dao.CreditCardApplicationDAOImpl;
import org.jala.university.infrastructure.persistence.storage.FileSystemDocumentStorageService;
import org.jala.university.infrastructure.persistence.storage.LocalDocumentStorage;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Spring application configuration.
 * This class and its methods are not final to allow Spring's CGLIB proxying.
 */
@Configuration
@EnableJpaRepositories(basePackages = "org.jala.university.domain.repository")
public class ApplicationConfig {

    /**
     * Provides a CreditCardApplication bean. Not intended for overriding.
     * @return a new CreditCardApplication instance.
     */
    @Bean
    public CreditCardApplication creditCardApplication() {
        return new CreditCardApplication();
    }

    /**
     * Provides the UserMapper bean. Not intended for overriding.
     * @return a new UserMapper instance.
     */
    @Bean
    public UserMapper userMapper() {
        return new UserMapper();
    }

    /**
     * Provides the AccountMapper bean. Not intended for overriding.
     * @return a new AccountMapper instance.
     */
    @Bean
    public AccountMapper accountMapper() {
        return new AccountMapper();
    }

    /**
     * Provides the AttachedDocumentMapper bean. Not intended for overriding.
     * @return a new AttachedDocumentMapper instance.
     */
    @Bean
    public AttachedDocumentMapper attachedDocumentMapper() {
        return new AttachedDocumentMapper();
    }

    /**
     * Provides the AccountService bean. Not intended for overriding.
     * @param accountRepository the account repository.
     * @param accountMapper the account mapper.
     * @return an AccountService implementation.
     */
    @Bean
    public AccountService accountService(
            final AccountRepository accountRepository,
            final AccountMapper accountMapper) {
        return new AccountServiceImpl(accountRepository, accountMapper);
    }

    /**
     * Provides the UserService bean. Not intended for overriding.
     * @param userRepository the user repository.
     * @param userMapper the user mapper.
     * @param accountService the account service.
     * @param accountMapper the account mapper.
     * @return a UserService implementation.
     */
    @Bean
    public UserService userService(
            final UserRepository userRepository,
            final UserMapper userMapper,
            final AccountService accountService,
            final AccountMapper accountMapper) {
        return new UserServiceImpl(userRepository, userMapper, accountService, accountMapper);
    }

    /**
     * Provides the SessionService bean. Not intended for overriding.
     * @param userService the user service.
     * @return a SessionService implementation.
     */
    @Bean
    public SessionService sessionService(final UserService userService) {
        return new SessionServiceMock(userService);
    }

    /**
     * Provides the LocalDocumentStorage bean. Not intended for overriding.
     * This bean is used by AttachedDocumentService.
     * @return a LocalDocumentStorage instance.
     */
    @Bean
    public LocalDocumentStorage localDocumentStorage() {
        return new LocalDocumentStorage();
    }

    /**
     * Provides the AttachedDocumentService bean. Not intended for overriding.
     * @param repo the repository.
     * @param mapper the mapper.
     * @param storage the storage service.
     * @return an AttachedDocumentService implementation.
     */
    @Bean
    public AttachedDocumentService attachedDocumentService(
            final AttachedDocumentRepository repo,
            final AttachedDocumentMapper mapper,
            final LocalDocumentStorage storage) {
        return new AttachedDocumentServiceImpl(repo, mapper, storage);
    }

    /**
     * Provides the AuditService bean. Not intended for overriding.
     * @param auditRepository the audit repository.
     * @return an AuditService implementation.
     */
    @Bean
    public AuditService auditService(final AuditRepository auditRepository) {
        return new AuditServiceImpl(auditRepository);
    }

    /**
     * Provides the DocumentStorageService bean for CreditCardService.
     * This bean specifically uses FileSystemDocumentStorageService.
     * The bean name is "documentStorageService".
     * @return a DocumentStorageService implementation.
     */
    @Bean
    public CreditCardService.DocumentStorageService documentStorageService() {
        return new FileSystemDocumentStorageService("./documents");
    }

    /**
     * Provides the NotificationService bean. Not intended for overriding.
     * @return a NotificationService implementation.
     */
    @Bean
    public NotificationService notificationService() {
        return new EmailNotificationService();
    }

    /**
     * Provides the CreditCardApplicationDAO bean. Not intended for overriding.
     * @param entityManager the entity manager.
     * @return a CreditCardApplicationDAO implementation.
     */
    @Bean
    public CreditCardApplicationDAO creditCardApplicationDAO(final EntityManager entityManager) {
        return new CreditCardApplicationDAOImpl(entityManager);
    }

    /**
     * Provides the CreditCardServiceDependencies bean. Not intended for overriding.
     * Uses @Qualifier to specify which DocumentStorageService to inject.
     * @param em entity manager.
     * @param audit audit service.
     * @param docStorage document storage service.
     * @param attachedDocRepo attached document repository.
     * @param attachedDocMapper attached document mapper.
     * @param localDocStorage local document storage.
     * @param notification notification service.
     * @param dao credit card application DAO.
     * @return a CreditCardServiceDependencies instance.
     */
    @Bean
    public CreditCardServiceDependencies creditCardServiceDependencies(
            final EntityManager em,
            final AuditService audit,
            @Qualifier("documentStorageService")
            final CreditCardService.DocumentStorageService docStorage, // Use @Qualifier
            final AttachedDocumentRepository attachedDocRepo,
            final AttachedDocumentMapper attachedDocMapper,
            final LocalDocumentStorage localDocStorage,
            final NotificationService notification,
            final CreditCardApplicationDAO dao) {
        return new CreditCardServiceDependencies(
                em, audit, docStorage, attachedDocRepo,
                attachedDocMapper, localDocStorage, notification, dao);
    }

    /**
     * Provides the CreditCardService bean. Not intended for overriding.
     * @param dependencies the service dependencies.
     * @return a CreditCardService implementation.
     */
    @Bean
    public CreditCardService creditCardService(final CreditCardServiceDependencies dependencies) {
        return new CreditCardServiceImpl(dependencies);
    }
}
