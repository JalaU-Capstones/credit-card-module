package org.jala.university.presentation.controller;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;
import org.jala.university.application.dto.TransactionRecordDTO;
import org.jala.university.application.service.TransactionHistoryService;
import org.jala.university.domain.entity.Card;
import org.jala.university.domain.enums.CardType;
import org.jala.university.presentation.util.SceneSwitcher;
import org.springframework.stereotype.Controller;

import java.time.LocalDate;
import java.time.Month;
import java.time.Year;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Controller
public final class TransactionHistoryController {

    private static final int DEFAULT_YEAR_RANGE_COUNT = 10;
    private static final int DEFAULT_EXPIRATION_YEARS_FUTURE = 3;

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
    private final SceneSwitcher sceneSwitcher;

    public TransactionHistoryController(
            TransactionHistoryService transactionHistoryService,
            SceneSwitcher sceneSwitcher) {
        this.transactionHistoryService = transactionHistoryService;
        this.sceneSwitcher = sceneSwitcher;
    }

    @FXML
    public void initialize() {
        setupTableColumns();
        setupCardSelector();
        setupDateSelectors();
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
        List<Card> mockCards = getMockCards();
        cardSelectorComboBox.setItems(FXCollections.observableArrayList(mockCards));

        cardSelectorComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Card card) {
                if (card == null) {
                    return null;
                }
                return String.format("%s (%s)", card.getMaskedCardNumber(), card.getType().toString());
            }

            @Override
            public Card fromString(String string) {
                return null;
            }
        });

        if (!mockCards.isEmpty()) {
            cardSelectorComboBox.getSelectionModel().selectFirst();
        }
    }

    private void setupDateSelectors() {
        monthSelectorComboBox.setItems(FXCollections.observableArrayList(Month.values()));
        monthSelectorComboBox.getSelectionModel().select(LocalDate.now().getMonth());

        int currentYear = Year.now().getValue();
        List<Integer> years = IntStream.rangeClosed(0, DEFAULT_YEAR_RANGE_COUNT - 1)
                .map(i -> currentYear - i)
                .boxed()
                .collect(Collectors.toList());
        yearSelectorComboBox.setItems(FXCollections.observableArrayList(years));
        yearSelectorComboBox.getSelectionModel().selectFirst();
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

    private List<Card> getMockCards() {
        return List.of(
                new Card.Builder()
                        .id(UUID.randomUUID())
                        .type(CardType.CREDIT)
                        .cardNumber("1111222233334444")
                        .expirationDate(LocalDate.now().plusYears(DEFAULT_EXPIRATION_YEARS_FUTURE))
                        .cardHolderName("Laura")
                        .status("ACTIVE")
                        .build(),
                new Card.Builder()
                        .id(UUID.randomUUID())
                        .type(CardType.DEBIT)
                        .cardNumber("5555666677778888")
                        .expirationDate(LocalDate.now().plusYears(DEFAULT_EXPIRATION_YEARS_FUTURE))
                        .cardHolderName("Laura")
                        .status("ACTIVE")
                        .build()
        );
    }

    private void showError(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
