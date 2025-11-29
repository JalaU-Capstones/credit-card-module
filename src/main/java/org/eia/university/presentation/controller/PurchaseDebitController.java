package org.eia.university.presentation.controller;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.eia.university.application.dto.PurchaseRequest;
import org.eia.university.application.dto.PurchaseResponse;
import org.eia.university.application.service.PurchaseService;
import org.eia.university.domain.model.DebitCard;
import org.eia.university.domain.repository.IDebitCardRepository;
import org.eia.university.domain.repository.ITransactionRepository;
import org.eia.university.infrastructure.config.DatabaseConfig;
import org.eia.university.infrastructure.repository.DebitCardRepository;
import org.eia.university.infrastructure.repository.TransactionRepository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controlador JavaFX para la funcionalidad de compra con tarjeta de débito.
 * Maneja la interacción entre la interfaz de usuario y la lógica de negocio.
 *
 * Implementa todos los Criterios de Aceptación de HU12:
 * - CA1: Selección de tarjeta de débito
 * - CA2: Ingreso de datos de la compra
 * - CA3: Validación de saldo disponible
 * - CA4: Confirmación de la compra
 * - CA5: Registro de la transacción
 * - CA6: Notificación de resultado
 * - CA7: Manejo de transacciones (atomicidad)
 * - CA8: Validaciones adicionales
 */
public class PurchaseDebitController {

    private static final Logger LOGGER = Logger.getLogger(PurchaseDebitController.class.getName());
    private static final Long MOCK_USER_ID = 1L; // TODO: Reemplazar con usuario autenticado

    // Sección 1: Selección de tarjeta
    @FXML private ListView<DebitCard> cardListView;
    @FXML private Label noCardsLabel;
    @FXML private VBox cardSelectionSection;

    // Sección 2: Formulario de compra
    @FXML private VBox purchaseFormSection;
    @FXML private Label selectedCardLabel;
    @FXML private Label currentBalanceLabel;
    @FXML private TextField amountField;
    @FXML private TextField merchantField;
    @FXML private TextArea descriptionArea;
    @FXML private TextField dateField;
    @FXML private Button continueButton;
    @FXML private Button backToCardsButton;

    // Sección 3: Confirmación
    @FXML private VBox confirmationSection;
    @FXML private Label confirmCardLabel;
    @FXML private Label confirmAmountLabel;
    @FXML private Label confirmMerchantLabel;
    @FXML private Label confirmDescriptionLabel;
    @FXML private Label confirmCurrentBalanceLabel;
    @FXML private Label confirmNewBalanceLabel;
    @FXML private Button confirmPurchaseButton;
    @FXML private Button cancelButton;

    // Sección 4: Resultado
    @FXML private VBox resultSection;
    @FXML private Label resultMessageLabel;
    @FXML private Label resultBalanceLabel;
    @FXML private Button newPurchaseButton;

    // Indicador de carga
    @FXML private ProgressIndicator loadingIndicator;

    // Servicios y repositorios
    private IDebitCardRepository debitCardRepository;
    private ITransactionRepository transactionRepository;
    private PurchaseService purchaseService;
    private Connection connection;

    // Estado del controlador
    private DebitCard selectedCard;
    private ObservableList<DebitCard> activeCards;
    private PurchaseRequest currentRequest;

    /**
     * Inicializa el controlador.
     * Se ejecuta automáticamente después de cargar el FXML.
     * Implementa CA1: Carga y muestra tarjetas activas
     */
    @FXML
    public void initialize() {
        LOGGER.log(Level.INFO, "Inicializando controlador de compra con débito");

        try {
            // Inicializar conexión y repositorios
            connection = DatabaseConfig.getConnection();
            debitCardRepository = new DebitCardRepository(connection);
            transactionRepository = new TransactionRepository(connection);
            purchaseService = new PurchaseService(debitCardRepository, transactionRepository, connection);

            // Configurar interfaz inicial
            setupUI();

            // CA1: Cargar tarjetas activas del usuario
            loadActiveCards();

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al inicializar controlador", e);
            showError("Error al conectar con la base de datos. Por favor, intente nuevamente.");
        }
    }

    /**
     * Configura la interfaz de usuario inicial
     */
    private void setupUI() {
        // Mostrar solo la sección de selección de tarjeta
        showSection(cardSelectionSection);

        // Configurar ListView de tarjetas con render personalizado
        cardListView.setCellFactory(param -> new ListCell<DebitCard>() {
            @Override
            protected void updateItem(DebitCard card, boolean empty) {
                super.updateItem(card, empty);
                if (empty || card == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    // CA1: Mostrar número enmascarado, saldo y moneda
                    setText(String.format("💳 %s\nSaldo: %s %s",
                            card.getMaskedNumber(),
                            formatCurrency(card.getAvailableBalance()),
                            card.getCurrency()));
                }
            }
        });

        // Listener para selección de tarjeta
        cardListView.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> onCardSelected(newValue)
        );

        // CA2: Configurar validaciones en tiempo real
        setupFieldValidations();

        // CA2: Fecha no editable, mostrar fecha actual
        dateField.setEditable(false);
        dateField.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));

        // Configurar botones
        continueButton.setDisable(true);
        loadingIndicator.setVisible(false);
    }

    /**
     * CA1: Carga las tarjetas de débito activas del usuario
     */
    private void loadActiveCards() {
        LOGGER.log(Level.INFO, "Cargando tarjetas activas del usuario: {0}", MOCK_USER_ID);

        Task<List<DebitCard>> loadCardsTask = new Task<>() {
            @Override
            protected List<DebitCard> call() {
                return debitCardRepository.findActiveCardsByUserId(MOCK_USER_ID);
            }
        };

        loadCardsTask.setOnSucceeded(event -> {
            List<DebitCard> cards = loadCardsTask.getValue();

            if (cards.isEmpty()) {
                // CA1: Mostrar mensaje cuando no hay tarjetas activas
                cardListView.setVisible(false);
                noCardsLabel.setText("No tienes tarjetas de débito activas para realizar compras");
                noCardsLabel.setVisible(true);
            } else {
                activeCards = FXCollections.observableArrayList(cards);
                cardListView.setItems(activeCards);
                cardListView.setVisible(true);
                noCardsLabel.setVisible(false);
            }
        });

        loadCardsTask.setOnFailed(event -> {
            LOGGER.log(Level.SEVERE, "Error al cargar tarjetas", loadCardsTask.getException());
            showError("Error al cargar las tarjetas. Por favor, intente nuevamente.");
        });

        new Thread(loadCardsTask).start();
    }

    /**
     * CA2: Configura validaciones en tiempo real para los campos del formulario
     */
    private void setupFieldValidations() {
        // Validación de monto: solo números, máximo 2 decimales
        amountField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*\\.?\\d{0,2}")) {
                amountField.setText(oldValue);
            }
            validateForm();
        });

        // CA2: Validación de comercio: máximo 100 caracteres
        merchantField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.length() > 100) {
                merchantField.setText(oldValue);
            }
            validateForm();
        });

        // CA2: Validación de descripción: máximo 200 caracteres
        descriptionArea.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.length() > 200) {
                descriptionArea.setText(oldValue);
            }
            validateForm();
        });
    }

    /**
     * CA2: Valida que todos los campos obligatorios estén completos
     */
    private void validateForm() {
        System.out.println("\n=== VALIDANDO FORMULARIO ===");
        System.out.println("selectedCard: " + (selectedCard != null ? "OK (" + selectedCard.getMaskedNumber() + ")" : "NULL"));
        System.out.println("amountField.getText(): '" + amountField.getText() + "'");
        System.out.println("amountField.getText().trim(): '" + amountField.getText().trim() + "'");
        System.out.println("merchantField.getText().trim(): '" + merchantField.getText().trim() + "'");
        System.out.println("descriptionArea.getText().trim(): '" + descriptionArea.getText().trim() + "'");

        boolean isValid = selectedCard != null &&
                !amountField.getText().trim().isEmpty() &&
                !merchantField.getText().trim().isEmpty() &&
                !descriptionArea.getText().trim().isEmpty();

        System.out.println("Todos los campos llenos: " + isValid);

        // CA2: Validar que el monto sea mayor a 0
        if (isValid) {
            try {
                BigDecimal amount = new BigDecimal(amountField.getText().trim());
                isValid = amount.compareTo(BigDecimal.ZERO) > 0;
                System.out.println("Monto parseado: " + amount + " | Es válido (>0): " + isValid);
            } catch (NumberFormatException e) {
                isValid = false;
                System.out.println("ERROR al parsear monto: " + e.getMessage());
            }
        }

        System.out.println("RESULTADO FINAL -> Botón habilitado: " + isValid);
        System.out.println("===============================\n");

        continueButton.setDisable(!isValid);
    }

    /**
     * Manejador cuando se selecciona una tarjeta
     */
    @FXML
    private void onCardSelected(DebitCard card) {
        if (card != null) {
            selectedCard = card;
            LOGGER.log(Level.INFO, "Tarjeta seleccionada: {0}", card.getMaskedNumber());
            showSection(purchaseFormSection);

            // Actualizar información de la tarjeta seleccionada
            selectedCardLabel.setText(card.getMaskedNumber());
            currentBalanceLabel.setText(formatCurrency(card.getAvailableBalance()) + " " + card.getCurrency());
        }
    }

    /**
     * CA4: Continúa al paso de confirmación
     * Valida el saldo antes de mostrar el resumen
     */
    @FXML
    private void onContinue() {
        try {
            // Crear request con los datos ingresados
            BigDecimal amount = new BigDecimal(amountField.getText().trim());
            String merchant = merchantField.getText().trim();
            String description = descriptionArea.getText().trim();

            currentRequest = new PurchaseRequest(
                    selectedCard.getId(),
                    amount,
                    merchant,
                    description,
                    LocalDateTime.now()
            );

            // CA3: Validar saldo disponible antes de mostrar confirmación
            if (!selectedCard.hasSufficientBalance(amount)) {
                String errorMessage = String.format(
                        "Saldo insuficiente. Disponible: %s, Monto solicitado: %s",
                        formatCurrency(selectedCard.getAvailableBalance()),
                        formatCurrency(amount)
                );
                showError(errorMessage);
                return;
            }

            // CA4: Mostrar resumen de confirmación
            showConfirmation(currentRequest);

        } catch (NumberFormatException e) {
            showError("El monto ingresado no es válido");
        }
    }

    /**
     * CA4: Muestra el resumen de confirmación de la compra
     */
    private void showConfirmation(PurchaseRequest request) {
        System.out.println("\n📋 MOSTRANDO CONFIRMACIÓN");

        confirmCardLabel.setText(selectedCard.getMaskedNumber());
        confirmAmountLabel.setText(formatCurrency(request.getAmount()));
        confirmMerchantLabel.setText(request.getMerchant());
        confirmDescriptionLabel.setText(request.getDescription());
        confirmCurrentBalanceLabel.setText(formatCurrency(selectedCard.getAvailableBalance()));

        // CA3 y CA4: Calcular y mostrar nuevo saldo
        BigDecimal newBalance = selectedCard.calculateNewBalance(request.getAmount());
        confirmNewBalanceLabel.setText(formatCurrency(newBalance));

        // ✅ CRÍTICO: Re-habilitar botones para cada nueva confirmación
        confirmPurchaseButton.setDisable(false);
        cancelButton.setDisable(false);
        loadingIndicator.setVisible(false);

        System.out.println("✅ Botones re-habilitados para nueva compra");

        showSection(confirmationSection);
    }

    /**
     * CA5, CA6, CA7: Confirma y procesa la compra
     * Implementa atomicidad y manejo de errores
     */
    @FXML
    private void onConfirmPurchase() {
        System.out.println("\n🔔🔔🔔 MÉTODO onConfirmPurchase() EJECUTADO 🔔🔔🔔");
        System.out.println("currentRequest: " + currentRequest);

        LOGGER.log(Level.INFO, "Procesando compra...");

        // Deshabilitar botón y mostrar indicador de carga
        try {
            System.out.println("Deshabilitando botones...");
            confirmPurchaseButton.setDisable(true);
            cancelButton.setDisable(true);
            loadingIndicator.setVisible(true);
            System.out.println("✅ Botones deshabilitados, loading visible");
        } catch (Exception e) {
            System.err.println("❌ Error al deshabilitar botones: " + e.getMessage());
            e.printStackTrace();
        }

        // Procesar en background para no bloquear UI (CA8: tiempo de respuesta)
        Task<PurchaseResponse> processTask = new Task<>() {
            @Override
            protected PurchaseResponse call() throws Exception {
                System.out.println("🔄 Iniciando procesamiento en background...");
                // CA5, CA7: Procesar compra con transacción atómica
                PurchaseResponse response = purchaseService.processPurchase(currentRequest);
                System.out.println("✅ Procesamiento completado. Success: " + response.isSuccess());
                return response;
            }
        };

        processTask.setOnSucceeded(event -> {
            System.out.println("✅ Task SUCCEEDED");
            PurchaseResponse response = processTask.getValue();
            loadingIndicator.setVisible(false);

            // CA6: Mostrar resultado
            showResult(response);
            System.out.println("✅ Resultado mostrado");
        });

        processTask.setOnFailed(event -> {
            System.err.println("❌ Task FAILED");
            Throwable exception = processTask.getException();
            System.err.println("Error: " + exception.getMessage());
            exception.printStackTrace();

            loadingIndicator.setVisible(false);
            confirmPurchaseButton.setDisable(false);
            cancelButton.setDisable(false);

            LOGGER.log(Level.SEVERE, "Error al procesar compra", exception);

            // CA6: Mensaje de error genérico
            showError("Error al procesar la compra. Por favor, intente nuevamente");
        });

        System.out.println("🚀 Iniciando thread del Task...");
        new Thread(processTask).start();
        System.out.println("🔔🔔🔔 FIN del método onConfirmPurchase() 🔔🔔🔔\n");
    }

    /**
     * CA6: Muestra el resultado de la compra
     */
    private void showResult(PurchaseResponse response) {
        if (response.isSuccess()) {
            // CA6: Mensaje de éxito con número de transacción
            resultMessageLabel.setText(response.getMessage());
            resultMessageLabel.setStyle("-fx-text-fill: #2ecc71; -fx-font-weight: bold;");

            // Mostrar nuevo saldo
            resultBalanceLabel.setText("Nuevo saldo disponible: " + response.getFormattedBalance());
            resultBalanceLabel.setVisible(true);

        } else {
            // CA6: Mensaje de error
            resultMessageLabel.setText(response.getMessage());
            resultMessageLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
            resultBalanceLabel.setVisible(false);
        }

        showSection(resultSection);
    }

    /**
     * CA4: Cancela la operación y regresa al formulario
     */
    @FXML
    private void onCancel() {
        LOGGER.log(Level.INFO, "Compra cancelada por el usuario");
        showSection(purchaseFormSection);
    }

    /**
     * Regresa a la selección de tarjetas
     */
    @FXML
    private void onBackToCards() {
        clearForm();
        selectedCard = null;
        showSection(cardSelectionSection);
    }

    /**
     * Inicia una nueva compra
     */
    /**
     * Inicia una nueva compra
     */
    @FXML
    private void onNewPurchase() {
        System.out.println("\n🔄 INICIANDO NUEVA COMPRA");

        // Limpiar formulario y estado
        clearForm();

        // ✅ CRÍTICO: Re-habilitar botones de confirmación
        confirmPurchaseButton.setDisable(false);
        cancelButton.setDisable(false);
        loadingIndicator.setVisible(false);

        // Limpiar selección
        selectedCard = null;
        if (cardListView.getSelectionModel() != null) {
            cardListView.getSelectionModel().clearSelection();
        }

        // Recargar tarjetas con saldos actualizados
        loadActiveCards();

        // Volver al inicio
        showSection(cardSelectionSection);

        System.out.println("✅ Sistema listo para nueva compra\n");
    }

    /**
     * Limpia el formulario de compra
     */
    private void clearForm() {
        amountField.clear();
        merchantField.clear();
        descriptionArea.clear();
        currentRequest = null;
    }

    /**
     * Muestra solo la sección especificada, ocultando las demás
     */
    private void showSection(VBox section) {
        cardSelectionSection.setVisible(section == cardSelectionSection);
        cardSelectionSection.setManaged(section == cardSelectionSection);

        purchaseFormSection.setVisible(section == purchaseFormSection);
        purchaseFormSection.setManaged(section == purchaseFormSection);

        confirmationSection.setVisible(section == confirmationSection);
        confirmationSection.setManaged(section == confirmationSection);

        resultSection.setVisible(section == resultSection);
        resultSection.setManaged(section == resultSection);
    }

    /**
     * Muestra un mensaje de error al usuario
     */
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Formatea un valor monetario al formato COP
     */
    private String formatCurrency(BigDecimal amount) {
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("es", "CO"));
        return formatter.format(amount);
    }

    /**
     * Cierra recursos al cerrar el controlador
     */
    public void shutdown() {
        if (connection != null) {
            DatabaseConfig.closeConnection(connection);
        }
    }
}