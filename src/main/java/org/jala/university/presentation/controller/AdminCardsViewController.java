package org.jala.university.presentation.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.jala.university.application.dto.CardDisplayDto;
import org.jala.university.application.service.CardService;
import org.jala.university.application.service.SessionService; // Import SessionService
import org.jala.university.application.service.UserService;
import org.jala.university.application.dto.UserDto;
import org.jala.university.domain.entity.Card;
import org.jala.university.domain.enums.CardStatus;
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
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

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

    @FXML private TableView<CardDisplayDto> cardsTable;
    @FXML private TableColumn<CardDisplayDto, String> cardNumberColumn;
    @FXML private TableColumn<CardDisplayDto, String> cardholderColumn;
    @FXML private TableColumn<CardDisplayDto, CardType> typeColumn;
    @FXML private TableColumn<CardDisplayDto, String> statusColumn;
    @FXML private TableColumn<CardDisplayDto, LocalDateTime> createdAtColumn;
    @FXML private TableColumn<CardDisplayDto, LocalDate> expirationColumn;
    @FXML private TableColumn<CardDisplayDto, Void> actionsColumn;
    @FXML private Button backButton;
    @FXML private Button refreshButton;

    private final CardService cardService;
    private final UserService userService;
    private final SceneSwitcher sceneSwitcher;
    private final SessionService sessionService; // Injected SessionService

    /**
     * Constructor with dependency injection.
     *
     * @param cardService the card service
     * @param userService the user service
     * @param sceneSwitcher the scene switcher utility
     * @param sessionService the session service
     */
    @Autowired
    public AdminCardsViewController(CardService cardService, UserService userService,
                                    SceneSwitcher sceneSwitcher, SessionService sessionService) {
        this.cardService = cardService;
        this.userService = userService;
        this.sceneSwitcher = sceneSwitcher;
        this.sessionService = sessionService; // Assigned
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
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("cardType"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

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

        actionsColumn.setCellFactory(param -> new TableCell<>() {
            final Button actionButton = new Button();

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                    setText(null);
                } else {
                    CardDisplayDto card = getTableView().getItems().get(getIndex());
                    actionButton.setDisable(false); // Enable by default, disable if logic dictates

                    if (card.getStatus() == CardStatus.PENDING_ACTIVATION) {
                        actionButton.setText("Activar");
                        actionButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
                        actionButton.setOnAction(event -> handleActivateCard(card));
                    } else if (card.getStatus() == CardStatus.ACTIVE) {
                        actionButton.setText("Bloquear");
                        actionButton.setStyle("-fx-background-color: #FFC107; -fx-text-fill: black;");
                        actionButton.setOnAction(event -> handleBlockCard(card));
                    } else if (card.getStatus() == CardStatus.BLOCKED) {
                        actionButton.setText("Eliminar");
                        actionButton.setStyle("-fx-background-color: #F44336; -fx-text-fill: white;");
                        actionButton.setOnAction(event -> handleDeleteCard(card));
                    } else {
                        actionButton.setText("N/A");
                        actionButton.setDisable(true);
                    }
                    setGraphic(actionButton);
                    setText(null);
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

            List<CardDisplayDto> cardDisplayList = cards.stream().map(card -> {
                String cardholderName = "Unknown";
                try {
                    UserDto userDto = userService.getUserById(card.getUserId());
                    if (userDto != null) {
                        cardholderName = userDto.getFirstName() + " " + userDto.getLastName();
                    }
                } catch (Exception e) {
                    LOGGER.warn("Could not retrieve user details for userId: {}. Error: {}",
                            card.getUserId(), e.getMessage());
                }

                CardDisplayDto dto = new CardDisplayDto();
                dto.setId(card.getId());
                dto.setCardNumber(card.getCardNumber());
                dto.setCardholderName(cardholderName);
                dto.setCardType(card.getCardType());
                dto.setStatus(card.getStatus());
                dto.setExpirationDate(card.getExpirationDate());
                dto.setUserId(card.getUserId());
                dto.setCvv(card.getCvv());
                dto.setPin(card.getPin());
                dto.setCreditLimit(card.getCreditLimit());
                dto.setAvailableCredit(card.getAvailableCredit());
                dto.setCutoffDate(card.getCutoffDate());
                dto.setPaymentDueDate(card.getPaymentDueDate());
                dto.setInterestRate(card.getInterestRate());
                dto.setAssociatedAccountId(card.getAssociatedAccountId());
                dto.setDailyWithdrawalLimit(card.getDailyWithdrawalLimit());
                dto.setCurrentDailyWithdrawn(card.getCurrentDailyWithdrawn());
                dto.setCreatedAt(card.getCreatedAt());
                dto.setUpdatedAt(card.getUpdatedAt());
                return dto;
            }).collect(Collectors.toList());

            ObservableList<CardDisplayDto> cardsList = FXCollections.observableArrayList(cardDisplayList);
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
     * Handles the activation of a card.
     *
     * @param card The CardDisplayDto of the card to activate.
     */
    private void handleActivateCard(CardDisplayDto card) {
        try {
            UUID actingUserId = sessionService.getCurrentUserId();
            if (actingUserId == null) {
                showAlert(Alert.AlertType.ERROR, "Error de Sesión",
                    "No se pudo identificar al usuario administrador.");
                return;
            }
            cardService.updateCardStatus(card.getId(), CardStatus.ACTIVE, actingUserId);
            showAlert(Alert.AlertType.INFORMATION, "Éxito",
                    "Tarjeta " + card.getCardNumber() + " activada correctamente.");
            loadAllCards(); // Refresh the table
        } catch (Exception e) {
            LOGGER.error("Error activating card: {}", card.getId(), e);
            showAlert(Alert.AlertType.ERROR, "Error",
                    "No se pudo activar la tarjeta: " + e.getMessage());
        }
    }

    /**
     * Handles the blocking of a card.
     *
     * @param card The CardDisplayDto of the card to block.
     */
    private void handleBlockCard(CardDisplayDto card) {
        try {
            UUID actingUserId = sessionService.getCurrentUserId();
            if (actingUserId == null) {
                showAlert(Alert.AlertType.ERROR, "Error de Sesión",
                    "No se pudo identificar al usuario administrador.");
                return;
            }
            cardService.blockCard(card.getId(), actingUserId);
            showAlert(Alert.AlertType.INFORMATION, "Éxito",
                    "Tarjeta " + card.getCardNumber() + " bloqueada correctamente. "
                    + "Se ha enviado una notificación al usuario.");
            loadAllCards(); // Refresh the table
        } catch (Exception e) {
            LOGGER.error("Error blocking card: {}", card.getId(), e);
            showAlert(Alert.AlertType.ERROR, "Error",
                    "No se pudo bloquear la tarjeta: " + e.getMessage());
        }
    }

    /**
     * Handles the deletion of a card.
     *
     * @param card The CardDisplayDto of the card to delete.
     */
    private void handleDeleteCard(CardDisplayDto card) {
        Alert confirmationAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmationAlert.setTitle("Confirmar Eliminación");
        confirmationAlert.setHeaderText("¿Está seguro de que desea eliminar esta tarjeta?");
        confirmationAlert.setContentText("Esta acción es irreversible y enviará una notificación al usuario.");

        Optional<ButtonType> result = confirmationAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                UUID actingUserId = sessionService.getCurrentUserId();
                if (actingUserId == null) {
                    showAlert(Alert.AlertType.ERROR, "Error de Sesión",
                        "No se pudo identificar al usuario administrador.");
                    return;
                }
                cardService.deleteCard(card.getId(), actingUserId);
                showAlert(Alert.AlertType.INFORMATION, "Éxito",
                        "Tarjeta " + card.getCardNumber() + " eliminada correctamente. "
                        + "Se ha enviado una notificación al usuario.");
                loadAllCards(); // Refresh the table
            } catch (Exception e) {
                LOGGER.error("Error deleting card: {}", card.getId(), e);
                showAlert(Alert.AlertType.ERROR, "Error",
                        "No se pudo eliminar la tarjeta: " + e.getMessage());
            }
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
