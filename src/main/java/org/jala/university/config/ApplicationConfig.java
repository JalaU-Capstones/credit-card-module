package org.jala.university.config;

import jakarta.persistence.EntityManager;
import org.jala.university.application.mapper.AccountMapper;
import org.jala.university.application.mapper.UserMapper;
import org.jala.university.application.service.AccountService;
import org.jala.university.application.service.AccountServiceImpl;
import org.jala.university.application.service.AuditService;
import org.jala.university.application.service.CreditCardService;
import org.jala.university.application.service.NotificationService;
import org.jala.university.application.service.SessionService;
import org.jala.university.application.service.SessionServiceMock;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.repository.AccountRepository;
import org.jala.university.domain.repository.AttachedDocumentRepository;
import org.jala.university.domain.repository.UserRepository;
import org.jala.university.infrastructure.persistence.dao.CreditCardApplicationDAO;
import org.jala.university.infrastructure.persistance.AccountRepositoryImpl;
import org.jala.university.infrastructure.persistance.UserRepositoryImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackages = {
    "org.jala.university.application",
    "org.jala.university.infrastructure"
})
public class ApplicationConfig {

    /**
     * Provides a UserRepository bean.
     * @param entityManager the entity manager
     * @return a UserRepository instance
     */
    @Bean
    public UserRepository userRepository(final EntityManager entityManager) {
        return new UserRepositoryImpl(entityManager);
    }

    /**
     * Provides an AccountRepository bean.
     * @param entityManager the entity manager
     * @return an AccountRepository instance
     */
    @Bean
    public AccountRepository accountRepository(final EntityManager entityManager) {
        return new AccountRepositoryImpl(entityManager);
    }

    /**
     * Provides a CreditCardApplication bean.
     * This method is a Spring configuration method and should not be overridden.
     * If extension is required, consider using composition or a separate configuration class.
     * @return a new CreditCardApplication instance
     */
    @Bean
    public CreditCardApplication creditCardApplication() {
        return new CreditCardApplication();
    }

    /**
     * Provides a UserMapper bean.
     * This method is a Spring configuration method and should not be overridden.
     * If extension is required, consider using composition or a separate configuration class.
     * @return a new UserMapper instance
     */
    @Bean
    public UserMapper userMapper() {
        return new UserMapper();
    }

    /**
     * Provides an AccountMapper bean.
     * This method is a Spring configuration method and should not be overridden.
     * If extension is required, consider using composition or a separate configuration class.
     * @return a new AccountMapper instance
     */
    @Bean
    public AccountMapper accountMapper() {
        return new AccountMapper();
    }

    /**
     * Provides an AccountService bean.
     * This method is a Spring configuration method and should not be overridden.
     * If extension is required, consider using composition or a separate configuration class.
     * @param accountRepository the account repository
     * @param accountMapper the account mapper
     * @return a new AccountServiceImpl instance
     */
    @Bean
    public AccountService accountService(
            final AccountRepository accountRepository,
            final AccountMapper accountMapper) {
        return new AccountServiceImpl(accountRepository, accountMapper);
    }

    /**
     * Provides a SessionService bean.
     * This method is a Spring configuration method and should not be overridden.
     * If extension is required, consider using composition or a separate configuration class.
     * @param userService the user service
     * @return a new SessionServiceMock instance
     */
    @Bean
    public SessionService sessionService(final org.jala.university.application.service.UserService userService) {
        return new SessionServiceMock(userService);
    }

    /**
     * Provides a CreditCardServiceDependencies bean.
     * This method is a Spring configuration method and should not be overridden.
     * If extension is required, consider using composition or a separate configuration class.
     * @param em the entity manager
     * @param audit the audit service
     * @param docStorage the document storage service
     * @param attachedDocRepo the attached document repository
     * @param attachedDocMapper the attached document mapper
     * @param localDocStorage the local document storage
     * @param notification the notification service
     * @param dao the credit card application DAO
     * @return a new CreditCardServiceDependencies instance
     */
    @Bean
    public CreditCardServiceDependencies creditCardServiceDependencies(
            final EntityManager em,
            final AuditService audit,
            final CreditCardService.DocumentStorageService docStorage,
            final AttachedDocumentRepository attachedDocRepo,
            final org.jala.university.application.mapper.AttachedDocumentMapper attachedDocMapper,
            final org.jala.university.infrastructure.persistence.storage.LocalDocumentStorage localDocStorage,
            final NotificationService notification,
            final CreditCardApplicationDAO dao) {
        return new CreditCardServiceDependencies(
                em, audit, docStorage, attachedDocRepo,
                attachedDocMapper, localDocStorage, notification, dao);
    }
}
