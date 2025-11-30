package org.jala.university.presentation.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import org.springframework.stereotype.Controller;

@Controller
public final class ReceiptViewController {

    @FXML
    private Label idLabel;

    @FXML
    private Label comercioLabel;

    @FXML
    private Label montoLabel;

    @FXML
    private Label fechaLabel;

    @FXML
    private Label estadoLabel;

    public void loadNullReceipt() {
        idLabel.setText("ID: null");
        comercioLabel.setText("Comercio: null");
        montoLabel.setText("Monto: null");
        fechaLabel.setText("Fecha: null");
        estadoLabel.setText("Estado: null");
    }

    @FXML
    private void onSendEmail() {
        System.out.println("Simulación: Enviando comprobante al correo...");
    }

    @FXML
    private void onClose() {
        Stage stage = (Stage) idLabel.getScene().getWindow();
        stage.close();
    }
}
