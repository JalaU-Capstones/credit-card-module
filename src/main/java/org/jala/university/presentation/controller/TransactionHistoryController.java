package org.jala.university.presentation.controller;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;
import org.jala.university.application.dto.TransactionRecordDTO;
import org.jala.university.application.service.CardService;
import org.jala.university.application.service.TransactionHistoryService;
import org.jala.university.domain.entity.Card;
import org.jala.university.presentation.util.SceneSwitcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.Year;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Controller for the transaction history view.
 * This class manages the display and filtering of a user's transaction records.
 */
@Controller
public final class TransactionHistoryController {

    private static final Logger LOGGER = LoggerFactory.getLogger(TransactionHistoryController.class);
    private static final int FALLBACK_ACTIVATION_YEARS_AGO = 5;
    private static final int LAST_MONTH_OF_YEAR = 12;
    private static final int VISIBLE_CARD_DIGITS = 4;

    @FXML private ComboBox<Card> cardSelectorComboBox;
    @FXML private ComboBox<Month> monthSelectorComboBox;
    @FXML private ComboBox<Integer> yearSelectorComboBox;
    @FXML private Button consultButton;
    @FXML private TableView<TransactionRecordDTO> transactionsTableView;
    @FXML private TableColumn<TransactionRecordDTO, String> dateColumn;
    @FXML private TableColumn<TransactionRecordDTO, String> sourceNameColumn;
    @FXML private TableColumn<TransactionRecordDTO, String> typeColumn;
    @FXML private TableColumn<TransactionRecordDTO, String> amountColumn;
    @FXML private TableColumn<TransactionRecordDTO, String> stateColumn;
    @FXML private TableColumn<TransactionRecordDTO, String> balanceColumn;
    @FXML private Button backButton;

    private final TransactionHistoryService transactionHistoryService;
    private final CardService cardService;
    private final SceneSwitcher sceneSwitcher;
    private UUID currentUserId; // Field to store the user ID

    /**
     * Constructs a TransactionHistoryController with necessary dependencies.
     *
     * @param transactionHistoryService The service for retrieving transaction history.
     * @param cardService               The service for card-related operations.
     * @param sceneSwitcher             The utility for switching scenes.
     */
    public TransactionHistoryController(
            TransactionHistoryService transactionHistoryService,
            CardService cardService,
            SceneSwitcher sceneSwitcher) {
        this.transactionHistoryService = transactionHistoryService;
        this.cardService = cardService;
        this.sceneSwitcher = sceneSwitcher;
    }

    /**
     * Initializes the controller. This method is called by JavaFX after the FXML file has been loaded.
     */
    @FXML
    public void initialize() {
        setupTableColumns();
        transactionsTableView.setPlaceholder(new Label("No se realizaron transacciones en este mes."));
        addDoubleClickEventHandler(); // Add double-click handler
        // Card selector setup is now called after initData
    }

    /**
     * Initializes the controller with the current user's ID.
     * This method should be called by the SceneSwitcher when navigating to this view.
     *
     * @param userId The UUID of the currently logged-in user.
     */
    public void initData(UUID userId) {
        this.currentUserId = userId;
        setupCardSelector(); // Setup card selector once userId is available
    }

    /**
     * Sets up the table columns with their respective property value factories.
     */
    private void setupTableColumns() {
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("formattedDate"));
        sourceNameColumn.setCellValueFactory(new PropertyValueFactory<>("sourceName"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        amountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        stateColumn.setCellValueFactory(new PropertyValueFactory<>("state"));
        balanceColumn.setCellValueFactory(new PropertyValueFactory<>("resultingBalance"));
    }

    /**
     * Sets up the card selector combo box with the user's cards.
     */
    private void setupCardSelector() {
        if (currentUserId == null) {
            LOGGER.error("Error: currentUserId is null in setupCardSelector. Cannot load cards.");
            return;
        }

        Optional<Card> userCardOptional = cardService.findByUserId(currentUserId);
        List<Card> userCards = userCardOptional.map(Collections::singletonList).orElse(Collections.emptyList());

        cardSelectorComboBox.setItems(FXCollections.observableArrayList(userCards));

        cardSelectorComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Card card) {
                if (card == null) {
                    return null;
                }
                return String.format("%s (%s)", getMaskedCardNumber(card.getCardNumber()),
                        card.getCardType().toString());
            }

            @Override
            public Card fromString(String string) {
                return null; // Not needed for this use case
            }
        });

        cardSelectorComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                updateDateSelectors(newVal);
            }
        });

        if (!userCards.isEmpty()) {
            cardSelectorComboBox.getSelectionModel().selectFirst();
        }
    }

    /**
     * Updates the year and month selectors based on the selected card's activation date.
     *
     * @param selectedCard The currently selected card.
     */
    private void updateDateSelectors(Card selectedCard) {
        final LocalDateTime finalActivationDate;
        LocalDateTime activationDate = selectedCard.getCreatedAt();
        if (activationDate == null) {
            finalActivationDate = LocalDateTime.now().minusYears(FALLBACK_ACTIVATION_YEARS_AGO);
        } else {
            finalActivationDate = activationDate;
        }

        int activationYear = finalActivationDate.getYear();
        int currentYear = Year.now().getValue();

        List<Integer> validYears = IntStream.rangeClosed(activationYear, currentYear)
                .boxed()
                .sorted(Collections.reverseOrder())
                .collect(Collectors.toList());
        yearSelectorComboBox.setItems(FXCollections.observableArrayList(validYears));
        yearSelectorComboBox.getSelectionModel().selectFirst();

        yearSelectorComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldYear, newYear) -> {
            if (newYear != null) {
                updateMonthSelector(newYear, finalActivationDate);
            }
        });
        updateMonthSelector(yearSelectorComboBox.getSelectionModel().getSelectedItem(), finalActivationDate);
    }

    /**
     * Updates the month selector based on the selected year and card activation date.
     *
     * @param selectedYear   The currently selected year.
     * @param activationDate The activation date of the card.
     */
    private void updateMonthSelector(Integer selectedYear, LocalDateTime activationDate) {
        if (selectedYear == null) {
            monthSelectorComboBox.setItems(FXCollections.emptyObservableList());
            return;
        }

        int startMonth = (selectedYear == activationDate.getYear()) ? activationDate.getMonthValue() : 1;
        int endMonth = (selectedYear == Year.now().getValue()) ? LocalDate.now().getMonthValue() : LAST_MONTH_OF_YEAR;

        List<Month> validMonths = IntStream.rangeClosed(startMonth, endMonth)
                .mapToObj(Month::of)
                .collect(Collectors.toList());
        monthSelectorComboBox.setItems(FXCollections.observableArrayList(validMonths));
        monthSelectorComboBox.getSelectionModel().selectFirst();
    }

    /**
     * Handles the action to consult transaction history based on selected filters.
     *
     * @param event The ActionEvent that triggered this method.
     */
    @FXML
    void handleConsult(ActionEvent event) {
        Card selectedCard = cardSelectorComboBox.getSelectionModel().getSelectedItem();
        Month selectedMonth = monthSelectorComboBox.getSelectionModel().getSelectedItem();
        Integer selectedYear = yearSelectorComboBox.getSelectionModel().getSelectedItem();

        if (selectedCard == null || selectedMonth == null || selectedYear == null) {
            showError("Selección Incompleta", "Por favor, seleccione una tarjeta, mes y año.");
            return;
        }

        try {
            List<TransactionRecordDTO> transactions = transactionHistoryService.getMonthlyTransactionHistory(
                    selectedCard.getCardNumber(),
                    selectedYear,
                    selectedMonth.getValue()
            );
            transactionsTableView.setItems(FXCollections.observableArrayList(transactions));
        } catch (Exception e) {
            showError("Error de Consulta", "Ocurrió un error al consultar el historial: " + e.getMessage());
            LOGGER.error("Error consulting transaction history: {}", e.getMessage(), e);
        }
    }

    /**
     * Adds a double-click event handler to the transactions table view.
     * When a row is double-clicked, it opens the receipt view for the selected transaction.
     */
    private void addDoubleClickEventHandler() {
        transactionsTableView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && transactionsTableView.getSelectionModel().getSelectedItem() != null) {
                TransactionRecordDTO selectedTransaction = transactionsTableView.getSelectionModel().getSelectedItem();
                try {
                    sceneSwitcher.openModalAndRunCallback(
                            transactionsTableView, // Pass the Node directly
                            "/receipt-view.fxml",
                            "Comprobante de Transacción",
                            (ReceiptViewController controller) -> controller.initData(selectedTransaction),
                            null
                    );
                } catch (IOException e) {
                    LOGGER.error("Failed to open receipt view: {}", e.getMessage(), e);
                    showError("Error de Vista", "No se pudo abrir la vista del comprobante.");
                }
            }
        });
    }

    /**
     * Handles the action to navigate back to the main view.
     *
     * @param event The ActionEvent that triggered this method.
     */
    @FXML
    void handleBack(ActionEvent event) {
        try {
            sceneSwitcher.switchScene(backButton, "/main-view.fxml", "Menú Principal");
        } catch (Exception e) {
            showError("Error de Navegación", "No se pudo volver a la pantalla principal.");
            LOGGER.error("Error navigating back to main view: {}", e.getMessage(), e);
        }
    }

    /**
     * Masks the card number, showing only the last 4 digits.
     *
     * @param cardNumber The full card number.
     * @return The masked card number.
     */
    private String getMaskedCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() <= VISIBLE_CARD_DIGITS) {
            return cardNumber;
        }
        return "************" + cardNumber.substring(cardNumber.length() - VISIBLE_CARD_DIGITS);
    }

    /**
     * Displays an error alert dialog.
     *
     * @param title   The title of the alert.
     * @param content The content message of the alert.
     */
    private void showError(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
