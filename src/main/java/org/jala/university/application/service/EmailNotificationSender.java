package org.jala.university.application.service;

import org.jala.university.domain.entity.ResultCardApplication;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Implementación que simula el envío de notificaciones por correo electrónico.
 */
@Component("emailSender")
public final class EmailNotificationSender
    implements NotificationSenderStrategy {

    private static final Logger LOGGER = LoggerFactory.
            getLogger(EmailNotificationSender.class);

    @Override
    public void send(ResultCardApplication result, String message) {
        LOGGER.info("[EMAIL SENDER SIMULATOR]: Enviando notificación al usuario {}. Estado: {}",
                result.getNombre(), result.getStatus());
        LOGGER.debug("Cuerpo del Email: {}", message);
    }

    /**
     * Sends a notification via email.
     * @param recipient The recipient's identifier (e.g., email address).
     * @param message The message content to send.
     */
    public void sendNotification(String recipient, String message) {
        LOGGER.info("[EMAIL SENDER SIMULATOR]: Enviando notificación por email a {}. Mensaje: {}",
                recipient, message);
    }
}

