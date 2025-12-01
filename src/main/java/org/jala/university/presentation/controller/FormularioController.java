package org.jala.university.presentation.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import org.jala.university.application.service.AuditService;
import org.jala.university.application.service.CreditCardApplicationService;
import org.jala.university.application.service.SessionService;
import org.jala.university.application.service.UserService;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.enums.CardType;
import org.jala.university.domain.enums.DocumentType;
import org.jala.university.domain.enums.EstadoSolicitud;
import org.jala.university.domain.enums.OperationType;
import org.jala.university.presentation.CreditCardView;
import org.jala.university.presentation.state.FormularioState;
import org.jala.university.presentation.util.SceneSwitcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

/**
 * Controller for the credit card application form view (Formulario.fxml).
 * Manages user input, form validation, state updates, and submission
 * of credit card applications. It interacts with {@link FormularioState}
 * to retrieve and store the current application data, and with various
 * services for business logic and navigation.
 */
@Controller
public final class FormularioController {

    private static final Logger LOGGER = LoggerFactory.getLogger(FormularioController.class);

    private static final int SECONDS_PER_MINUTE = 60;
    private static final int TIMER_MINUTES = 15;
    private static final int TIMER_SECONDS = TIMER_MINUTES * SECONDS_PER_MINUTE;
    private static final int SPINNER_MAX_ANTIQUITY = 60;
    private static final int MIN_AGE = 18;
    private static final int MAX_AGE = 100;
    private static final double MAX_CREDIT_LIMIT_PERCENTAGE = 0.40;


    // FXML elements for personal data
    @FXML private ComboBox<String> cbTipoDoc;
    @FXML private TextField tfNumDoc;
    @FXML private TextField tfNombre;
    @FXML private DatePicker dpFechaNac;
    @FXML private TextField tfPaisNac;
    @FXML private ComboBox<String> cbEstadoCivil;
    @FXML private TextField tfTelefono;
    @FXML private TextField tfRefNombre;
    @FXML private TextField tfRefParentesco;
    @FXML private TextField tfTelefonoRef;

    // FXML elements for address data
    @FXML private TextField tfDirPais;
    @FXML private TextField tfDirCiudad;
    @FXML private TextField tfDirCp;
    @FXML private TextField tfDirCalle;
    @FXML private TextField tfDirNumero;
    @FXML private TextField tfDirZona;
    @FXML private ComboBox<String> cbVivienda;

    // FXML elements for employment data
    @FXML private ComboBox<String> cbSituacion;
    @FXML private TextField tfEmpresa;
    @FXML private TextField tfCargo;
    @FXML private Spinner<Integer> spAntiguedad;
    @FXML private ComboBox<String> cbContrato;
    @FXML private TextField tfIngreso;
    @FXML private ComboBox<String> cbMoneda;
    @FXML private TextField tfOtrosIngresos;
    @FXML private TextField tfTotalIngresos;

    // FXML elements for financial and application details
    @FXML private ComboBox<String> cbMonedaSaldo;
    @FXML private ComboBox<CardType> cbTipoTarjeta;
    @FXML private CheckBox chkTerminos;
    @FXML private CheckBox chkCentrales;
    @FXML private TextField tfSaldoCuenta;

    // FXML elements for dynamic credit card fields
    @FXML private VBox creditSection;
    @FXML private Button validateCreditLimitButton;
    @FXML private TextField creditLimitField;
    @FXML private TextField maxCreditLimitField;
    @FXML private Label maxCreditLimitLabel;

    // FXML elements for actions and status display
    @FXML private Button submitButton;
    @FXML private Label lblTimer;
    @FXML private Label lblStatus;
    @FXML private Label creditLimitLabel;
    @FXML private Label documentsStatusLabel;
    @FXML private Label validationStatusLabel;

    private Timeline timeline;
    private int secondsLeft = TIMER_SECONDS;

    // Regex patterns for input validation
    private final Pattern reOnlyLetters = Pattern.compile("^[A-Za-zÀ-ÿ\\s]+$");
    private final Pattern reNumDoc = Pattern.compile("^\\d{1,10}$");
    private final Pattern rePhone = Pattern.compile("^\\+\\d{4,15}$");
    private final Pattern reCp = Pattern.compile("^\\d{4,11}$");
    private final Pattern reDecimal = Pattern.compile("^\\d+(\\.\\d+)?$");

    // Injected services
    private final AuditService auditService;
    private final CreditCardApplicationService creditCardApplicationService;
    private final SceneSwitcher sceneSwitcher;
    private final FormularioState formularioState;
    private final SessionService sessionService;
    private final UserService userService;

    private boolean isSubmitted = false;

    private final StringBuilder currentErrors = new StringBuilder();

    /**
     * Constructs a new FormularioController with necessary service dependencies.
     * These dependencies are injected by Spring.
     *
     * @param auditService        Service for auditing user and system actions.
     * @param creditCardApplicationService   Service for credit card application business logic.
     * @param sceneSwitcher       Utility for switching between different FXML scenes.
     * @param formularioState     State management for the credit card application form.
     * @param sessionService      Service for managing user session information.
     * @param userService         Service for user-related operations.
     */
    @Autowired
    public FormularioController(
            final AuditService auditService,
            final CreditCardApplicationService creditCardApplicationService,
            final SceneSwitcher sceneSwitcher,
            final FormularioState formularioState,
            final SessionService sessionService,
            final UserService userService) {
        this.auditService = auditService;
        this.creditCardApplicationService = creditCardApplicationService;
        this.sceneSwitcher = sceneSwitcher;
        this.formularioState = formularioState;
        this.sessionService = sessionService;
        this.userService = userService;
    }

    /**
     * Retrieves the current {@link CreditCardApplication} from {@link FormularioState}.
     * If the application is null in the state, it logs an error and throws an
     * {@link IllegalStateException}, as the application should always be present
     * when this controller is active.
     *
     * @return The current {@link CreditCardApplication} instance.
     * @throws IllegalStateException if no {@link CreditCardApplication} is found in state.
     */
    private CreditCardApplication getCurrentApplication() {
        CreditCardApplication app = formularioState.getCreditCardApplication();
        if (app == null) {
            LOGGER.error("CreditCardApplication is null in FormularioState. "
                    + "This should not happen.");
            throw new IllegalStateException("No CreditCardApplication found in FormularioState.");
        }
        return app;
    }

    /**
     * Initializes the controller after its root element has been completely processed.
     * This method sets up spinner value factories, default combo box selections,
     * and event listeners for form validation. It then loads the application data
     * into the form fields.
     */
    @FXML
    public void initialize() {
        if (sessionService.getCurrentUserId() == null) {
            try {
                sceneSwitcher.switchScene(lblTimer, "/login-view.fxml", "Login");
            } catch (IOException e) {
                LOGGER.error("Failed to switch to login view during initialization", e);
                showAlert("No se pudo cargar la vista de inicio de sesión.", Alert.AlertType.ERROR);
            }
            return;
        }

        CreditCardApplication application = formularioState.getCreditCardApplication();
        if (application == null) {
            // Nueva solicitud
            LOGGER.info("Creating new credit card application (in-memory only)");
            application = CreditCardApplication.builder()
                    .userId(sessionService.getCurrentUserId())
                    .status(EstadoSolicitud.PENDIENTE)
                    .started(true)
                    .build();
            // NO ASIGNAR UUID AQUI. El ID será generado por la base de datos al guardar.
            formularioState.setCreditCardApplication(application);
        } else {
            // Cargar solicitud existente
            LOGGER.info("Loading existing application: {}", application.getId());
            boolean isStatusNotPending = application.getStatus() != EstadoSolicitud.PENDIENTE;
            LocalDateTime submittedTimestamp = application.getSubmittedAt();
            boolean hasBeenSubmitted = submittedTimestamp != null;

            if (isStatusNotPending || hasBeenSubmitted) {
                makeFormReadOnly();
            }
        }

        spAntiguedad.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0,
                SPINNER_MAX_ANTIQUITY, 0));

        setDefaultComboBoxSelection(cbTipoDoc);
        setDefaultComboBoxSelection(cbEstadoCivil);
        setDefaultComboBoxSelection(cbVivienda);
        setDefaultComboBoxSelection(cbSituacion);
        setDefaultComboBoxSelection(cbContrato);
        setDefaultComboBoxSelection(cbMoneda);
        setDefaultComboBoxSelection(cbMonedaSaldo);

        cbTipoTarjeta.setItems(FXCollections.observableArrayList(CardType.values()));
        setDefaultComboBoxSelection(cbTipoTarjeta);

        tfNumDoc.textProperty().addListener((o, oldV, newV) -> validateForm());
        tfNombre.textProperty().addListener((o, oldV, newV) -> validateForm());
        dpFechaNac.valueProperty().addListener((o, oldV, newV) -> validateForm());
        tfTelefono.textProperty().addListener((o, oldV, newV) -> validateForm());
        tfTelefonoRef.textProperty().addListener((o, oldV, newV) -> validateForm());
        tfDirCp.textProperty().addListener((o, oldV, newV) -> validateForm());
        tfIngreso.textProperty().addListener((o, oldV, newV) -> {
            recalcTotal();
            validateForm();
        });
        tfOtrosIngresos.textProperty().addListener((o, oldV, newV) -> {
            recalcTotal();
            validateForm();
        });
        chkTerminos.selectedProperty().addListener((o, oldV, newV) -> validateForm());
        chkCentrales.selectedProperty().addListener((o, oldV, newV) -> validateForm());
        cbTipoTarjeta.valueProperty().addListener((o, oldV, newV) -> {
            CreditCardApplication currentApp = getCurrentApplication();
            currentApp.setCardTypeRequested(newV);
            formularioState.setCreditCardApplication(currentApp);
            updateFormForCardType(newV); // Call the new method here
            validateForm();
        });

        loadApplicationData();
        setupCardTypeListener(); // Call the new method here
        initializeDynamicForm(); // Call the new method here
    }

    /**
     * Sets up the card type selection listener to dynamically show/hide
     * credit-related fields based on the selected card type.
     */
    private void setupCardTypeListener() {
        cbTipoTarjeta.valueProperty().addListener((observable, oldValue, newValue) -> {
            updateFormForCardType(newValue);
        });
    }

    /**
     * Actualiza la visibilidad de los campos de límite de crédito según el tipo de tarjeta seleccionado.
     *
     * <p>Para tarjetas de CRÉDITO: muestra y habilita todos los campos relacionados con límite.
     * Para tarjetas de DÉBITO: oculta todos los campos de límite y resetea los valores a null.</p>
     *
     * @param cardType El tipo de tarjeta seleccionado (CREDIT o DEBIT)
     */
    private void updateFormForCardType(CardType cardType) {
        boolean isCreditCard = (cardType == CardType.CREDIT);
        if (creditSection != null) {
            creditSection.setVisible(isCreditCard);
            creditSection.setManaged(isCreditCard);
        }
        if (isCreditCard) {
            // HABILITAR CAMPOS PARA TARJETA DE CRÉDITO
            if (validateCreditLimitButton != null) {
                validateCreditLimitButton.setDisable(false);
            }
            if (creditLimitField != null) {
                creditLimitField.setDisable(false);
                creditLimitField.setEditable(true);
            }
            if (maxCreditLimitField != null) {
                maxCreditLimitField.setDisable(false);
            }
        } else {
            // DESHABILITAR CAMPOS PARA TARJETA DE DÉBITO
            if (validateCreditLimitButton != null) {
                validateCreditLimitButton.setDisable(true);
            }
            if (creditLimitField != null) {
                creditLimitField.setDisable(true);
                creditLimitField.clear();
                creditLimitField.setPromptText("No aplica para débito");
            }
            if (maxCreditLimitField != null) {
                maxCreditLimitField.setDisable(true);
                maxCreditLimitField.clear();
            }
            if (creditLimitLabel != null) {
                creditLimitLabel.setText("N/A (Débito)");
                creditLimitLabel.setStyle("-fx-text-fill: #666;");
            }
        }
        validateForm();
    }


    /**
     * Initializes the dynamic form state based on the current application data.
     */
    private void initializeDynamicForm() {
        CreditCardApplication application = getCurrentApplication();
        if (application != null && application.getCardTypeRequested() != null) {
            updateFormForCardType(application.getCardTypeRequested());
        } else if (cbTipoTarjeta.getValue() != null) {
            updateFormForCardType(cbTipoTarjeta.getValue());
        }
    }

    /**
     * Clears credit limit validation state and messages for debit cards
     * with null safety checks.
     */
    private void clearCreditLimitValidation() {
        // Clear any credit limit validation errors with null checks
        if (creditLimitField != null) {
            creditLimitField.setStyle("");
            creditLimitField.setText(""); // Clear the text as well
        } else {
            LOGGER.warn("creditLimitField is null - FXML injection may have failed");
        }
        if (maxCreditLimitField != null) {
            maxCreditLimitField.setStyle("");
            maxCreditLimitField.setText(""); // Clear the text as well
        } else {
            LOGGER.warn("maxCreditLimitField is null - FXML injection may have failed");
        }
        if (creditLimitLabel != null) {
            creditLimitLabel.setText("Pendiente"); // Reset label
        } else {
            LOGGER.warn("creditLimitLabel is null - FXML injection may have failed");
        }
    }

    /**
     * Updates the credit limit fields on the form with null-safe checks.
     * This method ensures that if the FXML fields are not injected properly,
     * the application won't crash with NullPointerException.
     */
    private void updateCreditLimitFields() {
        CreditCardApplication application = getCurrentApplication();
        // Safe null checking for creditLimitField
        if (creditLimitField != null) {
            if (application.getCreditLimit() != null) {
                creditLimitField.setText(String.valueOf(application.getCreditLimit()));
            } else {
                creditLimitField.setText("");
            }
        } else {
            LOGGER.warn("creditLimitField is null - FXML injection may have failed");
        }
        // Safe null checking for maxCreditLimitField
        if (maxCreditLimitField != null) {
            if (application.getMaxCreditLimit() != null) {
                maxCreditLimitField.setText(String.valueOf(application.getMaxCreditLimit()));
            } else {
                maxCreditLimitField.setText("");
            }
        } else {
            LOGGER.warn("maxCreditLimitField is null - FXML injection may have failed");
        }
    }

    /**
     * Loads the {@link CreditCardApplication} data from {@link FormularioState}
     * into the form fields. This method is called upon initialization and
     * whenever the form needs to be refreshed with the current application state.
     * It also starts the form timer and sets the form's editability based on
     * whether the application has already been submitted.
     */
    public void loadApplicationData() {
        CreditCardApplication application = getCurrentApplication();
        String applicationIdForLog = Optional.ofNullable(application.getId())
                .map(UUID::toString).orElse("N/A");
        auditService.registerLog("SYSTEM", LocalDateTime.now(),
                OperationType.FORM_INITIALIZED, applicationIdForLog);

        if (timeline != null) {
            timeline.stop();
        }
        secondsLeft = TIMER_SECONDS;
        startTimer();

        cbTipoDoc.setValue(application.getDocumentType());
        tfNumDoc.setText(application.getDocumentNumber() != null
                ? application.getDocumentNumber() : "");
        tfNombre.setText(application.getFullName() != null ? application.getFullName() : "");
        dpFechaNac.setValue(application.getDateOfBirth());
        tfPaisNac.setText(application.getCountryOfBirth() != null
                ? application.getCountryOfBirth() : "");
        cbEstadoCivil.setValue(application.getMaritalStatus());
        tfTelefono.setText(application.getPhoneNumber() != null
                ? application.getPhoneNumber() : "");
        tfRefNombre.setText(application.getReferenceName() != null
                ? application.getReferenceName() : "");
        tfRefParentesco.setText(application.getReferenceRelationship()
                != null ? application.getReferenceRelationship() : "");
        tfTelefonoRef.setText(application.getReferencePhoneNumber()
                != null ? application.getReferencePhoneNumber() : "");

        tfDirPais.setText(application.getAddressCountry() != null
                ? application.getAddressCountry() : "");
        tfDirCiudad.setText(application.getAddressCity() != null
                ? application.getAddressCity() : "");
        tfDirCp.setText(application.getAddressZipCode() != null
                ? application.getAddressZipCode() : "");
        tfDirCalle.setText(application.getAddressStreet() != null
                ? application.getAddressStreet() : "");
        tfDirNumero.setText(application.getAddressNumber() != null
                ? application.getAddressNumber() : "");
        tfDirZona.setText(application.getAddressZone() != null
                ? application.getAddressZone() : "");

        // --- INICIO DE CORRECCIÓN PARA EL CAMPO "TIPO DE VIVIENDA" ---
        String housingTypeFromApp = application.getHousingType();
        if (housingTypeFromApp != null && !housingTypeFromApp.isEmpty()) {
            Optional<String> matchingItem = cbVivienda.getItems().stream()
                    .filter(item -> item.equals(housingTypeFromApp))
                    .findFirst();
            if (matchingItem.isPresent()) {
                cbVivienda.getSelectionModel().select(matchingItem.get());
                LOGGER.debug("ComboBox cbVivienda selected item: '{}'", matchingItem.get());
            } else {
                LOGGER.warn("Housing type '{}' from application not found in ComboBox items. "
                                + "Setting cbVivienda to null. Application ID: {}",
                        housingTypeFromApp, application.getId());
                cbVivienda.setValue(null); // Opcional: seleccionar un valor por defecto si no se encuentra
            }
        } else {
            cbVivienda.setValue(null); // Asegurarse de que esté vacío si no hay valor
            LOGGER.debug("Housing type from application is null or empty. cbVivienda set to null.");
        }
        // --- FIN DE CORRECCIÓN PARA EL CAMPO "TIPO DE VIVIENDA" ---

        cbSituacion.setValue(application.getEmploymentStatus());
        tfEmpresa.setText(application.getCompanyName() != null
                ? application.getCompanyName() : "");
        tfCargo.setText(application.getPosition() != null ? application.getPosition() : "");
        spAntiguedad.getValueFactory().setValue(application.getEmploymentTenureMonths()
                != null ? application.getEmploymentTenureMonths() : 0);
        cbContrato.setValue(application.getContractType());
        tfIngreso.setText(application.getMonthlyIncome() != null
                ? String.valueOf(application.getMonthlyIncome()) : "");
        String incomeCurrency = application.getIncomeCurrency();
        cbMoneda.setValue(incomeCurrency);
        tfOtrosIngresos.setText(application.getOtherIncome()
                != null ? String.valueOf(application.getOtherIncome()) : "");
        tfTotalIngresos.setText(String.format("%.2f %s", application.getTotalIncome()
                != null ? application.getTotalIncome() : 0.0, incomeCurrency != null
                ? incomeCurrency : ""));

        tfSaldoCuenta.setText(application.getAccountBalance()
                != null ? String.valueOf(application.getAccountBalance()) : "");
        cbMonedaSaldo.setValue(application.getAccountBalanceCurrency());
        cbTipoTarjeta.setValue(application.getCardTypeRequested());
        chkTerminos.setSelected(application.isTermsAccepted());
        chkCentrales.setSelected(application.isDataProcessingConsent());

        updateCreditLimitLabel();
        updateDocumentsStatusLabel();
        updateCreditLimitFields(); // Update new fields

        recalcTotal();
        validateForm();

        if (application.getStatus() != EstadoSolicitud.PENDIENTE
                && application.getStatus() != null) {
            makeFormReadOnly();
            showAlert("Esta solicitud ya fue enviada y no puede ser modificada.",
                    Alert.AlertType.INFORMATION);
        } else {
            setFormEditable(true);
        }
    }

    /**
     * Sets the default selection for a given ComboBox to its first item, if available.
     *
     * @param <T>      The type of items in the ComboBox.
     * @param comboBox The ComboBox to set the default selection for.
     */
    private <T> void setDefaultComboBoxSelection(final ComboBox<T> comboBox) {
        if (comboBox != null && !comboBox.getItems().isEmpty()) {
            comboBox.getSelectionModel().selectFirst();
        }
    }

    /**
     * Starts a countdown timer for the form. If the timer runs out, the form
     * becomes disabled and the application is marked as unattended.
     */
    private void startTimer() {
        lblStatus.setText("Completa en " + TIMER_MINUTES + " minutos");
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), ev -> {
            secondsLeft--;
            if (secondsLeft <= 0) {
                timeline.stop();
                onTimeout();
            }
            final int m = secondsLeft / SECONDS_PER_MINUTE;
            final int s = secondsLeft % SECONDS_PER_MINUTE;
            lblTimer.setText(String.format("Tiempo restante: %02d:%02d", m, s));
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
        auditService.registerLog("SYSTEM", LocalDateTime.now(), OperationType.FORM_TIMER_STARTED,
                Optional.ofNullable(getCurrentApplication().getId()).map(UUID::toString)
                        .orElse("N/A"));
    }

    /**
     * Handles the event when the form timer runs out. Disables the form
     * and updates the status label.
     */
    private void onTimeout() {
        validationStatusLabel.setText("Tiempo agotado. Solicitud marcada como inatendida.");
        validationStatusLabel.setStyle("-fx-text-fill: #FF0000; -fx-font-weight: bold;"
                + " -fx-font-size: 14px; -fx-padding: 10;");
        submitButton.setDisable(true);
        setFormEditable(false);
        auditService.registerLog("SYSTEM", LocalDateTime.now(), OperationType.FORM_TIMEOUT,
                Optional.ofNullable(getCurrentApplication().getId()).map(UUID::toString)
                        .orElse("N/A"));
        LOGGER.warn("Form timeout for application ID: {}",
                Optional.ofNullable(getCurrentApplication().getId()).map(UUID::toString)
                        .orElse("N/A"));
    }

    /**
     * Sets the editability of all form fields with enhanced null safety
     * for credit-related fields.
     *
     * @param editable true to enable editing, false to disable
     */
    private void setFormEditable(final boolean editable) {
        // ... (código existente para otros campos)
        cbTipoDoc.setDisable(!editable);
        tfNumDoc.setDisable(!editable);
        tfNombre.setDisable(!editable);
        dpFechaNac.setDisable(!editable);
        tfPaisNac.setDisable(!editable);
        cbEstadoCivil.setDisable(!editable);
        tfTelefono.setDisable(!editable);
        tfRefNombre.setDisable(!editable);
        tfRefParentesco.setDisable(!editable);
        tfTelefonoRef.setDisable(!editable);
        tfDirPais.setDisable(!editable);
        tfDirCiudad.setDisable(!editable);
        tfDirCp.setDisable(!editable);
        tfDirCalle.setDisable(!editable);
        tfDirNumero.setDisable(!editable);
        tfDirZona.setDisable(!editable);
        cbVivienda.setDisable(!editable);
        cbSituacion.setDisable(!editable);
        tfEmpresa.setDisable(!editable);
        tfCargo.setDisable(!editable);
        spAntiguedad.setDisable(!editable);
        cbContrato.setDisable(!editable);
        tfIngreso.setDisable(!editable);
        cbMoneda.setDisable(!editable);
        tfOtrosIngresos.setDisable(!editable);
        cbMoneda.setDisable(!editable);
        tfTotalIngresos.setDisable(!editable);
        tfSaldoCuenta.setDisable(!editable);
        cbMonedaSaldo.setDisable(!editable);
        cbTipoTarjeta.setDisable(!editable);
        chkTerminos.setDisable(!editable);
        chkCentrales.setDisable(!editable);
        submitButton.setDisable(!editable);
        // CAMPOS DE CRÉDITO - SOLO HABILITAR SI ES TARJETA DE CRÉDITO
        boolean isCreditCard = getCurrentApplication().getCardTypeRequested() == CardType.CREDIT;
        if (validateCreditLimitButton != null) {
            validateCreditLimitButton.setDisable(!editable || !isCreditCard);
        }
        if (creditLimitField != null) {
            creditLimitField.setDisable(!editable || !isCreditCard);
            creditLimitField.setEditable(editable && isCreditCard); // ← AÑADIR
        }
        if (maxCreditLimitField != null) {
            maxCreditLimitField.setDisable(!editable || !isCreditCard);
        }
    }

    /**
     * Makes the form read-only, disabling all input fields and the submit button.
     * This method is called when an application has already been submitted.
     */
    private void makeFormReadOnly() {
        setFormEditable(false);
        submitButton.setText("Solicitud Enviada");
        LOGGER.info("Form set to read-only mode - application already submitted.");
    }

    /**
     * Recalculates the total income based on monthly income and other incomes.
     * Updates the corresponding text field.
     */
    private void recalcTotal() {
        final double monthlyIncome = parseDoubleSafe(tfIngreso.getText());
        final double otherIncome = parseDoubleSafe(tfOtrosIngresos.getText());
        final double total = monthlyIncome + otherIncome;
        final String currency = (cbMoneda != null && cbMoneda.getValue() != null)
                ? cbMoneda.getValue() : "";
        tfTotalIngresos.setText(String.format("%.2f %s", total, currency));
        auditService.registerLog("SYSTEM", LocalDateTime.now(),
                OperationType.TOTAL_INCOME_RECALCULATED,
                Optional.ofNullable(getCurrentApplication().getId()).map(UUID::toString)
                        .orElse("N/A"));
    }

    /**
     * Safely parses a string to a double. Returns 0.0 if the string is null,
     * blank, or cannot be parsed. Logs an error for parsing failures.
     *
     * @param s The string to parse.
     * @return The parsed double value, or 0.0 if parsing fails.
     */
    private double parseDoubleSafe(final String s) {
        try {
            if (s == null || s.isBlank()) {
                return 0.0;
            }
            return Double.parseDouble(s.trim().replace("null", "0"));
        } catch (final NumberFormatException e) {
            auditService.registerLog("SYSTEM", LocalDateTime.now(),
                    OperationType.DOUBLE_PARSE_ERROR,
                    Optional.ofNullable(getCurrentApplication().getId()).map(UUID::toString)
                            .orElse("N/A"));
            LOGGER.error("Error parsing string to double: '{}'. Returning 0.0. Error: {}",
                    s, e.getMessage(), e);
            return 0.0;
        }
    }

    /**
     * Validates the personal data section of the form.
     *
     * @param errors                 StringBuilder to append detailed error messages.
     * @param validationStatusMessages StringBuilder to append concise validation status messages.
     * @return true if personal data is valid, false otherwise.
     */
    private boolean validatePersonalData(final StringBuilder errors,
                                         final StringBuilder validationStatusMessages) {
        boolean isValid = true;
        if (cbTipoDoc.getValue() == null || cbTipoDoc.getValue().isEmpty()) {
            errors.append("Tipo de documento es obligatorio.\n");
            validationStatusMessages.append("Tipo de documento, ");
            isValid = false;
        }
        final String numDoc = tfNumDoc.getText();
        if (numDoc.trim().isEmpty()
                || !reNumDoc.matcher(numDoc.trim()).matches()) {
            errors.append("Número de documento inválido (solo dígitos, máx 10).\n");
            validationStatusMessages.append("Número de documento, ");
            isValid = false;
        }
        if (tfNombre.getText().trim().isEmpty()
                || !reOnlyLetters.matcher(tfNombre.getText().trim()).matches()) {
            errors.append("Nombre inválido (solo letras y espacios).\n");
            validationStatusMessages.append("Nombre, ");
            isValid = false;
        }
        final LocalDate nac = dpFechaNac.getValue();
        if (nac == null || !validAge(nac)) {
            errors.append("Fecha de nacimiento inválida: debe tener entre 18 y 100 años.\n");
            validationStatusMessages.append("Fecha de nacimiento, ");
            isValid = false;
        }
        if (tfPaisNac.getText().trim().isEmpty()) {
            errors.append("País de nacimiento es obligatorio.\n");
            validationStatusMessages.append("País de nacimiento, ");
            isValid = false;
        }
        if (cbEstadoCivil.getValue() == null || cbEstadoCivil.getValue().isEmpty()) {
            errors.append("Estado civil es obligatorio.\n");
            validationStatusMessages.append("Estado civil, ");
            isValid = false;
        }
        final String telefono = tfTelefono.getText();
        if (telefono.trim().isEmpty()
                || !rePhone.matcher(telefono.trim()).matches()) {
            errors.append("Teléfono móvil inválido. Debe incluir '+' y prefijo (ej. +5917...).\n");
            validationStatusMessages.append("Teléfono móvil, ");
            isValid = false;
        }
        if (tfRefNombre.getText().trim().isEmpty()) {
            errors.append("Nombre de referencia es obligatorio.\n");
            validationStatusMessages.append("Nombre referencia, ");
            isValid = false;
        }
        if (tfRefParentesco.getText().trim().isEmpty()) {
            errors.append("Parentesco de referencia es obligatorio.\n");
            validationStatusMessages.append("Parentesco, ");
            isValid = false;
        }
        final String telefonoRef = tfTelefonoRef.getText();
        if (telefonoRef.trim().isEmpty()
                || !rePhone.matcher(telefonoRef.trim()).matches()) {
            errors.append("Teléfono de referencia inválido. Debe incluir '+' y prefijo.\n");
            validationStatusMessages.append("Teléfono referencia, ");
            isValid = false;
        }
        return isValid;
    }

    /**
     * Validates the address data section of the form.
     *
     * @param errors                 StringBuilder to append detailed error messages.
     * @param validationStatusMessages StringBuilder to append concise validation status messages.
     * @return true if address data is valid, false otherwise.
     */
    private boolean validateAddressData(final StringBuilder errors,
                                        final StringBuilder validationStatusMessages) {
        boolean isValid = true;
        if (tfDirPais.getText().trim().isEmpty()) {
            errors.append("País de dirección es obligatorio.\n");
            validationStatusMessages.append("País dirección, ");
            isValid = false;
        }
        if (tfDirCiudad.getText().trim().isEmpty()) {
            errors.append("Ciudad de dirección es obligatoria.\n");
            validationStatusMessages.append("Ciudad dirección, ");
            isValid = false;
        }
        if (tfDirCp.getText().trim().isEmpty()
                || !reCp.matcher(tfDirCp.getText().trim()).matches()) {
            errors.append("Código postal inválido (4-11 dígitos).\n");
            validationStatusMessages.append("Código postal, ");
            isValid = false;
        }
        if (tfDirCalle.getText().trim().isEmpty()) {
            errors.append("Calle de dirección es obligatoria.\n");
            validationStatusMessages.append("Calle dirección, ");
            isValid = false;
        }
        if (tfDirNumero.getText().trim().isEmpty()) {
            errors.append("Número de dirección es obligatorio.\n");
            validationStatusMessages.append("Número dirección, ");
            isValid = false;
        }
        if (tfDirZona.getText().trim().isEmpty()) {
            errors.append("Zona de dirección es obligatoria.\n");
            validationStatusMessages.append("Zona dirección, ");
            isValid = false;
        }
        if (cbVivienda.getValue() == null || cbVivienda.getValue().isEmpty()) {
            errors.append("Tipo de vivienda es obligatorio.\n");
            validationStatusMessages.append("Tipo de vivienda, ");
            isValid = false;
        }
        return isValid;
    }

    /**
     * Validates the employment data section of the form.
     *
     * @param errors                 StringBuilder to append detailed error messages.
     * @param validationStatusMessages StringBuilder to append concise validation status messages.
     * @return true if employment data is valid, false otherwise.
     */
    private boolean validateEmploymentData(final StringBuilder errors,
                                           final StringBuilder validationStatusMessages) {
        boolean isValid = true;
        if (cbSituacion.getValue() == null || cbSituacion.getValue().isEmpty()) {
            errors.append("Situación laboral es obligatoria.\n");
            validationStatusMessages.append("Situación laboral, ");
            isValid = false;
        }
        if (tfEmpresa.getText().trim().isEmpty()) {
            errors.append("Nombre de empresa es obligatorio.\n");
            validationStatusMessages.append("Nombre empresa, ");
            isValid = false;
        }
        if (tfCargo.getText().trim().isEmpty()) {
            errors.append("Cargo actual es obligatorio.\n");
            validationStatusMessages.append("Cargo, ");
            isValid = false;
        }
        if (spAntiguedad.getValue() == null || spAntiguedad.getValue() < 0) {
            errors.append("Antigüedad laboral inválida.\n");
            validationStatusMessages.append("Antigüedad laboral, ");
            isValid = false;
        }
        if (cbContrato.getValue() == null || cbContrato.getValue().isEmpty()) {
            errors.append("Tipo de contrato es obligatorio.\n");
            validationStatusMessages.append("Tipo de contrato, ");
            isValid = false;
        }
        if (tfIngreso.getText().trim().isEmpty()
                || !reDecimal.matcher(tfIngreso.getText().trim()).matches()
                || parseDoubleSafe(tfIngreso.getText()) < 0) {
            errors.append("Ingreso mensual inválido (debe ser >= 0).\n");
            validationStatusMessages.append("Ingreso mensual, ");
            isValid = false;
        }
        if (cbMoneda.getValue() == null || cbMoneda.getValue().isEmpty()) {
            errors.append("Moneda de ingreso es obligatoria.\n");
            validationStatusMessages.append("Moneda de ingreso, ");
            isValid = false;
        }
        if (!tfOtrosIngresos.getText().trim().isBlank()
                && (!reDecimal.matcher(tfOtrosIngresos.getText().trim()).matches()
                || parseDoubleSafe(tfOtrosIngresos.getText()) < 0)) {
            errors.append("Otros ingresos inválidos.\n");
            validationStatusMessages.append("Otros ingresos, ");
            isValid = false;
        }
        if (tfTotalIngresos.getText().trim().isEmpty()) {
            errors.append("Total ingresos es obligatorio.\n");
            validationStatusMessages.append("Total ingresos, ");
            isValid = false;
        }
        return isValid;
    }

    /**
     * Validates the financial data section of the form.
     *
     * @param errors                 StringBuilder to append detailed error messages.
     * @param validationStatusMessages StringBuilder to append concise validation status messages.
     * @return true if financial data is valid, false otherwise.
     */
    private boolean validateFinancialData(final StringBuilder errors,
                                          final StringBuilder validationStatusMessages) {
        boolean isValid = true;
        if (tfSaldoCuenta.getText().trim().isEmpty()
                || !reDecimal.matcher(tfSaldoCuenta.getText().trim()).matches()
                || parseDoubleSafe(tfSaldoCuenta.getText()) < 0) {
            errors.append("Saldo de cuenta inválido (debe ser >= 0).\n");
            validationStatusMessages.append("Saldo de cuenta, ");
            isValid = false;
        }
        if (cbMonedaSaldo.getValue() == null || cbMonedaSaldo.getValue().isEmpty()) {
            errors.append("Moneda del balance es obligatoria.\n");
            validationStatusMessages.append("Moneda del balance, ");
            isValid = false;
        }
        if (cbTipoTarjeta.getValue() == null) {
            errors.append("Tipo de tarjeta solicitada es obligatoria.\n");
            validationStatusMessages.append("Tipo de tarjeta, ");
            isValid = false;
        }
        if (!chkTerminos.isSelected()) {
            errors.append("Debe aceptar los términos y condiciones del crédito.\n");
            validationStatusMessages.append("Aceptar términos, ");
            isValid = false;
        }
        if (!chkCentrales.isSelected()) {
            errors.append("Debe autorizar la consulta de centrales de riesgo y tratamiento ");
            validationStatusMessages.append("Autorizar tratamiento de datos, ");
            isValid = false;
        }
        return isValid;
    }


    /**
     * Valida el límite de crédito y los documentos adjuntos según el tipo de tarjeta.
     *
     * <p>Para tarjetas de CRÉDITO: valida que el límite esté calculado y los documentos completos.
     * Para tarjetas de DÉBITO: solo valida documentos (ID), ignora límite de crédito.</p>
     *
     * @param errors StringBuilder para mensajes de error detallados
     * @param validationStatusMessages StringBuilder para mensajes de estado de validación
     * @return true si la validación es exitosa, false en caso contrario
     */
    private boolean validateCreditAndDocuments(final StringBuilder errors,
                                               final StringBuilder validationStatusMessages) {
        CreditCardApplication application = getCurrentApplication();
        boolean isValid = true;

        // Validar límite SOLO para tarjetas de crédito
        if (application.getCardTypeRequested() == CardType.CREDIT) {
            if (application.getCreditLimit() == null || application.getCreditLimit() <= 0) {
                errors.append("Debe calcular y validar el límite de crédito.\n");
                validationStatusMessages.append("Calcular límite de crédito, ");
                isValid = false;
                if (creditLimitLabel != null) {
                    creditLimitLabel.setText("Pendiente");
                }
            } else {
                if (creditLimitLabel != null) {
                    creditLimitLabel.setText(String.format("%.2f %s",
                        application.getCreditLimit(),
                        application.getIncomeCurrency()));
                }
            }
        } else {
            // Para tarjetas de débito, asegurar que los límites estén en null
            application.setCreditLimit(null);
            application.setMaxCreditLimit(null);
            if (creditLimitLabel != null) {
                creditLimitLabel.setText("N/A (Débito)");
            }
        }

        // Validar documentos según tipo de tarjeta
        if (!areAllRequiredDocumentsAttached(application)) {
            errors.append("Debe adjuntar los documentos requeridos.\n");
            validationStatusMessages.append("Adjuntar documentos, ");
            isValid = false;
            if (documentsStatusLabel != null) {
                documentsStatusLabel.setText("Pendiente");
            }
        } else {
            if (documentsStatusLabel != null) {
                documentsStatusLabel.setText("Cargados ("
                        + application.getAttachedDocuments().size() + ")");
            }
            }

        return isValid;
    }


    /**
     * Checks if the given birth date corresponds to a valid age (between MIN_AGE and MAX_AGE).
     *
     * @param birthDate The birth date to validate.
     * @return true if the age is valid, false otherwise.
     */
    private boolean validAge(final LocalDate birthDate) {
        if (birthDate == null) {
            return false;
        }
        final int years = Period.between(birthDate, LocalDate.now()).getYears();
        return years >= MIN_AGE && years <= MAX_AGE;
    }

    /**
     * Checks if all required documents for the selected card type are attached
     * to the application.
     *
     * @param app The {@link CreditCardApplication} to check.
     * @return true if all required documents are attached and have a size, false otherwise.
     */
    private boolean areAllRequiredDocumentsAttached(final CreditCardApplication app) {
        if (app.getAttachedDocuments() == null || app.getAttachedDocuments().isEmpty()) {
            return false;
        }

        final CardType cardType = app.getCardTypeRequested();
        final List<DocumentType> requiredDocs;

        if (cardType == CardType.DEBIT) {
            requiredDocs = List.of(DocumentType.IDENTIFICACION);
        } else {
            requiredDocs = List.of(DocumentType.IDENTIFICACION,
                    DocumentType.COMPROBANTE_INGRESOS,
                    DocumentType.REPORTE_CENTRAL_RIESGO);
        }

        final var attachedDocTypes = app.getAttachedDocuments().stream()
                .map(org.jala.university.domain.entity.AttachedDocument::getDocumentType)
                .collect(Collectors.toSet());

        boolean allDocsHaveSize = app.getAttachedDocuments().stream()
                .allMatch(doc -> doc.getFileSize() != null && doc.getFileSize() > 0);
        if (!allDocsHaveSize) {
            return false;
        }
        return attachedDocTypes.containsAll(requiredDocs);
    }

    /**
     * Performs a full validation of the form fields. Updates the validation
     * status label and enables/disables the submit button accordingly.
     * @return true if the entire form is valid, false otherwise.
     */
    private boolean validateForm() {
        currentErrors.setLength(0);
        final StringBuilder validationStatusMessages = new StringBuilder("⚠ Falta: ");
        boolean formIsValid = true;
        formIsValid &= validatePersonalData(currentErrors, validationStatusMessages);
        formIsValid &= validateAddressData(currentErrors, validationStatusMessages);
        formIsValid &= validateEmploymentData(currentErrors, validationStatusMessages);
        formIsValid &= validateFinancialData(currentErrors, validationStatusMessages);
        formIsValid &= validateCreditAndDocuments(currentErrors, validationStatusMessages);

        if (currentErrors.length() > 0) {
            submitButton.setDisable(true);
            auditService.registerLog("SYSTEM", LocalDateTime.now(),
                    OperationType.APP_SUBMISSION_FAILED_VALIDATION,
                    Optional.ofNullable(getCurrentApplication().getId()).map(UUID::toString)
                            .orElse("N/A"));
            String finalStatus = validationStatusMessages.toString();
            if (finalStatus.endsWith(", ")) {
                finalStatus = finalStatus.substring(0, finalStatus.length() - 2);
            }
            validationStatusLabel.setText(finalStatus);
            validationStatusLabel.setStyle("-fx-text-fill: #FF6B00; -fx-font-weight: bold;"
                    + " -fx-font-size: 14px; -fx-padding: 10;");
            return false;
        }

        submitButton.setDisable(false);
        validationStatusLabel.setText("✅ Formulario completo y listo para enviar.");
        validationStatusLabel.setStyle("-fx-text-fill: #008000; -fx-font-weight: bold;"
                + " -fx-font-size: 14px; -fx-padding: 10;");
        auditService.registerLog("SYSTEM", LocalDateTime.now(),
                OperationType.FORM_VALIDATION_SUCCESSFUL,
                Optional.ofNullable(getCurrentApplication().getId()).map(UUID::toString)
                        .orElse("N/A"));
        return true;
    }

    /**
     * Updates the application from form data with null-safe handling
     * for credit limit fields.
     */
    private void updateApplicationFromForm() {
        CreditCardApplication application = getCurrentApplication();
        UUID currentUserId = sessionService.getCurrentUserId();

        if (currentUserId != null) {
            application.setUserId(currentUserId);
        } else {
            LOGGER.error("No authenticated user found. Cannot associate application with a user.");
            showAlert("No se encontró un usuario autenticado. La aplicación no se puede guardar.",
                    Alert.AlertType.ERROR);
            return;
        }

        application.setDocumentType(cbTipoDoc.getValue());
        application.setDocumentNumber(tfNumDoc.getText());
        application.setFullName(tfNombre.getText());
        application.setDateOfBirth(dpFechaNac.getValue());
        application.setCountryOfBirth(tfPaisNac.getText());
        application.setMaritalStatus(cbEstadoCivil.getValue());
        application.setPhoneNumber(tfTelefono.getText());
        application.setReferenceName(tfRefNombre.getText());
        application.setReferenceRelationship(tfRefParentesco.getText());
        application.setReferencePhoneNumber(tfTelefonoRef.getText());

        application.setAddressCountry(tfDirPais.getText());
        application.setAddressCity(tfDirCiudad.getText());
        application.setAddressZipCode(tfDirCp.getText());
        application.setAddressStreet(tfDirCalle.getText());
        application.setAddressNumber(tfDirNumero.getText());
        application.setAddressZone(tfDirZona.getText());
        application.setHousingType(cbVivienda.getValue());

        application.setEmploymentStatus(cbSituacion.getValue());
        application.setCompanyName(tfEmpresa.getText());
        application.setPosition(tfCargo.getText());
        application.setEmploymentTenureMonths(spAntiguedad.getValue());
        application.setContractType(cbContrato.getValue());
        application.setMonthlyIncome(parseDoubleSafe(tfIngreso.getText()));
        application.setIncomeCurrency(cbMoneda.getValue());
        application.setOtherIncome(parseDoubleSafe(tfOtrosIngresos.getText()));
        String totalIncomeText = tfTotalIngresos.getText().split(" ")[0];
        application.setTotalIncome(parseDoubleSafe(totalIncomeText));

        application.setAccountBalance(parseDoubleSafe(tfSaldoCuenta.getText()));
        application.setAccountBalanceCurrency(cbMonedaSaldo.getValue());
        application.setCardTypeRequested(cbTipoTarjeta.getValue());
        chkTerminos.setSelected(application.isTermsAccepted());
        chkCentrales.setSelected(application.isDataProcessingConsent());

        // Update credit limit fields only if they are visible and not null (i.e., for credit cards)
        if (cbTipoTarjeta.getValue() == CardType.CREDIT) {
            // Safe parsing with null checks
            if (creditLimitField != null) {
                application.setCreditLimit(parseDoubleSafe(creditLimitField.getText()));
            } else {
                application.setCreditLimit(null);
                LOGGER.warn("creditLimitField is null during updateApplicationFromForm "
                       + "- FXML injection may have failed");
            }
            if (maxCreditLimitField != null) {
                application.setMaxCreditLimit(parseDoubleSafe(maxCreditLimitField.getText()));
            } else {
                application.setMaxCreditLimit(null);
                LOGGER.warn("maxCreditLimitField is null during updateApplicationFromForm "
                       + "- FXML injection may have failed");
            }
        } else {
            application.setCreditLimit(null);
            application.setMaxCreditLimit(null);
        }

        formularioState.setCreditCardApplication(application);
    }

    /**
     * Handles the submission of the credit card application form.
     * Validates all data and saves the application with documents to the database.
     * This method can be overridden by subclasses for custom submission logic.
     *
     * @param event the action event
     */
    @FXML
    private void handleSubmit(ActionEvent event) {
        if (isSubmitted) {
            showAlert(Alert.AlertType.WARNING, "Advertencia", "Esta solicitud ya ha sido enviada");
            return;
        }
        if (!validateForm()) {
            showAlert(Alert.AlertType.ERROR, "Error", "Por favor complete todos los campos requeridos");
            return;
        }
        try {
            CreditCardApplication application = formularioState.getCreditCardApplication();
            if (application == null) {
                showAlert(Alert.AlertType.ERROR, "Error", "No se encontró la solicitud");
                return;
            }

            // Ensure the latest form data is in the application object
            updateApplicationFromForm();

            // Ensure credit limits are null for debit cards before saving
            if (application.getCardTypeRequested() == CardType.DEBIT) {
                application.setCreditLimit(null);
                application.setMaxCreditLimit(null);
            }

            application.setStatus(EstadoSolicitud.PENDIENTE);
            application.setSubmittedAt(LocalDateTime.now());

            CreditCardApplication saved;
            if (application.getId() == null) { // New application
                saved = creditCardApplicationService.submitRequest(application);
            } else { // Existing application
                saved = creditCardApplicationService.updateCreditCardApplication(application);
            }
            LOGGER.info("Application submitted successfully with new ID: {}", saved.getId());
            isSubmitted = true;
            showAlert(Alert.AlertType.INFORMATION,
                    "Éxito",
                    "Solicitud enviada correctamente con número: " + saved.getRequestNumber());
            Platform.runLater(() -> {
                try {
                    formularioState.clear();
                    sceneSwitcher.switchScene(event, "/main-view.fxml", "Dashboard");
                } catch (Exception e) {
                    LOGGER.error("Error navigating to dashboard", e);
                }
            });
        } catch (jakarta.persistence.OptimisticLockException e) {
            LOGGER.error("OptimisticLockException when submitting application for ID: {}. "
                            + "Reason: {}",
                    Optional.ofNullable(formularioState.getCreditCardApplication().getId())
                            .map(UUID::toString).orElse("N/A"), e.getMessage(), e);
            showAlert("La solicitud ha sido modificada por otro usuario o proceso. "
                            + "Por favor, recargue el formulario e intente de nuevo.",
                    Alert.AlertType.WARNING);
            auditService.registerLog("SYSTEM", LocalDateTime.now(),
                    OperationType.APP_SUBMISSION_FAILED_OPTIMISTIC_LOCK,
                    Optional.ofNullable(formularioState.getCreditCardApplication().getId())
                            .map(UUID::toString).orElse("N/A"));
            formularioState.getCreditCardApplication().setStatus(EstadoSolicitud.PENDIENTE);
            formularioState.getCreditCardApplication().setSubmittedAt(null);
            isSubmitted = false;
            setFormEditable(true);
        } catch (Exception e) {
            LOGGER.error("Error submitting application", e);
            showAlert(Alert.AlertType.ERROR,
                    "Error",
                    "No se pudo enviar la solicitud: " + e.getMessage());
        }
    }

    /**
     * Resets the form state by clearing the {@link CreditCardApplication}
     * from {@link FormularioState}.
     */
    private void resetFormState() {
        formularioState.clear();
    }

    /**
     * Calcula y valida el límite de crédito automáticamente.
     * Este método reemplaza la funcionalidad de CreditCardViewController.
     */
    @FXML
    private void calculateAndValidateCreditLimit() {
        CreditCardApplication application = getCurrentApplication();

        if (application.getCardTypeRequested() != CardType.CREDIT) {
            showAlert(Alert.AlertType.INFORMATION, "Información",
                    "El cálculo de límite solo aplica para tarjetas de CRÉDITO.");
            return;
        }

        // Obtener ingresos mensuales
        Double monthlyIncome = parseDoubleSafe(tfIngreso.getText());
        if (monthlyIncome <= 0) {
            showAlert(Alert.AlertType.WARNING, "Advertencia",
                    "Debe ingresar un ingreso mensual válido para calcular el límite.");
            return;
        }

        // Calcular límite máximo (40% del ingreso mensual)
        Double maxCreditLimit = monthlyIncome * MAX_CREDIT_LIMIT_PERCENTAGE;

        // Obtener límite deseado del campo
        Double desiredLimit = parseDoubleSafe(creditLimitField.getText());

        // Validar que el límite deseado sea válido
        if (desiredLimit <= 0) {
            showAlert(Alert.AlertType.WARNING, "Advertencia",
                    "Debe ingresar un límite de crédito válido.");
            return;
        }

        // Validar que no exceda el máximo permitido
        if (desiredLimit > maxCreditLimit) {
            showAlert(Alert.AlertType.WARNING, "Límite Excedido",
                    String.format("El límite deseado (%.2f) excede el máximo permitido (%.2f). "
                                + "Se ajustará al máximo permitido.",
                                desiredLimit, maxCreditLimit));
            desiredLimit = maxCreditLimit;
            creditLimitField.setText(String.format("%.2f", desiredLimit));
        }

        // Actualizar la aplicación
        application.setCreditLimit(desiredLimit);
        application.setMaxCreditLimit(maxCreditLimit);

        // Actualizar campos en la UI
        maxCreditLimitField.setText(String.format("%.2f", maxCreditLimit));
        creditLimitLabel.setText(String.format("%.2f %s", desiredLimit,
                application.getIncomeCurrency()));

        // Mostrar confirmación
        showAlert(Alert.AlertType.INFORMATION, "Límite Calculado",
                String.format("Límite aprobado: %.2f %s\nLímite máximo posible: %.2f %s",
                             desiredLimit, application.getIncomeCurrency(),
                             maxCreditLimit, application.getIncomeCurrency()));

        // Registrar en auditoría
        auditService.registerLog("USER", LocalDateTime.now(),
                OperationType.CREDIT_LIMIT_CALCULATED,
                Optional.ofNullable(application.getId()).map(UUID::toString).orElse("N/A"));

        // Validar formulario
        validateForm();
    }

    /**
     * Reemplaza el método onCalculateCreditLimit para calcular directamente en el formulario.
     * Este método maneja el evento de clic del botón "Calcular y Validar Límite".
     *
     * @param event El evento de acción generado por el botón
     */
    @FXML
    private void onCalculateCreditLimit(final ActionEvent event) {
        try {
            // Actualizar aplicación con datos del formulario
            updateApplicationFromForm();

            // Calcular límite
            calculateAndValidateCreditLimit();
        } catch (Exception e) {
            LOGGER.error("Error calculando límite de crédito", e);
            showAlert(Alert.AlertType.ERROR, "Error",
                    "No se pudo calcular el límite de crédito: " + e.getMessage());
        }
    }

    /**
     * Handles the action to upload documents. Opens a modal window for
     * attaching documents and updates the status label upon return.
     *
     * @param event The ActionEvent triggered by the button click.
     * @throws IOException if there is an error opening the modal.
     */
    @FXML
    private void onUploadDocuments(final ActionEvent event) throws IOException {
        CreditCardApplication currentApplication = getCurrentApplication();
        auditService.registerLog("USER", LocalDateTime.now(),
            OperationType.ATTACH_DOCUMENTS_BUTTON_CLICKED,
            Optional.ofNullable(currentApplication.getId()).map(UUID::toString).orElse("N/A"));

        updateApplicationFromForm(); // Ensure current form data is in the application object

        CreditCardApplication appToUse;
        UUID userId = sessionService.getCurrentUserId();
        if (userId == null) {
            showAlert(Alert.AlertType.ERROR, "Error de Sesión",
                    "No se pudo identificar al usuario. Por favor, inicie sesión de nuevo.");
            return;
        }


        // Save the application to get a managed entity with an initialized version
        try {
            LOGGER.info("Saving application before opening document upload "
                    + "to ensure it's a managed entity. App ID: {}", currentApplication.getId());
            // Use saveApplication which handles both new and existing applications
            appToUse = creditCardApplicationService.saveApplication(currentApplication, userId);
            formularioState.setCreditCardApplication(appToUse);
            LOGGER.info("Successfully saved/refreshed application. ID: {}, Version: {}",
                    appToUse.getId(), appToUse.getVersion());
        } catch (Exception e) {
            LOGGER.error("Failed to save application before uploading documents. App ID: {}",
                    currentApplication.getId(), e);
            showAlert(Alert.AlertType.ERROR, "Error de Guardado",
                    "No se pudo guardar la solicitud antes de adjuntar documentos. Error: " + e.getMessage());
            return;
        }


        sceneSwitcher.openModalAndRunCallback(
                event,
                CreditCardView.ATTACHED_DOCUMENT.getView().getFileName(),
                "Adjuntar Documentos",
                (AttachedDocumentController controller) ->
                        controller.initData(appToUse),
                this::updateDocumentsStatusLabel);
    }

    /**
     * Handles the action to cancel the application process. Stops the timer,
     * clears the form state, and navigates back to the main view.
     *
     * @param event The ActionEvent triggered by the button click.
     * @throws IOException if there is an error switching scenes.
     */
    @FXML
    private void onCancel(final ActionEvent event) throws IOException {
        auditService.registerLog("USER", LocalDateTime.now(),
                OperationType.FORM_CANCELLED,
                Optional.ofNullable(getCurrentApplication().getId()).map(UUID::toString).orElse("N/A"));
        if (timeline != null) {
            timeline.stop();
        }
        resetFormState();
        sceneSwitcher.switchScene(event, CreditCardView.MAIN.getView().getFileName(), "Main View");
    }

    /**
     * Displays an alert dialog to the user.
     *
     * @param message the message content to display
     * @param alertType the type of alert (ERROR, WARNING, INFORMATION, etc.)
     */
    private void showAlert(final String message, final Alert.AlertType alertType) {
        final Alert alert = new Alert(alertType);
        alert.setTitle("Validación de Formulario");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
        auditService.registerLog("SYSTEM", LocalDateTime.now(),
                OperationType.VALIDATION_ALERT_DISPLAYED,
                Optional.ofNullable(getCurrentApplication().getId()).map(UUID::toString).orElse("N/A"));
    }

    /**
     * Displays an alert dialog to the user.
     *
     * @param alertType the type of alert (ERROR, WARNING, INFORMATION, etc.)
     * @param title the title of the alert
     * @param message the message content to display
     */
    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
        auditService.registerLog("SYSTEM", LocalDateTime.now(),
                OperationType.VALIDATION_ALERT_DISPLAYED,
                Optional.ofNullable(formularioState.getCreditCardApplication().getId())
                        .map(UUID::toString).orElse("N/A"));
    }

    /**
     * Updates the credit limit label on the form based on the current
     * {@link CreditCardApplication} in state.
     */
    public void updateCreditLimitLabel() {
        CreditCardApplication application = getCurrentApplication();
        if (creditLimitLabel != null) {
            if (application.getCardTypeRequested() == CardType.CREDIT
                    && application.getCreditLimit() != null && application.getCreditLimit() > 0) {
                creditLimitLabel.setText(String.format("%.2f %s", application.getCreditLimit(),
                        application.getIncomeCurrency()));
            } else if (application.getCardTypeRequested() == CardType.DEBIT) {
                creditLimitLabel.setText("N/A (Débito)");
            } else {
                creditLimitLabel.setText("Pendiente");
            }
        } else {
            LOGGER.warn("creditLimitLabel is null - FXML injection may have failed");
        }
        validateForm();
    }

    /**
     * Updates the documents status label on the form based on the current
     * {@link CreditCardApplication} in state.
     */
    public void updateDocumentsStatusLabel() {
        CreditCardApplication application = getCurrentApplication();
        if (documentsStatusLabel != null) {
            if (application.getAttachedDocuments() != null
                    && !application.getAttachedDocuments().isEmpty()) {
                documentsStatusLabel.setText("Cargados ("
                        + application.getAttachedDocuments().size() + ")");
            } else {
                documentsStatusLabel.setText("Pendiente");
            }
        } else {
            LOGGER.warn("documentsStatusLabel is null - FXML injection may have failed");
        }
        validateForm();
    }
}
