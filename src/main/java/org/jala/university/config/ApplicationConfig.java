package org.jala.university.config;

import org.jala.university.application.mapper.AccountMapper;
import org.jala.university.application.mapper.UserMapper;
import org.jala.university.domain.repository.CardRepository;
import org.jala.university.domain.repository.CardJpaRepository;
import org.jala.university.infrastructure.persistence.adapter.JpaCardRepositoryAdapter;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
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
 * <p>
 * NOTE: The 'transactionRepository' bean has been removed because Spring Data JPA
 * automatically generates it via @EnableJpaRepositories, resolving a dependency
 * injection conflict.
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
     * Provides a {@link UserMapper} bean.
     * This method is designed for extension; subclasses can override it to provide a custom UserMapper implementation.
     *
     * @return a new {@link UserMapper} instance.
     */
    @Bean
    public UserMapper userMapper() {
        return new UserMapper();
    }

    /**
     * Provides an {@link AccountMapper} bean.
     * This method is designed for extension;
     * subclasses can override it to provide a custom AccountMapper implementation.
     *
     * @return a new {@link AccountMapper} instance.
     */
    @Bean
    public AccountMapper accountMapper() {
        return new AccountMapper();
    }

    /**
     * Provides a {@link CardRepository} bean, implemented by {@link JpaCardRepositoryAdapter}.
     * This bean is marked as primary to resolve conflicts when multiple {@link CardRepository}
     * implementations are available.
     *
     * @param cardJpaRepository The Spring Data JPA repository for Card entities.
     * @return a new {@link JpaCardRepositoryAdapter} instance.
     */
    @Bean
    @Primary
    public CardRepository cardRepository(CardJpaRepository cardJpaRepository) {
        return new JpaCardRepositoryAdapter(cardJpaRepository);
    }

    /**
     * Creates and configures a BCrypt password encoder bean.
     * This method is designed for extension; subclasses can override it to provide a different
     * password encoding strategy if needed.
     *
     * @return a configured {@link PasswordEncoder} instance.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
