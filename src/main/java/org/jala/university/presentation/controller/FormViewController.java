package org.jala.university.presentation.controller;

import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.jala.university.application.dto.UpdateResultDTO;
import org.jala.university.application.service.AuditService;
import org.jala.university.application.service.AuditServiceImpl;
import org.jala.university.application.service.CreditCardService;
import org.jala.university.application.service.CreditCardServiceImpl;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.commons.presentation.BaseController;

public final class FormViewController extends BaseController {

    @FXML
    private TextField nameField;
    @FXML
    private TextField creditLimitField;
    @FXML
    private Button sendButton;
    @FXML
    private Button consultButton;

    private CreditCardApplication application;
    private CreditCardService creditCardService;
    private AuditService auditService;

    public void setApplication(CreditCardApplication application) {
        this.application = application;
        initializeForm();
    }

    private void initializeForm() {
        // For now, we instantiate services directly. In a real application, we would use dependency injection.
        this.auditService = new AuditServiceImpl();
        this.creditCardService = new CreditCardServiceImpl(null, null, auditService);

        if ("EN_REVISION".equals(application.getStatus())) {
            setReadOnlyMode();
        }
    }

    private void setReadOnlyMode() {
        nameField.setEditable(false);
        creditLimitField.setEditable(false);
        sendButton.setVisible(false);
        consultButton.setVisible(true);
    }

    @FXML
    private void onSendRequest(ActionEvent event) {
        // Mock data for submission
        application.setStarted(true);
        application.setFormComplete(true);
        application.setDocumentsAttached(true);

        try {
            application.setCreditLimit(Double.parseDouble(creditLimitField.getText()));
        } catch (NumberFormatException e) {
            application.setCreditLimit(0);
        }

        UpdateResultDTO result = creditCardService.submitRequest(application);

        if (result.isSuccess()) {
            showSuccess(result.getMessage());
            setReadOnlyMode();
        } else {
            showError(result.getMessage());
        }
    }

    @FXML
    private void onConsultRequest(ActionEvent event) {
        // Future work: Implement navigation to the detailed view (HU10)
        showInfo("Funcionalidad no implementada", "Aquí se mostrará la vista de consulta de la solicitud.");
    }

    @FXML
    private void onCreditLimitControl(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/credit-card-view.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Control de Límite de Crédito");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            showError("No se pudo abrir la ventana de control de límite: " + e.getMessage());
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

    private void showInfo(String header, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Información");
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }


}
