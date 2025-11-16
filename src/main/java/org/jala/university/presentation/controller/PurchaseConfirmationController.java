package org.jala.university.presentation.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import org.jala.university.application.service.CreditCardService;
import org.jala.university.domain.entity.Transaction;
import org.jala.university.domain.valueobject.PurchaseSummary;
import org.jala.university.presentation.AlertService; // Import AlertService

/**
 * Controller for the purchase confirmation view.
 */
public final class PurchaseConfirmationController {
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

    private final CreditCardService creditCardService;
    private final AlertService alertService; // Inject AlertService
    private Transaction transaction;
    private PurchaseSummary summary;

    public PurchaseConfirmationController(final CreditCardService creditCardService,
                                          final AlertService alertService) { // Add AlertService to constructor
        this.creditCardService = creditCardService;
        this.alertService = alertService;
    }

    // Method to set the purchase summary, used by tests
    public void setPurchaseSummary(final PurchaseSummary summary) {
        this.summary = summary;
    }

    // Method to set the transaction, used by tests
    public void setTransaction(final Transaction transaction) {
        this.transaction = transaction;
    }

    // Method to get the transaction, used by tests for verification
    public Transaction getTransaction() {
        return transaction;
    }

    @FXML
    public void initialize() {
        if (summary != null) {
            populateSummaryView();
        }
    }

    private void populateSummaryView() {
        cardNumberLabel.setText(summary.getMaskedCardNumber());
        amountLabel.setText(String.format("%.2f", summary.getAmount()));
        commercialNameLabel.setText(summary.getCommercialName());
        conceptLabel.setText(summary.getConcept());
        currentCreditLabel.setText(String.format("%.2f", summary.getCurrentCredit()));
        newCreditLabel.setText(String.format("%.2f", summary.getNewCredit()));
    }

    @FXML
    public void handleConfirmPurchase() { // Renamed from handleConfirmClick
        System.out.println("Transaction in handleConfirmPurchase: " + transaction); // Debugging line
        try {
            creditCardService.processPurchase(transaction);
            alertService.showSuccess("Compra Aprobada", "La transacción se ha realizado con éxito.");
            disableButtons();
        } catch (final Exception e) {
            alertService.showError("Error en la Compra", "Error al procesar la compra: " + e.getMessage());
        }
    }

    @FXML
    public void handleCancel() { // Renamed from handleCancelClick
        System.out.println("Purchase canceled. Navigating back...");
        disableButtons();
    }

    private void disableButtons() {
        if (confirmButton != null) {
            confirmButton.setDisable(true);
        }
        if (cancelButton != null) {
            cancelButton.setDisable(true);
        }
    }
}
