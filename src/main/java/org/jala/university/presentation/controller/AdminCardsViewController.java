package org.jala.university.presentation.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.jala.university.application.service.CardService;
import org.jala.university.domain.entity.Card;
import org.jala.university.domain.enums.CardType;
import org.jala.university.presentation.util.SceneSwitcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Controller for the administrator view to manage all cards in the system.
 * Displays a table with all credit and debit cards from all users.
 *
 * @author Your Name
 * @version 1.0
 */
@Component
public class AdminCardsViewController {

    private static final Logger LOGGER = LoggerFactory.getLogger(AdminCardsViewController.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML private TableView<Card> cardsTable;
    @FXML private TableColumn<Card, String> cardNumberColumn;
    @FXML private TableColumn<Card, String> cardholderColumn;
    @FXML private TableColumn<Card, CardType> typeColumn;
    @FXML private TableColumn<Card, String> statusColumn;
    @FXML private TableColumn<Card, LocalDateTime> createdAtColumn;
    @FXML private TableColumn<Card, LocalDate> expirationColumn;
    @FXML private Button backButton;
    @FXML private Button refreshButton;

    private final CardService cardService;
    private final SceneSwitcher sceneSwitcher;

    /**
     * Constructor with dependency injection.
     *
     * @param cardService the card service
     * @param sceneSwitcher the scene switcher utility
     */
    @Autowired
    public AdminCardsViewController(CardService cardService, SceneSwitcher sceneSwitcher) {
        this.cardService = cardService;
        this.sceneSwitcher = sceneSwitcher;
    }

    /**
     * Initializes the controller after FXML loading.
     * Sets up the table columns and loads all cards.
     */
    @FXML
    public void initialize() {
        LOGGER.info("Initializing AdminCardsViewController");
        setupTableColumns();
        loadAllCards();
    }

    /**
     * Sets up the table columns with cell value factories and formatters.
     */
    private void setupTableColumns() {
        cardNumberColumn.setCellValueFactory(new PropertyValueFactory<>("cardNumber"));
        cardholderColumn.setCellValueFactory(new PropertyValueFactory<>("cardholderName"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Format creation date
        createdAtColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        createdAtColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.format(DATETIME_FORMATTER));
                }
            }
        });

        // Format expiration date
        expirationColumn.setCellValueFactory(new PropertyValueFactory<>("expirationDate"));
        expirationColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.format(DATE_FORMATTER));
                }
            }
        });
    }

    /**
     * Loads all cards from the database and displays them in the table.
     */
    private void loadAllCards() {
        try {
            LOGGER.info("Loading all cards from database");
            List<Card> cards = cardService.getAllCards();

            if (cards == null || cards.isEmpty()) {
                LOGGER.info("No cards found in the system");
                showAlert(Alert.AlertType.INFORMATION,
                    "Sin Tarjetas",
                    "No hay tarjetas registradas en el sistema");
                cardsTable.setItems(FXCollections.observableArrayList());
                return;
            }

            ObservableList<Card> cardsList = FXCollections.observableArrayList(cards);
            cardsTable.setItems(cardsList);

            LOGGER.info("Loaded {} cards successfully", cards.size());

        } catch (Exception e) {
            LOGGER.error("Error loading cards", e);
            showAlert(Alert.AlertType.ERROR,
                "Error",
                "No se pudieron cargar las tarjetas: " + e.getMessage());
        }
    }

    /**
     * Handles the refresh button action.
     * Reloads all cards from the database.
     *
     * @param event the action event
     */
    @FXML
    private void handleRefresh(ActionEvent event) {
        LOGGER.info("Refreshing cards list");
        loadAllCards();
    }

    /**
     * Handles the back button action.
     * Navigates back to the main dashboard.
     *
     * @param event the action event
     */
    @FXML
    private void handleBack(ActionEvent event) {
        try {
            LOGGER.info("Navigating back to dashboard");
            sceneSwitcher.switchScene(event, "/main-view.fxml", "Dashboard");
        } catch (Exception e) {
            LOGGER.error("Error navigating back to dashboard", e);
            showAlert(Alert.AlertType.ERROR, "Error", "No se pudo volver al dashboard");
        }
    }

    /**
     * Displays an alert dialog to the user.
     *
     * @param alertType the type of alert
     * @param title the alert title
     * @param message the alert message
     */
    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
