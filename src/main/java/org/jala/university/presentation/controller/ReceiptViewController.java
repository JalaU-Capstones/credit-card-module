package org.jala.university.presentation.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import org.jala.university.application.dto.TransactionRecordDTO;
import org.jala.university.application.service.SessionService; // Import SessionService
import org.jala.university.domain.entity.User; // Import User
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

/**
 * Controller for the receipt view, displaying details of a transaction.
 * Allows the user to view transaction details and simulate sending a receipt via email.
 */
@Controller
public final class ReceiptViewController {

    private static final Logger LOGGER = LoggerFactory.getLogger(ReceiptViewController.class);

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
    @FXML
    private Label tipoLabel; // New FXML field for transaction type
    @FXML
    private Label saldoResultanteLabel; // New FXML field for resulting balance

    private TransactionRecordDTO currentTransaction;
    private final SessionService sessionService; // Injected SessionService

    /**
     * Constructs a ReceiptViewController with necessary dependencies.
     *
     * @param sessionService The service for managing user sessions.
     */
    @Autowired
    public ReceiptViewController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    /**
     * Initializes the controller. This method is called by JavaFX after the FXML file has been loaded.
     */
    @FXML
    public void initialize() {
        // Initialization logic if needed
    }

    /**
     * Loads and displays the details of a given transaction.
     *
     * @param transaction The TransactionRecordDTO containing the details to display.
     */
    public void initData(TransactionRecordDTO transaction) {
        this.currentTransaction = transaction;
        if (transaction != null) {
            idLabel.setText("ID: " + transaction.getUserId()); // Displaying User ID as transaction ID for now
            comercioLabel.setText("Comercio: " + transaction.getSourceName());
            montoLabel.setText("Monto: " + transaction.getAmount());
            fechaLabel.setText("Fecha: " + transaction.getFormattedDate());
            estadoLabel.setText("Estado: " + transaction.getState());
            tipoLabel.setText("Tipo: " + transaction.getType());
            saldoResultanteLabel.setText("Saldo Resultante: " + transaction.getResultingBalance());
        } else {
            loadNullReceipt();
        }
    }

    /**
     * Displays default "null" values for all receipt fields.
     */
    public void loadNullReceipt() {
        idLabel.setText("ID: N/A");
        comercioLabel.setText("Comercio: N/A");
        montoLabel.setText("Monto: N/A");
        fechaLabel.setText("Fecha: N/A");
        estadoLabel.setText("Estado: N/A");
        tipoLabel.setText("Tipo: N/A");
        saldoResultanteLabel.setText("Saldo Resultante: N/A");
    }

    /**
     * Simulates sending the transaction receipt to the current user's email.
     * Displays a success alert upon simulated sending.
     */
    @FXML
    private void onSendEmail() {
        User currentUser = sessionService.getCurrentUser();
        String userEmail = (currentUser != null) ? currentUser.getEmail() : "correo@ejemplo.com";

        LOGGER.info("Simulating sending receipt for transaction ID {} to email: {}",
                (currentTransaction != null ? currentTransaction.getUserId() : "N/A"), userEmail);

        showAlert(Alert.AlertType.INFORMATION, "Envío de Comprobante",
                "El comprobante ha sido enviado simuladamente a: " + userEmail);
    }

    /**
     * Closes the receipt view modal window.
     */
    @FXML
    private void onClose() {
        Stage stage = (Stage) idLabel.getScene().getWindow();
        stage.close();
    }

    /**
     * Displays an alert dialog.
     *
     * @param type    The type of alert.
     * @param title   The title of the alert window.
     * @param message The message content of the alert.
     */
    private void showAlert(final Alert.AlertType type, final String title, final String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
