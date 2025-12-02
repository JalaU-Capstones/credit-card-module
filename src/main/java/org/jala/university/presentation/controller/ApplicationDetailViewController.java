package org.jala.university.presentation.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.enums.EstadoSolicitud; // Importar EstadoSolicitud
import org.jala.university.presentation.util.SceneSwitcher;
import org.springframework.stereotype.Controller;

import java.io.IOException;

/**
 * Controller for the application detail view.
 * This class is final to prevent extension.
 */
@Controller
public final class ApplicationDetailViewController {

    @FXML
    private Label idLabel;
    @FXML
    private Label dateLabel;
    @FXML
    private Label cardTypeLabel;
    @FXML
    private Label statusLabel;
    @FXML
    private Label commentsLabel;

    private final SceneSwitcher sceneSwitcher;

    /**
     * Constructor for ApplicationDetailViewController.
     * Spring will inject dependencies.
     *
     * @param sceneSwitcher The utility for switching scenes.
     */
    public ApplicationDetailViewController(SceneSwitcher sceneSwitcher) {
        this.sceneSwitcher = sceneSwitcher;
    }

    /**
     * Sets the application details to be displayed.
     *
     * @param application The application to display.
     */
    public void setApplication(final CreditCardApplication application) {
        idLabel.setText(application.getId().toString());
        dateLabel.setText(application.getCreatedAt().toLocalDate().toString());
        cardTypeLabel.setText(application.getCardTypeRequested()
                != null ? application.getCardTypeRequested().toString() : "N/A");
        commentsLabel.setText("No comments available");

        // Corregido: Usar el enum directamente en el switch o su representación en String
        EstadoSolicitud currentStatus = application.getStatus();
        statusLabel.setText(currentStatus.getDescripcion()); // Asumiendo que EstadoSolicitud tiene getDescripcion()

        switch (currentStatus) {
            case APROBADA:
                statusLabel.setStyle("-fx-text-fill: green;");
                break;
            case RECHAZADA:
                statusLabel.setStyle("-fx-text-fill: red;");
                break;
            case EN_REVISION:
            case ENVIADA:
            case PENDIENTE:
                statusLabel.setStyle("-fx-text-fill: orange;");
                break;
            default:
                statusLabel.setStyle("-fx-text-fill: black;"); // Default color
                break;
        }
    }

    /**
     * Handles the action of returning to the user applications view.
     * This method is triggered when the "Volver" button is clicked.
     *
     * @param event The ActionEvent that triggered this method.
     * @throws IOException if the FXML file for the user applications view cannot be loaded.
     */
    @FXML
    private void handleVolver(ActionEvent event) throws IOException {
        sceneSwitcher.switchScene((javafx.scene.Node) event.getSource(),
                "/user_applications.fxml", "Mis Solicitudes");
    }
}
