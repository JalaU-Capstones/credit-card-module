package org.jala.university.infrastructure.notification;

import org.jala.university.domain.entity.ResultCardApplication;

public final class AppNotificationSender implements NotificationSenderStrategy {
    @Override
    public void send(ResultCardApplication result, String message) {
        System.out.printf("AppNotification:", result.getNombre(), message);
    }
}
