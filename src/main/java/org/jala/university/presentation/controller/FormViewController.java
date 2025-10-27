package org.jala.university.presentation.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import org.jala.university.application.dto.ValidationResult;
import org.jala.university.application.service.CreditCardService;
import org.jala.university.application.service.CreditCardServiceImpl;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.commons.presentation.BaseController;

public final class FormViewController extends BaseController {

    private CreditCardService creditCardService;

    private CreditCardApplication currentApplication;

    @FXML
    public void initialize() {
        // For now, we instantiate it directly. In a real application, we would use dependency injection.
        creditCardService = new CreditCardServiceImpl(null, null);
        currentApplication = new CreditCardApplication();
        // This is a temporary mock. In a real scenario, the application would be initialized based on user actions.
        currentApplication.setStarted(true);
        currentApplication.setFormComplete(true);
        currentApplication.setDocumentsAttached(false);
        currentApplication.setCreditLimit(0);
    }

    @FXML
    private void onSendRequest(ActionEvent event) {
        ValidationResult result = creditCardService.validatePreviousSteps(currentApplication);
        if (!result.isValid()) {
            showError(result.getErrorMessage());
            return;
        }
        creditCardService.submitRequest(currentApplication);
        showSuccess("Su solicitud ha sido enviada correctamente.");
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error de validación");
        alert.setHeaderText(null);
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
