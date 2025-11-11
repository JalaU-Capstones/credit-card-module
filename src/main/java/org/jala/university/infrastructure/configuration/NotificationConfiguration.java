package org.jala.university.infrastructure.configuration;

import org.jala.university.application.service.NotificationService;
import org.jala.university.application.service.NotificationServiceImpl;
import org.jala.university.domain.repository.NotificationGateway;
import org.jala.university.domain.repository.ResultCardApplicationRepository;
import org.jala.university.infrastructure.notification.NotificationGatewayImpl;
import org.jala.university.infrastructure.notification.NotificationSenderStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import java.util.List;

/**
 * Spring configuration class for the notification module.
 * This class is responsible for defining the beans and their dependencies.
 */
@Configuration
@EnableJpaRepositories(basePackages = "org.jala.university.domain.repository")
public class NotificationConfiguration {

    /**
     * Creates the bean for the NotificationGateway.
     * It automatically injects all beans that implement the NotificationSenderStrategy interface.
     *
     * @param senderStrategies A list of all available notification sender strategies.
     * @return An implementation of the NotificationGateway.
     */
    @Bean
    public NotificationGateway notificationGateway(List<NotificationSenderStrategy> senderStrategies) {
        return new NotificationGatewayImpl(senderStrategies);
    }

    /**
     * Creates the bean for the NotificationService.
     *
     * @param notificationGateway The gateway for sending notifications.
     * @param resultRepository    The repository for saving notification results.
     * @return An implementation of the NotificationService.
     */
    @Bean
    public NotificationService notificationService(
            NotificationGateway notificationGateway,
            ResultCardApplicationRepository resultRepository) {
        return new NotificationServiceImpl(notificationGateway, resultRepository);
    }
}
