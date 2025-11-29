package org.jala.university.application.service;

import org.jala.university.domain.entity.ResultCardApplication;
import org.springframework.stereotype.Component;

/**
 * Implements the {@link NotificationSenderStrategy} for in-app notifications.
 * This class simulates sending real-time in-app alerts and also provides a method
 * for sending general in-app notifications.
 * This class is designed for extension and is not final.
 */
@Component
public class AppNotificationSender implements NotificationSenderStrategy {

    /**
     * Simulates sending a real-time in-app alert by printing the details to the console.
     * The actual persistent message that appears in the user's inbox is already saved
     * to the database before this method is ever called. This console output is a
     * developer-facing confirmation that the real-time alert step was triggered.
     * This method can be overridden by subclasses if customization is required.
     *
     * @param result  The {@link ResultCardApplication} containing client and request information.
     * @param message The pre-formatted message content to be sent.
     */
    @Override
    public void send(final ResultCardApplication result, final String message) {
        System.out.printf(
                "--- SIMULATING IN-APP REAL-TIME ALERT ---\n"
                + "Recipient User ID: %s\n"
                + "Message: %s\n"
                + "---------------------------------------\n",
                result.getUserId(),
                message
        );
    }

    /**
     * Sends a notification via the app. This method is used for general in-app notifications
     * that are not directly tied to a {@link ResultCardApplication}.
     * This method can be overridden by subclasses if customization is required.
     *
     * @param recipient The recipient's user ID or identifier.
     * @param message The message content.
     */
    public void sendNotification(final String recipient, final String message) {
        System.out.printf(
                "--- SIMULATING IN-APP NOTIFICATION ---\n"
                + "Recipient: %s\n"
                + "Message: %s\n"
                + "---------------------------------------\n",
                recipient,
                message
        );
    }
}
