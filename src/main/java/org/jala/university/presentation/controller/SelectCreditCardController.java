package org.jala.university.presentation.controller;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import org.jala.university.application.service.CardService;
import org.jala.university.domain.entity.Card;
import org.jala.university.presentation.AlertService;
import org.jala.university.presentation.viewmodel.CardViewModel;

public final class SelectCreditCardController {

    private static final int LAST_FOUR_DIGITS = 4;

    @FXML
    private ComboBox<CardViewModel> cardComboBox;
    @FXML
    private Label messageLabel;

    private final CardService cardService;
    private final AlertService alertService;
    private List<Card> activeCards;

    public SelectCreditCardController(final CardService cardService,
                                      final AlertService alertService) {
        this.cardService = cardService;
        this.alertService = alertService;
    }

    @FXML
    public void initialize() {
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

    private UUID getCurrentUserId() {
        return UUID.fromString("a1b2c3d4-e5f6-7890-1234-567890abcdef");
    }
}
