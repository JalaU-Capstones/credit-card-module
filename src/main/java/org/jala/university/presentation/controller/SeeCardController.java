package org.jala.university.presentation.controller;

import java.io.IOException;
import java.util.UUID;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import org.jala.university.application.service.CardService;
import org.jala.university.domain.entity.Card;
import org.jala.university.presentation.util.SceneSwitcher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public final class SeeCardController {

    @FXML
    private Label lblCardType;
    @FXML
    private Label lblCardNumber;
    @FXML
    private Label lblExpirationDate;
    @FXML
    private Label lblCardHolder;
    @FXML
    private Label lblCardStatus;

    private final CardService cardService;
    private final SceneSwitcher sceneSwitcher;

    @Autowired
    public SeeCardController(CardService cardService, SceneSwitcher sceneSwitcher) {
        this.cardService = cardService;
        this.sceneSwitcher = sceneSwitcher;
    }

    @FXML
    public void initialize() {
        // The card details will be loaded by a public method
    }

    public void loadCardDetails(UUID userId) {
        try {
            Card card = cardService.getCardByUserId(userId);
            if (card != null) {
                lblCardType.setText(card.getType().toString());
                lblCardNumber.setText(card.getMaskedCardNumber());
                lblExpirationDate.setText(card.getExpirationDate().toString());
                lblCardHolder.setText(card.getCardHolderName());
                lblCardStatus.setText(card.getStatus());
            }
        } catch (Exception e) {
            // Handle exception
        }
    }

    @FXML
    private void onReturnToMainMenu() {
        try {
            Stage stage = (Stage) lblCardStatus.getScene().getWindow();
            sceneSwitcher.switchScene(stage, "/main-view.fxml", "Main Menu");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
