package org.jala.university.presentation;

import javafx.scene.control.Alert;
import org.springframework.stereotype.Service;

/**
 * Service implementation for displaying alerts.
 */
@Service
public class AlertServiceImpl implements AlertService {

    /**
     * Shows an information alert.
     *
     * @param title   The title of the alert.
     * @param message The message content.
     */
    @Override
    public void showInformation(String title, String message) {
        showAlert(Alert.AlertType.INFORMATION, title, message);
    }

    /**
     * Shows a warning alert.
     *
     * @param title   The title of the alert.
     * @param message The message content.
     */
    @Override
    public void showWarning(String title, String message) {
        showAlert(Alert.AlertType.WARNING, title, message);
    }

    /**
     * Shows an error alert.
     *
     * @param title   The title of the alert.
     * @param message The message content.
     */
    @Override
    public void showError(String title, String message) {
        showAlert(Alert.AlertType.ERROR, title, message);
    }

    /**
     * Shows a success alert.
     *
     * @param title   The title of the alert.
     * @param message The message content.
     */
    @Override
    public void showSuccess(String title, String message) {
        showAlert(Alert.AlertType.CONFIRMATION, title, message);
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
