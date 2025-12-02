package org.jala.university.presentation.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.regex.Pattern;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import org.jala.university.application.service.CardService;
import org.jala.university.application.service.SessionService; // Import SessionService
import org.jala.university.domain.entity.Card;
import org.jala.university.domain.entity.Transaction;
import org.jala.university.domain.enums.TransactionStatus;
import org.jala.university.domain.enums.TransactionType;
import org.jala.university.presentation.AlertService;
import org.jala.university.presentation.util.SceneSwitcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;

/**
 * Controller for the purchase form view.
 */
@Controller
public final class PurchaseFormController {
    private static final Logger LOGGER = LoggerFactory.getLogger(PurchaseFormController.class);
    private static final Pattern AMOUNT_PATTERN = Pattern.compile("^\\d+(\\.\\d{1,2})?$");
    private static final int MAX_COMMERCIAL_NAME_LENGTH = 100;
    private static final int MAX_CONCEPT_LENGTH = 200;
    private static final int LAST_FOUR_DIGITS = 4;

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
    @FXML
    private Label selectedCardLabel;
    @FXML
    private Label cardTypeLabel;

    private final BooleanProperty isAmountValid = new SimpleBooleanProperty(false);
    private final BooleanProperty isCommercialNameValid = new SimpleBooleanProperty(false);
    private final BooleanProperty isConceptValid = new SimpleBooleanProperty(false);

    private Card selectedCard;
    private final CardService cardService;
    private final AlertService alertService;
    private final SceneSwitcher sceneSwitcher;
    private final SessionService sessionService; // Injected SessionService

    /**
     * Constructs a PurchaseFormController with necessary dependencies.
     *
     * @param cardService   The service for card-related operations.
     * @param alertService  The service for displaying alerts.
     * @param sceneSwitcher The utility for switching scenes.
     * @param sessionService The service for managing user sessions.
     */
    public PurchaseFormController(CardService cardService, AlertService alertService,
                                  SceneSwitcher sceneSwitcher, SessionService sessionService) {
        this.cardService = cardService;
        this.alertService = alertService;
        this.sceneSwitcher = sceneSwitcher;
        this.sessionService = sessionService; // Assign SessionService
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

    /**
     * Initializes the controller with the selected card data.
     * @param card The selected card for the purchase.
     */
    public void initData(Card card) {
        this.selectedCard = card;
        if (selectedCard != null) {
            selectedCardLabel.setText(maskCardNumber(selectedCard.getCardNumber()));
            cardTypeLabel.setText(selectedCard.getCardType().name());
        }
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
     * Handles the action to continue with the purchase.
     * @param event The ActionEvent that triggered this method.
     */
    @FXML
    private void handleContinue(ActionEvent event) {
        if (!isAmountValid.get() || !isCommercialNameValid.get() || !isConceptValid.get()) {
            alertService.showWarning("Formulario Incompleto", "Por favor, complete todos los campos correctamente.");
            return;
        }
        if (selectedCard == null) {
            alertService.showError("Error de Tarjeta", "No se ha seleccionado ninguna tarjeta.");
            return;
        }

        try {
            Transaction transaction = new Transaction();
            transaction.setId(UUID.randomUUID());
            transaction.setCardId(selectedCard.getId());
            transaction.setUserId(sessionService.getCurrentUserId()); // Set the userId from the session
            transaction.setAmount(new BigDecimal(amountField.getText()));
            transaction.setCommercialName(commercialNameField.getText());
            transaction.setConcept(conceptField.getText());
            transaction.setTimestamp(LocalDateTime.now());
            transaction.setType(TransactionType.COMPRA.name());
            transaction.setStatus(TransactionStatus.PENDIENTE.name()); // Initial status
            transaction.setCardNumber(selectedCard.getCardNumber()); // Set card number for confirmation view

            // Process the purchase using CardService
            Transaction processedTransaction = cardService.processPurchase(transaction);

            // Navigate to purchase confirmation
            sceneSwitcher.switchScene(
                    (javafx.scene.Node) event.getSource(),
                    "/purchase_confirmation.fxml",
                    "Confirmación de Compra",
                    (PurchaseConfirmationController controller)
                            -> controller.initData(processedTransaction, selectedCard)
            );

        } catch (Exception e) {
            LOGGER.error("Error processing purchase: {}", e.getMessage(), e);
            alertService.showError("Error de Compra", "No se pudo procesar la compra: " + e.getMessage());
        }
    }

    private String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < LAST_FOUR_DIGITS) {
            return cardNumber;
        }
        return "**** **** **** " + cardNumber.substring(cardNumber.length() - LAST_FOUR_DIGITS);
    }
}
