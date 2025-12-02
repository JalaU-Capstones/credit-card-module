package org.jala.university.presentation.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.event.ActionEvent;
import org.jala.university.application.service.CardService;
import org.jala.university.domain.entity.Card;
import org.jala.university.domain.entity.Transaction;
import org.jala.university.presentation.AlertService;
import org.jala.university.presentation.util.SceneSwitcher;
import org.springframework.stereotype.Controller;

import java.io.IOException;

/**
 * Controller for the purchase confirmation view.
 * This controller displays the details of a processed transaction and allows the user to confirm or cancel.
 */
@Controller
public final class PurchaseConfirmationController {
    private static final int LAST_FOUR_DIGITS = 4;

    @FXML
    private Label cardNumberLabel;
    @FXML
    private Label amountLabel;
    @FXML
    private Label commercialNameLabel;
    @FXML
    private Label conceptLabel;
    @FXML
    private Label currentCreditLabel;
    @FXML
    private Label newCreditLabel;
    @FXML
    private Button confirmButton;
    @FXML
    private Button cancelButton;

    private final CardService cardService;
    private final AlertService alertService;
    private final SceneSwitcher sceneSwitcher; // Injected SceneSwitcher
    private Transaction transaction;
    private Card cardBeforeTransaction; // To store the card state before the transaction

    /**
     * Constructs a PurchaseConfirmationController.
     *
     * @param cardService   The service for card-related operations.
     * @param alertService  The service for displaying alerts.
     * @param sceneSwitcher The utility for switching scenes.
     */
    public PurchaseConfirmationController(final CardService cardService,
                                          final AlertService alertService,
                                          final SceneSwitcher sceneSwitcher) {
        this.cardService = cardService;
        this.alertService = alertService;
        this.sceneSwitcher = sceneSwitcher;
    }

    /**
     * Initializes the controller.
     */
    @FXML
    public void initialize() {
        // Initialization logic if needed
    }

    /**
     * Initializes the controller with the processed transaction data and the card's state before the transaction.
     *
     * @param transaction         The processed transaction to display.
     * @param cardBeforeTransaction The card object representing its state before this transaction.
     */
    public void initData(final Transaction transaction, final Card cardBeforeTransaction) {
        this.transaction = transaction;
        this.cardBeforeTransaction = cardBeforeTransaction;
        populateTransactionView();
    }

    /**
     * Populates the view with transaction and card details.
     */
    private void populateTransactionView() {
        if (transaction != null && transaction.getCardNumber() != null) {
            String maskedCardNumber = "**** **** **** "
                + transaction.getCardNumber().substring(
                    transaction.getCardNumber().length() - LAST_FOUR_DIGITS);
            cardNumberLabel.setText(maskedCardNumber);

            amountLabel.setText(String.format("Bs. %.2f", transaction.getAmount()));
            commercialNameLabel.setText(transaction.getCommercialName());
            conceptLabel.setText(transaction.getConcept());

            if (cardBeforeTransaction != null) {
                currentCreditLabel.setText(String.format("Bs. %.2f", cardBeforeTransaction.getAvailableCredit()));
            } else {
                currentCreditLabel.setText("N/A");
            }

            if (transaction.getResultingBalance() != null) {
                newCreditLabel.setText(String.format("Bs. %.2f", transaction.getResultingBalance()));
            } else {
                newCreditLabel.setText("N/A");
            }
        } else {
            cardNumberLabel.setText("N/A");
            amountLabel.setText("N/A");
            commercialNameLabel.setText("N/A");
            conceptLabel.setText("N/A");
            currentCreditLabel.setText("N/A");
            newCreditLabel.setText("N/A");
        }
    }

    /**
     * Handles the action when the confirm button is clicked.
     * Displays a success message and navigates to the main view.
     *
     * @param event The ActionEvent that triggered this method.
     */
    @FXML
    public void handleConfirmClick(ActionEvent event) {
        alertService.showSuccess("Compra Confirmada", "La transacción se ha realizado con éxito.");
        try {
            sceneSwitcher.switchScene(event, "/main-view.fxml", "Main View");
        } catch (IOException e) {
            alertService.showError("Error de Navegación", "No se pudo cargar la vista principal.");
        }
    }

    /**
     * Handles the action when the cancel button is clicked.
     * Navigates back to the select credit card view.
     *
     * @param event The ActionEvent that triggered this method.
     */
    @FXML
    public void handleCancelClick(ActionEvent event) {
        alertService.showInformation("Compra Cancelada", "La transacción ha sido cancelada.");
        try {
            sceneSwitcher.switchScene(event, "/select_credit_card.fxml", "Seleccionar Tarjeta");
        } catch (IOException e) {
            alertService.showError("Error de Navegación", "No se pudo cargar la vista de selección de tarjeta.");
        }
    }
}
