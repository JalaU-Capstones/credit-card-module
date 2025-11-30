package org.jala.university.config;

import jakarta.persistence.EntityManager;
import org.jala.university.application.mapper.AccountMapper;
import org.jala.university.application.mapper.AttachedDocumentMapper;
import org.jala.university.application.mapper.UserMapper;
import org.jala.university.application.service.AuditService;
import org.jala.university.application.service.DocumentStorageService;
import org.jala.university.application.service.NotificationService;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.repository.AttachedDocumentRepository;
import org.jala.university.infrastructure.persistence.dao.CreditCardApplicationDAO;
import org.jala.university.infrastructure.persistence.dao.CreditCardDAO;
import org.jala.university.infrastructure.persistence.dao.TransactionDAO;
import org.jala.university.infrastructure.persistence.storage.LocalDocumentStorage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Central Spring configuration for the application.
 * <p>
 * This configuration is placed in the {@code credit-card-module}, which is the
 * entry point of the JavaFX and Spring Boot application. It is responsible for
 * enabling and configuring component scanning, JPA repositories, and entity
 * scanning across all modules of the project.
 * </p>
 * <p>
 * By targeting the root package {@code org.jala.university}, this configuration
 * ensures that all beans, services, repositories, and entities defined in other
 * modules (such as {@code account-module}, {@code user-module}, etc.) are
 * discovered and managed by the Spring container, thus preventing bean definition
 * conflicts and ensuring a clean and functional application startup.
 * </p>
 * <p>
 * This class also defines specific {@code @Bean} methods that were originally
 * present in the {@code credit-card-module}'s {@code ApplicationConfig} to ensure
 * their availability in the centralized context.
 * </p>
 */
@Configuration
@ComponentScan(basePackages = "org.jala.university")
@EnableJpaRepositories(basePackages = {
        "org.jala.university.domain.repository",
        "org.jala.university.account.domain.repository",
})
@EntityScan(basePackages = {
        "org.jala.university.domain.entity",
        "org.jala.university.account.domain.entity",
})

public class ApplicationConfig {

    /**
     * Provides a CreditCardApplication bean.
     *
     * @return a new CreditCardApplication instance
     */
    @Bean
    public CreditCardApplication creditCardApplication() {
        return new CreditCardApplication();
    }

    /**
     * Provides a UserMapper bean.
     *
     * @return a new UserMapper instance
     */
    @Bean
    public UserMapper userMapper() {
        return new UserMapper();
    }

    /**
     * Provides an AccountMapper bean.
     *
     * @return a new AccountMapper instance
     */
    @Bean
    public AccountMapper accountMapper() {
        return new AccountMapper();
    }

    /**
     * Provides a DocumentStorageService bean.
     *
     * @param documentsBasePath The base path for document storage, injected from properties.
     * @return a new LocalDocumentStorage instance, cast to CreditCardService.DocumentStorageService.
     */
    @Bean
    public DocumentStorageService documentStorageService(
            @Value("${app.document.storage.path:./storage/documents}") String documentsBasePath) {
        return new LocalDocumentStorage(documentsBasePath);
    }

    /**
     * Provides a CreditCardServiceDependencies bean.
     *
     * @param entityManager the entity manager
     * @param auditService the audit service
     * @param docStorage the document storage service
     * @param attachedDocRepo the attached document repository
     * @param attachedDocMapper the attached document mapper
     * @param localDocStorage the local document storage
     * @param notification the notification service
     * @param creditCardApplicationDAO the credit card application DAO
     * @param creditCardDAO the credit card DAO
     * @param transactionDAO the transaction DAO
     * @return a new CreditCardServiceDependencies instance
     */
    @Bean
    public CreditCardServiceDependencies creditCardServiceDependencies(
            final EntityManager entityManager,
            final AuditService auditService,
            final DocumentStorageService docStorage,
            final AttachedDocumentRepository attachedDocRepo,
            final AttachedDocumentMapper attachedDocMapper,
            final LocalDocumentStorage localDocStorage,
            final NotificationService notification,
            final CreditCardApplicationDAO creditCardApplicationDAO,
            final CreditCardDAO creditCardDAO,
            final TransactionDAO transactionDAO) {
        return new CreditCardServiceDependencies(
                entityManager, auditService, docStorage, attachedDocRepo,
                attachedDocMapper, localDocStorage, notification, creditCardApplicationDAO,
                creditCardDAO, transactionDAO);
    }

    /**
     * Creates and configures a BCrypt password encoder bean.
     * This method can be overridden by subclasses to provide a different
     * password encoding strategy if needed.
     *
     * @return a configured PasswordEncoder instance
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
