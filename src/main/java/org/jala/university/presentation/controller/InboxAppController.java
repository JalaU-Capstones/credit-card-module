package org.jala.university.presentation.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import org.jala.university.application.service.NotificationService;
import org.jala.university.domain.entity.ResultCardApplication;
import org.jala.university.domain.repository.NotificationGateway;
import org.jala.university.presentation.CreditCardView;
import org.jala.university.presentation.util.SceneSwitcher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Controller for the user's notification inbox view.
 * This class is responsible for fetching and displaying a user's notification history.
 */
@Controller
public class InboxAppController {

    @FXML
    private ListView<String> notificationListView;

    private final NotificationService notificationService;
    private final NotificationGateway notificationGateway;
    private final SceneSwitcher sceneSwitcher;

    /**
     * Initializes the inbox controller.
     *
     * @param notificationService service used for managing user notifications.
     * @param notificationGateway gateway to send notifications.
     * @param sceneSwitcher       utility for switching JavaFX scenes.
     */
    @Autowired
    public InboxAppController(NotificationService notificationService,
                              NotificationGateway notificationGateway, SceneSwitcher sceneSwitcher) {
        this.notificationService = notificationService;
        this.notificationGateway = notificationGateway;
        this.sceneSwitcher = sceneSwitcher;
    }

    /**
     * This method is automatically called by JavaFX after the FXML file has been loaded.
     */
    @FXML
    public void initialize() {
        mostrarNotificacionesApp();
    }

    /**
     * Fetches notifications for a user and displays them in the ListView
     * using the centralized message generation logic.
     */
    private void mostrarNotificacionesApp() {
        // For testing, we will use a hardcoded user ID.
        UUID testUserId = UUID.fromString("a1b2c3d4-e5f6-7890-1234-567890abcdef");

        // 1. Call the service to get the notifications from the database.
        List<ResultCardApplication> notifications = notificationService.findNotificationsByUserId(testUserId);

        // 2. Use the gateway to generate the consistent message for each notification.
        List<String> notificationMessages = notifications.stream()
                .map(notificationGateway::generateMessage)
                .collect(Collectors.toList());

        // 3. Create an ObservableList and set it on the ListView.
        ObservableList<String> items = FXCollections.observableArrayList(notificationMessages);
        notificationListView.setItems(items);

        if (items.isEmpty()) {
            notificationListView.setPlaceholder(new javafx.scene.control.Label("No hay notificaciones para mostrar."));
        }
    }

    /**
     * Handles the action of the "Back" button. Returns the user to the main menu.
     * @param event The action event.
     * @throws IOException If the main view FXML cannot be loaded.
     */
    @FXML
    private void onBackToMain(ActionEvent event) throws IOException {
        sceneSwitcher.switchScene(event, CreditCardView.MAIN.getView().getFileName(), "Menú Principal");
    }
}
