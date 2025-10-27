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

    private CreditCardService creditCardService;
    private CreditCardApplication currentApplication;

    @FXML
    public void initialize() {
        // For now, we instantiate it directly. In a real application, we would use dependency injection.
        creditCardService = new CreditCardServiceImpl(null, null);
        currentApplication = new CreditCardApplication();

        // Mock data for testing: Simulate an incomplete application
        currentApplication.setStarted(true);
        currentApplication.setFormComplete(true);
        currentApplication.setDocumentsAttached(false); // This will fail the validation
        currentApplication.setCreditLimit(0); // This will also fail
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
        alert.setHeaderText("Operación exitosa");
        alert.setContentText(message);
        alert.showAndWait();
    }
}
