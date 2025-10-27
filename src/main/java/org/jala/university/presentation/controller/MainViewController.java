package org.jala.university.presentation.controller;

import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.paint.Color;
import javafx.stage.Popup;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.jala.university.application.dto.UpdateResultDTO;
import org.jala.university.application.service.CreditCardService;
import org.jala.university.application.service.CreditCardServiceImpl;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.commons.presentation.BaseController;

import java.io.IOException;

public final class MainViewController extends BaseController {

    private static final int MOCK_CREDIT_LIMIT = 5000;
    private static final int TOAST_DURATION_SECONDS = 3;
    private static final int TOAST_PADDING = 10;
    private static final double TOAST_OPACITY = 0.75;
    private static final int TOAST_CORNER_RADII = 5;
    private static final int TOAST_Y_OFFSET = 20;

    private CreditCardService creditCardService;
    private CreditCardApplication currentApplication;

    @FXML
    public void initialize() {
        // For now, we instantiate it directly. In a real application, we would use dependency injection.
        creditCardService = new CreditCardServiceImpl(null, null);
        currentApplication = new CreditCardApplication();

        // Mock data to pass validations for testing the submission flow
        currentApplication.setStarted(true);
        currentApplication.setFormComplete(true);
        currentApplication.setDocumentsAttached(true);
        currentApplication.setCreditLimit(MOCK_CREDIT_LIMIT);
    }

    @FXML
    private void onCardApplication(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/form-view.fxml"));
        Parent newRoot = loader.load();

        Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();

        currentStage.setScene(new Scene(newRoot));
        currentStage.setTitle("Formulario");
        currentStage.show();
    }

    @FXML
    private void onSendRequest(ActionEvent event) {
        UpdateResultDTO result = creditCardService.submitRequest(currentApplication);

        if (result.isSuccess()) {
            Stage owner = (Stage) ((Node) event.getSource()).getScene().getWindow();
            showSuccess(result.getMessage(), owner);
        } else {
            showError(result.getMessage());
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error en la solicitud");
        alert.setHeaderText("Validación fallida");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showSuccess(String message, Stage owner) {
        // Future work: Add animations or more complex styling.
        Popup toast = new Popup();
        toast.setAutoHide(true);

        Label messageLabel = new Label(message);
        messageLabel.setTextFill(Color.WHITE);
        messageLabel.setPadding(new Insets(TOAST_PADDING));

        BackgroundFill fill = new BackgroundFill(
                Color.rgb(0, 0, 0, TOAST_OPACITY),
                new CornerRadii(TOAST_CORNER_RADII),
                Insets.EMPTY
        );
        messageLabel.setBackground(new Background(fill));

        toast.getContent().add(messageLabel);

        toast.setOnShown(e -> {
            // Position the toast below the main window
            toast.setX(owner.getX() + owner.getWidth() / 2 - toast.getWidth() / 2);
            toast.setY(owner.getY() + owner.getHeight() - toast.getHeight() - TOAST_Y_OFFSET);
        });

        toast.show(owner);

        // Hide the toast after a few seconds
        PauseTransition delay = new PauseTransition(Duration.seconds(TOAST_DURATION_SECONDS));
        delay.setOnFinished(e -> toast.hide());
        delay.play();
    }
}
