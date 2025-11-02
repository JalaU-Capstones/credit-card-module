package org.jala.university.presentation.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.commons.presentation.BaseController;

import java.io.IOException;

public final class MainViewController extends BaseController {

    private CreditCardApplication currentApplication;

    @FXML
    public void initialize() {
        // For now, we create a new application. In a real scenario, we would load an existing one.
        currentApplication = new CreditCardApplication();
        // To test the read-only mode, you could set the status here:
        // currentApplication.setStatus("EN_REVISION");
    }

    @FXML
    private void onCardApplication(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/form-view.fxml"));
        Parent newRoot = loader.load();

        // Pass the application to the form controller
        FormViewController controller = loader.getController();
        controller.setApplication(currentApplication);

        Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        currentStage.setScene(new Scene(newRoot));
        currentStage.setTitle("Formulario de Solicitud");
        currentStage.show();
    }

    @FXML
    private void onCreditLimitControl(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/credit-card-view.fxml"));
        Parent newRoot = loader.load();

        Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        currentStage.setScene(new Scene(newRoot));
        currentStage.setTitle("Control de Límite de Crédito");
        currentStage.show();
    }

}
