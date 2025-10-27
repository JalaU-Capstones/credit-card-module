package org.jala.university.presentation.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import org.jala.university.application.dto.UpdateResultDTO;
import org.jala.university.application.service.CreditCardService;
import org.jala.university.application.service.CreditCardServiceImpl;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.commons.presentation.BaseController;

import java.io.IOException;

public final class MainViewController extends BaseController {

    private static final int MOCK_CREDIT_LIMIT = 5000;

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
        // The validation logic is now centralized in the service layer.
        UpdateResultDTO result = creditCardService.submitRequest(currentApplication);

        if (result.isSuccess()) {
            showSuccess(result.getMessage());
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

    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Éxito");
        alert.setHeaderText("Solicitud Enviada");
        alert.setContentText(message);
        alert.showAndWait();
    }
}
