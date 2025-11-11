package org.jala.university.presentation.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import org.jala.university.ServiceFactory;
import org.jala.university.application.service.NotificationService;
import org.jala.university.domain.entity.CardType;
import org.jala.university.domain.entity.ResultCardApplication;
import org.jala.university.domain.entity.StatusResultCardApplication;

import java.util.UUID;

public class AppNotificationController {
    private final NotificationService notificationService;

    public AppNotificationController() {

        this.notificationService = ServiceFactory.getNotificationService();
    }

    @FXML
    private void onSendAppNotification() {
        ResultCardApplication result = new ResultCardApplication(
                UUID.randomUUID(),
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
