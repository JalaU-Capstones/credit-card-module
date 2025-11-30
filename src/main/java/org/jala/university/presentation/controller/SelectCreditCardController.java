package org.jala.university.presentation.controller;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import org.jala.university.application.service.CreditCardService;
import org.jala.university.domain.entity.CreditCard;
import org.jala.university.presentation.AlertService; // Import AlertService
import org.jala.university.presentation.viewmodel.CreditCardViewModel;

/**
 * Controller for the credit card selection view.
 */
public final class SelectCreditCardController {

    private static final int LAST_FOUR_DIGITS = 4; // Constant for magic number 4

    @FXML
    private ComboBox<CreditCardViewModel> cardComboBox;
    @FXML
    private Label messageLabel; // Keep messageLabel for general messages, but use AlertService for warnings

    private final CreditCardService creditCardService;
    private final AlertService alertService; // Inject AlertService
    private List<CreditCard> activeCards;

    public SelectCreditCardController(final CreditCardService creditCardService,
                                      final AlertService alertService) { // Add AlertService to constructor
        this.creditCardService = creditCardService;
        this.alertService = alertService;
    }

    /**
     * Initializes the controller.
     */
    @FXML
    public void initialize() {
        // This method is typically called by JavaFX.
        // For testing, we'll use loadActiveCards directly.
    }

    // Method to be called by the test to load cards
    public void loadActiveCards(final UUID userId) {
        activeCards = creditCardService.getActiveCardsByUser(userId);

        if (activeCards.isEmpty()) {
            // Use AlertService for warning as per test expectation
            alertService.showWarning("Sin Tarjetas Activas", "No tiene tarjetas de crédito activas.");
            cardComboBox.setVisible(false);
            if (messageLabel != null) { // Ensure messageLabel exists before accessing
                messageLabel.setText("No tienes tarjetas de crédito activas para realizar compras");
                messageLabel.setVisible(true);
            }
        } else {
            final List<CreditCardViewModel> viewModels = activeCards.stream()
                    .map(CreditCardViewModel::new)
                    .collect(Collectors.toList());
            cardComboBox.getItems().setAll(viewModels);
            cardComboBox.setVisible(true);
            if (messageLabel != null) { // Ensure messageLabel exists before accessing
                messageLabel.setVisible(false);
            }
        }
    }

    /**
     * Gets the selected credit card.
     * @return The selected credit card.
     */
    public CreditCard getSelectedCard() {
        final CreditCardViewModel selectedViewModel = cardComboBox.getSelectionModel()
                .getSelectedItem();
        if (selectedViewModel != null) {
            return activeCards.stream()
                    .filter(card -> card.getId().equals(selectedViewModel.getId()))
                    .findFirst()
                    .orElse(null);
        }
        return null;
    }

    // Method to mask card number, assumed by test
    public String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < LAST_FOUR_DIGITS) {
            return cardNumber;
        }
        return "**** **** **** " + cardNumber.substring(cardNumber.length() - LAST_FOUR_DIGITS);
    }

    // Method to get card view models, assumed by test
    public List<String> getCardViewModels() {
        return cardComboBox.getItems().stream()
                .map(CreditCardViewModel::toString) // Assuming toString provides the masked number
                .collect(Collectors.toList());
    }

    private UUID getCurrentUserId() {
        // This method is likely for actual application flow, not directly for tests
        // For tests, the userId is passed to loadActiveCards
        return UUID.fromString("a1b2c3d4-e5f6-7890-1234-567890abcdef");
    }
}
