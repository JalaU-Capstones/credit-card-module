package org.jala.university.presentation.controller;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import org.jala.university.application.service.NotificationService;
import org.jala.university.application.service.SessionService;
import org.jala.university.domain.entity.Notification;
import org.jala.university.presentation.CreditCardView;
import org.jala.university.presentation.util.SceneSwitcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

/**
 * Controller for the user's notification inbox view.
 * This class is responsible for fetching and displaying a user's notification history.
 * This class is designed for extension and is not final.
 */
@Controller
public class InboxAppController {

    private static final Logger LOGGER = LoggerFactory.getLogger(InboxAppController.class);

    @FXML
    private ListView<String> notificationListView;

    private final NotificationService notificationService;
    private final SceneSwitcher sceneSwitcher;
    private final SessionService sessionService;

    /**
     * Constructs an InboxAppController with the necessary dependencies.
     * This method can be overridden by subclasses if customization is required.
     *
     * @param notificationService The service for managing user notifications.
     * @param sceneSwitcher       The utility for switching JavaFX scenes.
     * @param sessionService      The service for managing user session information.
     */
    @Autowired
    public InboxAppController(
            final NotificationService notificationService,
            final SceneSwitcher sceneSwitcher,
            final SessionService sessionService) {
        this.notificationService = notificationService;
        this.sceneSwitcher = sceneSwitcher;
        this.sessionService = sessionService;
    }

    /**
     * Initializes the controller after its root element has been processed.
     * This method can be overridden by subclasses if customization is required.
     */
    @FXML
    public void initialize() {
        loadUserNotifications();
    }

    /**
     * Fetches and displays notifications for the currently logged-in user.
     * This method can be overridden by subclasses if customization is required.
     */
    private void loadUserNotifications() {
        UUID currentUserId = sessionService.getCurrentUserId();
        if (currentUserId == null) {
            LOGGER.warn("No user is currently logged in. Cannot display notifications.");
            notificationListView.setPlaceholder(new Label("Inicie sesión para ver sus notificaciones."));
            notificationListView.setItems(FXCollections.observableArrayList());
            return;
        }

        List<Notification> notifications = notificationService.getNotificationsByUserId(currentUserId);
        if (notifications == null) {
            notifications = Collections.emptyList();
            LOGGER.warn("Notification service returned null for user ID: {}", currentUserId);
        }

        List<String> notificationMessages = notifications.stream()
                .map(Notification::getMessage)
                .collect(Collectors.toList());

        ObservableList<String> items = FXCollections.observableArrayList(notificationMessages);
        notificationListView.setItems(items);

        if (items.isEmpty()) {
            notificationListView.setPlaceholder(new Label("No hay notificaciones para mostrar."));
        }
    }

    /**
     * Handles the action to return to the main menu.
     * This method can be overridden by subclasses if customization is required.
     *
     * @param event The ActionEvent that triggered this method.
     * @throws IOException if the FXML file for the main view cannot be loaded.
     */
    @FXML
    private void onBackToMain(final ActionEvent event) throws IOException {
        sceneSwitcher.switchScene(event, CreditCardView.MAIN.getView().getFileName(), "Menú Principal");
    }
}
