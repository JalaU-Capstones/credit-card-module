package org.jala.university.infrastructure.notification;

import org.jala.university.domain.entity.ResultCardApplication;
/**
 * Strategy interface: defines the contract for sending the message
 * through a communication channel (SMS, Email, In-App).
 */
public interface NotificationSenderStrategy {
    /**
     * Sends a notification message to the client through the
     * implemented communication channel.
     *
     * @param result the {@link ResultCardApplication} containing
     *               client and request information
     * @param message the message content to be sent
     */
    void send(ResultCardApplication result, String message);
}
