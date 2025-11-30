package org.jala.university.presentation.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.regex.Pattern;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import org.jala.university.domain.entity.Transaction;

/**
 * Controller for the purchase form view.
 */
public final class PurchaseFormController {
    private static final Pattern AMOUNT_PATTERN = Pattern.compile("^\\d+(\\.\\d{1,2})?$");
    private static final int MAX_COMMERCIAL_NAME_LENGTH = 100;
    private static final int MAX_CONCEPT_LENGTH = 200;

    @FXML
    private TextField amountField;
    @FXML
    private TextField commercialNameField;
    @FXML
    private TextField conceptField;
    @FXML
    private DatePicker datePicker;
    @FXML
    private Button continueButton;
    @FXML
    private Label amountErrorLabel;
    @FXML
    private Label commercialNameErrorLabel;
    @FXML
    private Label conceptErrorLabel;

    private final BooleanProperty isAmountValid = new SimpleBooleanProperty(false);
    private final BooleanProperty isCommercialNameValid = new SimpleBooleanProperty(false);
    private final BooleanProperty isConceptValid = new SimpleBooleanProperty(false);

    private UUID selectedCardId;

    /**
     * Sets the selected card id.
     * @param selectedCardId The selected card id.
     */
    public void setSelectedCardId(final UUID selectedCardId) {
        this.selectedCardId = selectedCardId;
    }

    /**
     * Initializes the controller.
     */
    @FXML
    public void initialize() {
        datePicker.setValue(LocalDate.now());
        datePicker.setEditable(false);

        setupValidationListeners();
        continueButton.disableProperty().bind(
            isAmountValid.not().or(isCommercialNameValid.not()).or(isConceptValid.not()));
    }

    private void setupValidationListeners() {
        amountField.textProperty().addListener((obs, oldVal, newVal) -> {
            final boolean isValid = isAmountValid(newVal);
            isAmountValid.set(isValid);
            amountErrorLabel.setVisible(!isValid);
        });

        commercialNameField.textProperty().addListener((obs, oldVal, newVal) -> {
            final boolean isValid = isCommercialNameValid(newVal);
            isCommercialNameValid.set(isValid);
            commercialNameErrorLabel.setVisible(!isValid);
        });

        conceptField.textProperty().addListener((obs, oldVal, newVal) -> {
            final boolean isValid = isConceptValid(newVal);
            isConceptValid.set(isValid);
            conceptErrorLabel.setVisible(!isValid);
        });
    }

    private boolean isAmountValid(final String value) {
        if (value == null || value.trim().isEmpty()) {
            return false;
        }
        if (!AMOUNT_PATTERN.matcher(value).matches()) {
            return false;
        }
        try {
            return new BigDecimal(value).compareTo(BigDecimal.ZERO) > 0;
        } catch (final NumberFormatException e) {
            return false;
        }
    }

    private boolean isCommercialNameValid(final String value) {
        return value != null && !value.trim().isEmpty() && value.length() <= MAX_COMMERCIAL_NAME_LENGTH;
    }

    private boolean isConceptValid(final String value) {
        return value != null && !value.trim().isEmpty() && value.length() <= MAX_CONCEPT_LENGTH;
    }

    /**
     * Gets the transaction details.
     * @return The transaction details.
     */
    public Transaction getTransactionDetails() {
        final Transaction transaction = new Transaction();
        transaction.setId(UUID.randomUUID());
        transaction.setCardId(selectedCardId);
        transaction.setAmount(new BigDecimal(amountField.getText()));
        transaction.setCommercialName(commercialNameField.getText());
        transaction.setConcept(conceptField.getText());
        transaction.setTimestamp(LocalDateTime.now());
        transaction.setType("COMPRA");
        transaction.setStatus("APROBADA");
        return transaction;
    }
}
