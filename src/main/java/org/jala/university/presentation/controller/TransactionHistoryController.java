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
import org.jala.university.presentation.util.CurrentUser;
import org.jala.university.presentation.util.SceneSwitcher;
import org.springframework.stereotype.Controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.Year;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Controller
public final class TransactionHistoryController {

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
    private final CurrentUser currentUser;
    private final SceneSwitcher sceneSwitcher;

    public TransactionHistoryController(
            TransactionHistoryService transactionHistoryService,
            CardService cardService,
            CurrentUser currentUser,
            SceneSwitcher sceneSwitcher) {
        this.transactionHistoryService = transactionHistoryService;
        this.cardService = cardService;
        this.currentUser = currentUser;
        this.sceneSwitcher = sceneSwitcher;
    }

    @FXML
    public void initialize() {
        setupTableColumns();
        setupCardSelector();
    }

    private void setupTableColumns() {
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("formattedDate"));
        sourceNameColumn.setCellValueFactory(new PropertyValueFactory<>("sourceName"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        amountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        stateColumn.setCellValueFactory(new PropertyValueFactory<>("state"));
        balanceColumn.setCellValueFactory(new PropertyValueFactory<>("resultingBalance"));
        transactionsTableView.setPlaceholder(new Label("No se realizaron transacciones en este mes."));
    }

    private void setupCardSelector() {
        UUID userId = currentUser.getUserId();
        // Corrected: Assuming the service returns a single Card or null
        Card userCard = cardService.getCardByUserId(userId);
        List<Card> userCards = (userCard != null) ? List.of(userCard) : Collections.emptyList();

        cardSelectorComboBox.setItems(FXCollections.observableArrayList(userCards));

        cardSelectorComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Card card) {
                if (card == null) {
                    return null;
                }
                // Corrected method calls
                return String.format("%s (%s)", getMaskedCardNumber(card.getCardNumber()),
                        card.getCardType().toString());
            }

            @Override
            public Card fromString(String string) {
                return null;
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

    private void updateDateSelectors(Card selectedCard) {
        // Corrected: Use a final variable for the lambda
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
                // Use the final variable inside the lambda
                updateMonthSelector(newYear, finalActivationDate);
            }
        });
        updateMonthSelector(yearSelectorComboBox.getSelectionModel().getSelectedItem(), finalActivationDate);
    }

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
        }
    }

    @FXML
    void handleBack(ActionEvent event) {
        try {
            sceneSwitcher.switchScene(backButton, "main-view.fxml", "Menú Principal");
        } catch (Exception e) {
            showError("Error de Navegación", "No se pudo volver a la pantalla principal.");
        }
    }

    /**
     * Maska el número de tarjeta, mostrando solo los últimos 4 dígitos.
     *
     * @param cardNumber El número de tarjeta completo.
     * @return El número de tarjeta enmascarado.
     */
    private String getMaskedCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() <= VISIBLE_CARD_DIGITS) {
            return cardNumber;
        }
        return "************" + cardNumber.substring(cardNumber.length() - VISIBLE_CARD_DIGITS);
    }

    private void showError(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
