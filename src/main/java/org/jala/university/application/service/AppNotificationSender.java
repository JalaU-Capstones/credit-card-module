package org.jala.university.application.service;

import org.jala.university.domain.entity.ResultCardApplication;
import org.springframework.stereotype.Component;

@Component
public final class AppNotificationSender implements NotificationSenderStrategy {

    /**
     * Simulates sending a real-time in-app alert by printing the details to the console.
     * The actual persistent message that appears in the user's inbox is already saved
     * to the database before this method is ever called. This console output is a
     * developer-facing confirmation that the real-time alert step was triggered.
     *
     * @param result  The {@link ResultCardApplication} containing client and request information.
     * @param message The pre-formatted message content to be sent.
     */
    @Override
    public void send(ResultCardApplication result, String message) {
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
     * Sends a notification via the app.
     * @param recipient The recipient's user ID or identifier.
     * @param message The message content.
     */
    public void sendNotification(String recipient, String message) {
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
