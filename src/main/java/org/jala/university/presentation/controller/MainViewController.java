package org.jala.university.presentation.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage; // Importación añadida
import org.jala.university.application.dto.ValidationError;
import org.jala.university.application.service.CreditCardService;
import org.jala.university.application.service.CreditCardServiceImpl;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.commons.presentation.BaseController;

import java.io.IOException;
import java.util.List;

public final class MainViewController extends BaseController {

    private CreditCardService creditCardService;
    private CreditCardApplication currentApplication;

    @FXML
    public void initialize() {
        // For now, we instantiate it directly. In a real application, we would use dependency injection.
        creditCardService = new CreditCardServiceImpl(null, null);
        currentApplication = new CreditCardApplication();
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
        List<ValidationError> errors = creditCardService.collectValidationErrors(currentApplication);

        if (!errors.isEmpty()) {
            StringBuilder errorMessage = new StringBuilder("No se puede enviar la solicitud:\n\n");
            for (ValidationError error : errors) {
                errorMessage.append("- ").append(error.getMessage()).append("\n");
            }
            showError(errorMessage.toString());
            return;
        }

        creditCardService.submitRequest(currentApplication);
        showSuccess("Su solicitud ha sido enviada correctamente.");
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error en la solicitud");
        alert.setHeaderText("Validación de secciones incompletas");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Éxito");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
