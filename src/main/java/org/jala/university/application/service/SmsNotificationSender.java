package org.jala.university.application.service;

import org.jala.university.domain.entity.ResultCardApplication;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Implementación que simula el envío de notificaciones por SMS.
 */
@Component("smsSender")
public final class SmsNotificationSender implements NotificationSenderStrategy {

    private static final Logger LOGGER = LoggerFactory.
            getLogger(SmsNotificationSender.class);

    @Override
    public void send(ResultCardApplication result, String message) {
        LOGGER.info("[SMS SENDER SIMULATOR]: Enviando notificación al usuario {}. Estado: {}",
                result.getNombre(), result.getStatus());
        LOGGER.debug("Cuerpo del SMS: {}", message);
    }

    /**
     * Sends a notification via SMS.
     * @param recipient The recipient's phone number or identifier.
     * @param message The message content.
     */
    public void sendNotification(String recipient, String message) {
        LOGGER.info("[SMS SENDER SIMULATOR]: Enviando notificación SMS a {}. Mensaje: {}",
                recipient, message);
    }
}
