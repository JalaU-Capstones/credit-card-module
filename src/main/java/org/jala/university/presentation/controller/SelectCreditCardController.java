package org.jala.university.presentation.controller;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import javafx.event.ActionEvent; // Import ActionEvent
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import org.jala.university.application.service.CardService;
import org.jala.university.application.service.SessionService; // Import SessionService
import org.jala.university.domain.entity.Card;
import org.jala.university.presentation.AlertService;
import org.jala.university.presentation.viewmodel.CardViewModel;
import org.jala.university.presentation.util.SceneSwitcher; // Import SceneSwitcher
import org.springframework.stereotype.Controller;

@Controller
public final class SelectCreditCardController {

    private static final int LAST_FOUR_DIGITS = 4;

    @FXML
    private ComboBox<CardViewModel> cardComboBox;
    @FXML
    private Label messageLabel;

    private final CardService cardService;
    private final AlertService alertService;
    private final SessionService sessionService; // Injected SessionService
    private final SceneSwitcher sceneSwitcher; // Injected SceneSwitcher
    private List<Card> activeCards;

    public SelectCreditCardController(final CardService cardService,
                                      final AlertService alertService,
                                      final SessionService sessionService, // Added SessionService
                                      final SceneSwitcher sceneSwitcher) { // Added SceneSwitcher
        this.cardService = cardService;
        this.alertService = alertService;
        this.sessionService = sessionService; // Assigned
        this.sceneSwitcher = sceneSwitcher; // Assigned
    }

    @FXML
    public void initialize() {
        UUID currentUserId = sessionService.getCurrentUserId();
        if (currentUserId != null) {
            loadActiveCards(currentUserId);
        } else {
            alertService.showError("Error de Sesión", "No se pudo identificar al usuario.");
            // Optionally redirect to login
        }
    }

    public void loadActiveCards(final UUID userId) {
        activeCards = cardService.getActiveCardsByUser(userId);

        if (activeCards.isEmpty()) {
            alertService.showWarning("Sin Tarjetas Activas", "No tiene tarjetas activas.");
            cardComboBox.setVisible(false);
            if (messageLabel != null) {
                messageLabel.setText("No tienes tarjetas activas para realizar compras");
                messageLabel.setVisible(true);
            }
        } else {
            final List<CardViewModel> viewModels = activeCards.stream()
                    .map(CardViewModel::new)
                    .collect(Collectors.toList());
            cardComboBox.getItems().setAll(viewModels);
            cardComboBox.setVisible(true);
            if (messageLabel != null) {
                messageLabel.setVisible(false);
            }
        }
    }

    public Card getSelectedCard() {
        final CardViewModel selectedViewModel = cardComboBox.getSelectionModel()
                .getSelectedItem();
        if (selectedViewModel != null) {
            return activeCards.stream()
                    .filter(card -> card.getId().equals(selectedViewModel.getId()))
                    .findFirst()
                    .orElse(null);
        }
        return null;
    }

    /**
     * Handles the action to continue with the purchase after selecting a card.
     *
     * @param event The ActionEvent that triggered this method.
     * @throws IOException if the FXML file for the purchase form cannot be loaded.
     */
    @FXML
    private void handleContinue(ActionEvent event) throws IOException {
        Card selectedCard = getSelectedCard();
        if (selectedCard == null) {
            alertService.showWarning("Selección Requerida", "Por favor, seleccione una tarjeta para continuar.");
            return;
        }

        sceneSwitcher.switchScene(
                (javafx.scene.Node) event.getSource(),
                "/purchase_form.fxml",
                "Formulario de Compra",
                (PurchaseFormController controller) -> controller.initData(selectedCard)
        );
    }

    public String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < LAST_FOUR_DIGITS) {
            return cardNumber;
        }
        return "**** **** **** " + cardNumber.substring(cardNumber.length() - LAST_FOUR_DIGITS);
    }

    public List<String> getCardViewModels() {
        return cardComboBox.getItems().stream()
                .map(CardViewModel::toString)
                .collect(Collectors.toList());
    }

    // Removed getCurrentUserId as SessionService is now injected
}
