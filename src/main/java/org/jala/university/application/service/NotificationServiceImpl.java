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
    /**
     * Notifies the client about the approval or rejection of their card application
     * by generating a descriptive message and sending it through the configured channels.
     *
     * @param result the {@link ResultCardApplication} containing all required details
     *               for message generation and routing
     */
    @Override
    public void notifyCardApplicationDecision(ResultCardApplication result) {
        String message = notificationGateway.generateMessage(result);
        notificationGateway.sendNotification(result, message);
    }

}
