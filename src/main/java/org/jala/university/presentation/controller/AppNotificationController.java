package org.jala.university.presentation.controller;

import org.jala.university.ServiceFactory;
import org.jala.university.application.service.NotificationService;

public class AppNotificationController {
    private final NotificationService notificationService;

    public AppNotificationController() {
        this.notificationService = ServiceFactory.getNotificationService();
    }
}
