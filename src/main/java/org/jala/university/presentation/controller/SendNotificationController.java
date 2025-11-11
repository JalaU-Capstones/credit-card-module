package org.jala.university.presentation.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import org.jala.university.ServiceFactory;
import org.jala.university.application.service.NotificationService;
import org.jala.university.domain.entity.CardType;
import org.jala.university.domain.entity.ResultCardApplication;
import org.jala.university.domain.entity.StatusResultCardApplication;

import java.util.UUID;

/**
 * Controller to trigger the sending of a notification.
 * This acts as a test utility or an interface for an admin/credit officer.
 */
public class SendNotificationController {
    private final NotificationService notificationService;

    public SendNotificationController() {
        this.notificationService = ServiceFactory.getNotificationService();
    }

    @FXML
    private void onSendAppNotification() {
        ResultCardApplication result = new ResultCardApplication(
                UUID.fromString("a1b2c3d4-e5f6-7890-1234-567890abcdef"), // Use a consistent test UUID
                "Pablo Martinez",
                "102345678",
                "REQ-006-0088",
                CardType.CREDIT,
                StatusResultCardApplication.APROBADA
        );
        notificationService.notifyCardApplicationDecision(result);
        showAlert("Notificacion enviada",
                "Se ha notificado al usuario sobre el resultado de su solicitud "
                        + result.getStatus());
    }
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
