package org.jala.university.presentation.controller;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import org.jala.university.application.service.CardService;
import org.jala.university.application.service.UserService;
import org.jala.university.application.dto.UserDto;
import org.jala.university.domain.entity.Card;
import org.jala.university.presentation.util.SceneSwitcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Controller for the "See Card" view, displaying details of a user's card.
 */
@Component
public final class SeeCardController {

    private static final Logger LOGGER = LoggerFactory.getLogger(SeeCardController.class);
    private static final int LAST_FOUR_DIGITS = 4;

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
    private final UserService userService;
    private final SceneSwitcher sceneSwitcher;

    /**
     * Constructs a SeeCardController with necessary dependencies.
     *
     * @param cardService   The service for card-related operations.
     * @param userService   The service for user-related operations.
     * @param sceneSwitcher The utility for switching scenes.
     */
    @Autowired
    public SeeCardController(CardService cardService, UserService userService, SceneSwitcher sceneSwitcher) {
        this.cardService = cardService;
        this.userService = userService;
        this.sceneSwitcher = sceneSwitcher;
    }

    /**
     * Initializes the controller. This method is called by JavaFX after the FXML file has been loaded.
     */
    @FXML
    public void initialize() {
        // The card details will be loaded by a public method after initialization.
    }

    /**
     * Loads and displays the details of a user's card.
     *
     * @param userId The UUID of the user whose card details are to be displayed.
     */
    public void loadCardDetails(UUID userId) {
        if (userId == null) {
            LOGGER.warn("Attempted to load card details with a null user ID.");
            showAlert(Alert.AlertType.ERROR, "Error", "No se pudo cargar la tarjeta: ID de usuario nulo.");
            return;
        }

        try {
            Optional<Card> cardOptional = cardService.findByUserId(userId);
            if (cardOptional.isPresent()) {
                Card card = cardOptional.get();
                lblCardType.setText(card.getCardType().toString());
                lblCardNumber.setText(maskCardNumber(card.getCardNumber()));
                lblExpirationDate.setText(card.getExpirationDate().toString());

                // Fetch user details to display cardholder name
                UserDto user = userService.getUserById(userId); // Correctly typed as UserDto
                if (user != null) {
                    lblCardHolder.setText(String.format("%s %s", user.getFirstName(), user.getLastName()));
                } else {
                    lblCardHolder.setText("Desconocido");
                    LOGGER.warn("User details not found for cardholder with ID: {}", userId);
                }
                lblCardStatus.setText(card.getStatus().toString());
            } else {
                LOGGER.warn("No card found for user ID: {}", userId);
                showAlert(Alert.AlertType.INFORMATION, "Sin Tarjeta",
                        "No se encontró ninguna tarjeta para este usuario.");
                clearCardDetails();
            }
        } catch (Exception e) {
            LOGGER.error("Error loading card details for user ID {}: {}", userId, e.getMessage(), e);
            showAlert(Alert.AlertType.ERROR, "Error", "Ocurrió un error al cargar los detalles de la tarjeta.");
            clearCardDetails();
        }
    }

    /**
     * Masks the card number, showing only the last four digits.
     *
     * @param cardNumber The full card number string.
     * @return The masked card number string.
     */
    private String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < LAST_FOUR_DIGITS) {
            return cardNumber;
        }
        return "**** **** **** " + cardNumber.substring(cardNumber.length() - LAST_FOUR_DIGITS);
    }

    /**
     * Clears all displayed card details in the view.
     */
    private void clearCardDetails() {
        lblCardType.setText("");
        lblCardNumber.setText("");
        lblExpirationDate.setText("");
        lblCardHolder.setText("");
        lblCardStatus.setText("");
    }

    /**
     * Handles the action to return to the main menu.
     */
    @FXML
    private void onReturnToMainMenu() {
        try {
            Stage stage = (Stage) lblCardStatus.getScene().getWindow();
            sceneSwitcher.switchScene(stage, "/main-view.fxml", "Menú Principal");
        } catch (IOException e) {
            LOGGER.error("Failed to switch to main menu view: {}", e.getMessage(), e);
            showAlert(Alert.AlertType.ERROR, "Error de Navegación", "No se pudo volver al menú principal.");
        }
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
