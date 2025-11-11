package org.jala.university.infrastructure.notification;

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
}

