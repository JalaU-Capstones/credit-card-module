package org.jala.university.application.service;

import org.jala.university.domain.entity.ResultCardApplication;
import org.jala.university.domain.repository.NotificationGateway;
/**
 * Implements the {@link NotificationService} interface, providing the logic
 * to process and send notifications related to {@link ResultCardApplication} decisions.
 * Uses the {@link NotificationGateway} domain port to delegate message generation
 * and delivery to the corresponding communication channels.
 */
public final class NotificationServiceImpl implements NotificationService {

    private final NotificationGateway notificationGateway;

    /**
     * Creates an instance of {@code NotificationServiceImpl} with the specified
     * {@link NotificationGateway} dependency.
     *
     * @param notificationGateway the domain port responsible for generating and sending notifications
     */
    public NotificationServiceImpl(NotificationGateway notificationGateway) {
            this.notificationGateway = notificationGateway;
    }

    @Override
    public void notifyCardApplicationDecision(ResultCardApplication result) {
        String message = notificationGateway.generateMessage(result);
        notificationGateway.sendNotification(result, message);
    }

}
