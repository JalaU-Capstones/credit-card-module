package org.jala.university.presentation.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.List;
import java.util.regex.Pattern;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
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
import javafx.util.Duration;
import org.jala.university.application.dto.UpdateResultDTO;
import org.jala.university.application.service.AuditService;
import org.jala.university.application.service.CreditCardService;
import org.jala.university.commons.presentation.BaseController;
import org.jala.university.domain.entity.CardType;
import org.jala.university.domain.entity.DocumentType;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.entity.OperationType;
import org.jala.university.presentation.CreditCardView;
import org.jala.university.presentation.state.FormularioState;
import org.jala.university.presentation.util.SceneSwitcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;

import java.util.UUID; // Import UUID

@Controller
public final class FormularioController extends BaseController {

    private static final Logger LOGGER = LoggerFactory.getLogger(FormularioController.class);

    private static final int SECONDS_PER_MINUTE = 60;
    private static final int TIMER_MINUTES = 15;
    private static final int TIMER_SECONDS = TIMER_MINUTES * SECONDS_PER_MINUTE;
    private static final int SPINNER_MAX_ANTIQUITY = 60;
    private static final int MIN_AGE = 18;
    private static final int MAX_AGE = 100;

    // Personal Data FXML fields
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

    // Address Data FXML fields
    @FXML private TextField tfDirPais;
    @FXML private TextField tfDirCiudad;
    @FXML private TextField tfDirCp;
    @FXML private TextField tfDirCalle;
    @FXML private TextField tfDirNumero;
    @FXML private TextField tfDirZona;
    @FXML private ComboBox<String> cbVivienda;

    // Employment Data FXML fields
    @FXML private ComboBox<String> cbSituacion;
    @FXML private TextField tfEmpresa;
    @FXML private TextField tfCargo;
    @FXML private Spinner<Integer> spAntiguedad;
    @FXML private ComboBox<String> cbContrato;
    @FXML private TextField tfIngreso;
    @FXML private ComboBox<String> cbMoneda;
    @FXML private TextField tfOtrosIngresos;
    @FXML private TextField tfTotalIngresos;

    // Financial Data FXML fields
    @FXML private ComboBox<String> cbMonedaSaldo;
    @FXML private ComboBox<CardType> cbTipoTarjeta; // Changed to CardType enum
    @FXML private CheckBox chkTerminos;
    @FXML private CheckBox chkCentrales;
    @FXML private TextField tfSaldoCuenta;

    // Control Buttons and Labels
    @FXML private Button verifyAndSubmitButton; // Renamed from btnGuardar
    @FXML private Label lblTimer;
    @FXML private Label lblStatus;
    @FXML private Label creditLimitLabel; // Added FXML field
    @FXML private Label documentsStatusLabel; // Added FXML field
    @FXML private Label validationStatusLabel; // Added FXML field

    // Timer related fields
    private Timeline timeline;
    private int secondsLeft = TIMER_SECONDS;

    // Regex patterns for validation
    private final Pattern reOnlyLetters = Pattern.compile("^[A-Za-zÀ-ÿ\\s]+$");
    private final Pattern reNumDoc = Pattern.compile("^\\d{1,10}$");
    private final Pattern rePhone = Pattern.compile("^\\+\\d{4,15}$");
    private final Pattern reCp = Pattern.compile("^\\d{4,11}$");
    private final Pattern reDecimal = Pattern.compile("^\\d+(\\.\\d+)?$");

    private final AuditService auditService;
    private final CreditCardService creditCardService;
    private final SceneSwitcher sceneSwitcher;
    private final FormularioState formularioState;

    private StringBuilder currentErrors = new StringBuilder(); // Field to store detailed errors

    public FormularioController(
            AuditService auditService,
            CreditCardService creditCardService,
            SceneSwitcher sceneSwitcher,
            FormularioState formularioState) {
        this.auditService = auditService;
        this.creditCardService = creditCardService;
        this.sceneSwitcher = sceneSwitcher;
        this.formularioState = formularioState;
    }

    private CreditCardApplication getCurrentApplication() {
        CreditCardApplication app = formularioState.getSolicitudActual();
        if (app == null) {
            LOGGER.error("CreditCardApplication is null in FormularioState. This should not happen.");
            throw new IllegalStateException("No CreditCardApplication found in FormularioState.");
        }
        return app;
    }

    @FXML
    public void initialize() {
        // Initialize spinners
        spAntiguedad.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0,
                SPINNER_MAX_ANTIQUITY, 0));

        // Set default selections for ComboBoxes if they are not null
        setDefaultComboBoxSelection(cbTipoDoc);
        setDefaultComboBoxSelection(cbEstadoCivil);
        setDefaultComboBoxSelection(cbVivienda);
        setDefaultComboBoxSelection(cbSituacion);
        setDefaultComboBoxSelection(cbContrato);
        setDefaultComboBoxSelection(cbMoneda);
        setDefaultComboBoxSelection(cbMonedaSaldo);

        // Populate cbTipoTarjeta with CardType enum values
        cbTipoTarjeta.setItems(FXCollections.observableArrayList(CardType.values()));
        setDefaultComboBoxSelection(cbTipoTarjeta); // Set default selection for card type

        // Add listeners for real-time validation and calculations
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
            getCurrentApplication().setCardTypeRequested(newV);
            formularioState.setSolicitudActual(getCurrentApplication());
            validateForm(); // Re-validate when card type changes
        });

        // Call refreshForm to handle initial state and subsequent displays
        refreshForm();
    }

    public void refreshForm() {
        CreditCardApplication application = getCurrentApplication();
        auditService.registerLog("SYSTEM", LocalDateTime.now(),
                OperationType.FORM_INITIALIZED, application.getRequestId().toString());

        // Stop any existing timer before starting a new one
        if (timeline != null) {
            timeline.stop();
        }
        secondsLeft = TIMER_SECONDS; // Reset timer
        startTimer();

        // Populate fields from savedApplication, ensuring no nulls are set to text fields
        cbTipoDoc.setValue(application.getDocumentType()); // ComboBoxes handle nulls better
        tfNumDoc.setText(application.getDocumentNumber() != null ? application.getDocumentNumber() : "");
        tfNombre.setText(application.getFullName() != null ? application.getFullName() : "");
        dpFechaNac.setValue(application.getDateOfBirth()); // DatePicker handles nulls
        tfPaisNac.setText(application.getCountryOfBirth() != null ? application.getCountryOfBirth() : "");
        cbEstadoCivil.setValue(application.getMaritalStatus());
        tfTelefono.setText(application.getPhoneNumber() != null ? application.getPhoneNumber() : "");
        tfRefNombre.setText(application.getReferenceName() != null ? application.getReferenceName() : "");
        tfRefParentesco.setText(application.getReferenceRelationship()
                != null ? application.getReferenceRelationship() : "");
        tfTelefonoRef.setText(application.getReferencePhoneNumber()
                != null ? application.getReferencePhoneNumber() : "");

        tfDirPais.setText(application.getAddressCountry() != null ? application.getAddressCountry() : "");
        tfDirCiudad.setText(application.getAddressCity() != null ? application.getAddressCity() : "");
        tfDirCp.setText(application.getAddressZipCode() != null ? application.getAddressZipCode() : "");
        tfDirCalle.setText(application.getAddressStreet() != null ? application.getAddressStreet() : "");
        tfDirNumero.setText(application.getAddressNumber() != null ? application.getAddressNumber() : "");
        tfDirZona.setText(application.getAddressZone() != null ? application.getAddressZone() : "");
        cbVivienda.setValue(application.getHousingType());

        cbSituacion.setValue(application.getEmploymentStatus());
        tfEmpresa.setText(application.getCompanyName() != null ? application.getCompanyName() : "");
        tfCargo.setText(application.getPosition() != null ? application.getPosition() : "");
        spAntiguedad.getValueFactory().setValue(application.getEmploymentTenureMonths()
                != null ? application.getEmploymentTenureMonths() : 0);
        cbContrato.setValue(application.getContractType());
        tfIngreso.setText(application.getMonthlyIncome() != null ? String.valueOf(application.getMonthlyIncome()) : "");
        String incomeCurrency = application.getIncomeCurrency();
        cbMoneda.setValue(incomeCurrency);
        tfOtrosIngresos.setText(application.getOtherIncome()
                != null ? String.valueOf(application.getOtherIncome()) : "");
        tfTotalIngresos.setText(String.format("%.2f %s", application.getTotalIncome()
                != null ? application.getTotalIncome() : 0.0, incomeCurrency != null ? incomeCurrency : ""));

        tfSaldoCuenta.setText(application.getAccountBalance()
                != null ? String.valueOf(application.getAccountBalance()) : "");
        cbMonedaSaldo.setValue(application.getAccountBalanceCurrency());
        cbTipoTarjeta.setValue(application.getCardTypeRequested());
        chkTerminos.setSelected(application.isTermsAccepted());
        chkCentrales.setSelected(application.isDataProcessingConsent());

        // Update credit limit and documents status labels
        updateCreditLimitLabel();
        updateDocumentsStatusLabel();

        // Perform initial calculations and validation
        recalcTotal();
        validateForm();

        // Check if the application is already submitted and disable fields if so
        if (application.isEnviada()) {
            setFormEditable(false);
            mostrarAlerta("Esta solicitud ya fue enviada y no puede ser modificada.", Alert.AlertType.INFORMATION);
        } else {
            setFormEditable(true);
        }
    }

    private <T> void setDefaultComboBoxSelection(final ComboBox<T> comboBox) {
        if (comboBox != null && !comboBox.getItems().isEmpty()) {
            comboBox.getSelectionModel().selectFirst();
        }
    }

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
                getCurrentApplication().getRequestId().toString());
    }

    private void onTimeout() {
        validationStatusLabel.setText("Tiempo agotado. Solicitud marcada como inatendida.");
        validationStatusLabel.setStyle("-fx-text-fill: #FF0000; -fx-font-weight: bold;"
                + " -fx-font-size: 14px; -fx-padding: 10;");
        verifyAndSubmitButton.setDisable(true);
        disableAll(true);
        auditService.registerLog("SYSTEM", LocalDateTime.now(), OperationType.FORM_TIMEOUT,
                getCurrentApplication().getRequestId().toString());
        LOGGER.warn("Form timeout for application ID: {}", getCurrentApplication().getRequestId());
    }

    private void disableAll(final boolean value) {
        cbTipoDoc.setDisable(value);
        tfNumDoc.setDisable(value);
        tfNombre.setDisable(value);
        dpFechaNac.setDisable(value);
        tfPaisNac.setDisable(value);
        cbEstadoCivil.setDisable(value);
        tfTelefono.setDisable(value);
        tfRefNombre.setDisable(value);
        tfRefParentesco.setDisable(value);
        tfTelefonoRef.setDisable(value);
        tfDirPais.setDisable(value);
        tfDirCiudad.setDisable(value);
        tfDirCp.setDisable(value);
        tfDirCalle.setDisable(value);
        tfDirNumero.setDisable(value);
        tfDirZona.setDisable(value);
        cbVivienda.setDisable(value);
        cbSituacion.setDisable(value);
        tfEmpresa.setDisable(value);
        tfCargo.setDisable(value);
        spAntiguedad.setDisable(value);
        cbContrato.setDisable(value);
        tfIngreso.setDisable(value);
        cbMoneda.setDisable(value);
        tfOtrosIngresos.setDisable(value);
        tfTotalIngresos.setDisable(value);
        tfSaldoCuenta.setDisable(value);
        cbMonedaSaldo.setDisable(value);
        cbTipoTarjeta.setDisable(value);
        chkTerminos.setDisable(value);
        chkCentrales.setDisable(value);
        verifyAndSubmitButton.setDisable(value);
    }

    private void setFormEditable(boolean editable) {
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
        tfTotalIngresos.setDisable(!editable);
        tfSaldoCuenta.setDisable(!editable);
        cbMonedaSaldo.setDisable(!editable);
        cbTipoTarjeta.setDisable(!editable);
        chkTerminos.setDisable(!editable);
        chkCentrales.setDisable(!editable);
        verifyAndSubmitButton.setDisable(!editable);
    }

    private void recalcTotal() {
        final double monthlyIncome = parseDoubleSafe(tfIngreso.getText());
        final double otherIncome = parseDoubleSafe(tfOtrosIngresos.getText());
        final double total = monthlyIncome + otherIncome;
        final String currency = (cbMoneda != null && cbMoneda.getValue() != null)
                ? cbMoneda.getValue() : "";
        tfTotalIngresos.setText(String.format("%.2f %s", total, currency));
        auditService.registerLog("SYSTEM", LocalDateTime.now(),
                OperationType.TOTAL_INCOME_RECALCULATED, getCurrentApplication().getRequestId().toString());
    }

    private double parseDoubleSafe(final String s) {
        try {
            if (s == null || s.isBlank()) {
                return 0.0;
            }
            return Double.parseDouble(s.trim().replace("null", "0"));
        } catch (final NumberFormatException e) {
            auditService.registerLog("SYSTEM", LocalDateTime.now(),
                    OperationType.DOUBLE_PARSE_ERROR,
                    getCurrentApplication().getRequestId().toString());
            LOGGER.error("Error parsing string to double: '{}'. Returning 0.0. Error: {}",
                    s, e.getMessage(), e);
            return 0.0;
        }
    }

    private boolean validatePersonalData(StringBuilder errors, StringBuilder validationStatusMessages) {
        CreditCardApplication application = getCurrentApplication();
        boolean isValid = true;
        if (cbTipoDoc.getValue() == null || cbTipoDoc.getValue().isEmpty()) {
            errors.append("Tipo de documento es obligatorio.\n");
            validationStatusMessages.append("Tipo de documento, ");
            isValid = false;
        }
        final String numDoc = tfNumDoc.getText();
        if (numDoc.trim().isEmpty() || !reNumDoc.matcher(numDoc.trim()).matches()) {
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
        if (telefono.trim().isEmpty() || !rePhone.matcher(telefono.trim()).matches()) {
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

    private boolean validateAddressData(StringBuilder errors, StringBuilder validationStatusMessages) {
        CreditCardApplication application = getCurrentApplication();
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

    private boolean validateEmploymentData(StringBuilder errors, StringBuilder validationStatusMessages) {
        CreditCardApplication application = getCurrentApplication();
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

    private boolean validateFinancialData(StringBuilder errors, StringBuilder validationStatusMessages) {
        CreditCardApplication application = getCurrentApplication();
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
        if (cbTipoTarjeta.getValue() == null) { // Check for null CardType enum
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
            errors.append("de datos personales.\n");
            validationStatusMessages.append("Autorizar tratamiento de datos, ");
            isValid = false;
        }
        return isValid;
    }

    private boolean validateCreditAndDocuments(StringBuilder errors, StringBuilder validationStatusMessages) {
        CreditCardApplication application = getCurrentApplication();
        boolean isValid = true;
        // Validate Credit Limit
        if (application.getCreditLimit() == null || application.getCreditLimit() <= 0) {
            errors.append("Debe calcular y validar el límite de crédito.\n");
            validationStatusMessages.append("Calcular límite de crédito, ");
            isValid = false;
            creditLimitLabel.setText("Pendiente");
        } else {
            creditLimitLabel.setText(String.format("%.2f %s", application.getCreditLimit(),
                    application.getIncomeCurrency()));
        }

        // Validate Documents
        if (!areAllRequiredDocumentsAttached(application)) {
            errors.append("Debe adjuntar los documentos requeridos.\n");
            validationStatusMessages.append("Adjuntar documentos, ");
            isValid = false;
            documentsStatusLabel.setText("Pendiente");
        } else {
            documentsStatusLabel.setText("Cargados ("
                    + application.getAttachedDocuments().size() + ")");
        }
        return isValid;
    }

    private boolean areAllRequiredDocumentsAttached(CreditCardApplication app) {
        if (app.getAttachedDocuments() == null || app.getAttachedDocuments().isEmpty()) {
            return false;
        }

        final CardType cardType = app.getCardTypeRequested();
        final List<DocumentType> requiredDocs;

        if (cardType == CardType.DEBIT) {
            requiredDocs = List.of(DocumentType.IDENTIFICACION);
        } else {
            requiredDocs = List.of(DocumentType.IDENTIFICACION, DocumentType.COMPROBANTE_INGRESOS,
                DocumentType.REPORTE_CENTRAL_RIESGO);
        }

        final var attachedDocTypes = app.getAttachedDocuments().stream()
            .map(org.jala.university.domain.entity.AttachedDocument::getDocumentType)
            .collect(java.util.stream.Collectors.toSet());

        // Also, check if all documents have a size, which is a non-nullable field.
        boolean allDocsHaveSize = app.getAttachedDocuments().stream()
            .allMatch(doc -> doc.getDocumentSize() != null && doc.getDocumentSize() > 0);
        if (!allDocsHaveSize) {
            return false;
        }
        return attachedDocTypes.containsAll(requiredDocs);
    }

    private boolean validateForm() {
        currentErrors.setLength(0); // Clear previous errors
        final StringBuilder validationStatusMessages = new StringBuilder("⚠ Falta: ");
        boolean formIsValid = true;

        formIsValid &= validatePersonalData(currentErrors, validationStatusMessages);
        formIsValid &= validateAddressData(currentErrors, validationStatusMessages);
        formIsValid &= validateEmploymentData(currentErrors, validationStatusMessages);
        formIsValid &= validateFinancialData(currentErrors, validationStatusMessages);
        formIsValid &= validateCreditAndDocuments(currentErrors, validationStatusMessages);

        if (currentErrors.length() > 0) {
            verifyAndSubmitButton.setDisable(true);
            auditService.registerLog("SYSTEM", LocalDateTime.now(),
                    OperationType.APP_SUBMISSION_FAILED_VALIDATION,
                    getCurrentApplication().getRequestId().toString());
            // Update validation status label
            String finalStatus = validationStatusMessages.toString();
            if (finalStatus.endsWith(", ")) {
                finalStatus = finalStatus.substring(0, finalStatus.length() - 2);
            }
            validationStatusLabel.setText(finalStatus);
            validationStatusLabel.setStyle("-fx-text-fill: #FF6B00; -fx-font-weight: bold;"
                    + " -fx-font-size: 14px; -fx-padding: 10;");
            return false;
        }

        verifyAndSubmitButton.setDisable(false);
        validationStatusLabel.setText("✅ Formulario completo y listo para enviar.");
        validationStatusLabel.setStyle("-fx-text-fill: #008000; -fx-font-weight: bold;"
                + " -fx-font-size: 14px; -fx-padding: 10;");
        auditService.registerLog("SYSTEM", LocalDateTime.now(),
                OperationType.FORM_VALIDATION_SUCCESSFUL, getCurrentApplication().getRequestId().toString());
        return true;
    }

    private boolean validAge(final LocalDate birthDate) {
        if (birthDate == null) {
            return false;
        }
        final int years = Period.between(birthDate, LocalDate.now()).getYears();
        return years >= MIN_AGE && years <= MAX_AGE;
    }

    private void updateApplicationFromForm() {
        CreditCardApplication application = getCurrentApplication();
        // Populate CreditCardApplication with form data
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
        application.setTotalIncome(parseDoubleSafe(tfTotalIngresos.getText().split(" ")[0]));

        application.setAccountBalance(parseDoubleSafe(tfSaldoCuenta.getText()));
        application.setAccountBalanceCurrency(cbMonedaSaldo.getValue());
        application.setCardTypeRequested(cbTipoTarjeta.getValue()); // Set CardType enum value
        application.setTermsAccepted(chkTerminos.isSelected());
        application.setDataProcessingConsent(chkCentrales.isSelected());

        // Temporary fix: Assign UUIDs to userId and accountId if they are null
        if (application.getUserId() == null) {
            application.setUserId(UUID.randomUUID());
            LOGGER.warn("Assigned a new UUID to userId for application {}. "
                   + "This is a temporary fix.", application.getRequestId());
        }
        if (application.getAccountId() == null) {
            application.setAccountId(UUID.randomUUID());
            LOGGER.warn("Assigned a new UUID to accountId for application {}. "
                   + "This is a temporary fix.", application.getRequestId());
        }
        LOGGER.info("After updateApplicationFromForm - Application ID: {}, User ID: {}, Account ID: {}",
                application.getRequestId(), application.getUserId(), application.getAccountId());

        // Save the updated application state
        formularioState.setSolicitudActual(application);
    }

    @FXML
    private void onVerifyAndSubmit(final ActionEvent event) throws IOException { // Renamed from onGuardar
        CreditCardApplication application = getCurrentApplication();
        auditService.registerLog("USER", LocalDateTime.now(),
                OperationType.VERIFY_AND_SEND_BUTTON_CLICKED, application.getRequestId().toString());

        if (timeline != null) {
            timeline.stop();
        }

        updateApplicationFromForm();

        if (!validateForm()) {
            mostrarAlerta("Por favor, corrija los siguientes errores:\n" + currentErrors.toString(),
                    Alert.AlertType.ERROR);
            auditService.registerLog("SYSTEM", LocalDateTime.now(),
                    OperationType.APP_SUBMISSION_FAILED_VALIDATION,
                    application.getRequestId().toString());
            return;
        }

        // First, validate the application data
        final UpdateResultDTO validationResult = creditCardService.submitRequest(application);

        if (validationResult.success()) {
            try {
                // If validation is successful, then save the application with documents
                creditCardService.saveWithDocuments(application);

                auditService.registerLog("SYSTEM", LocalDateTime.now(),
                        OperationType.APP_DATA_SUBMITTED_SUCCESSFULLY,
                        application.getRequestId().toString());

                mostrarAlerta("Solicitud enviada con éxito.", Alert.AlertType.INFORMATION);
                resetFormState();

                sceneSwitcher.switchScene(event, CreditCardView.MAIN.getView().getFileName(),
                        "Módulo de Tarjeta de Crédito");
                auditService.registerLog("USER", LocalDateTime.now(),
                        OperationType.NAVIGATED_TO_MAIN_VIEW,
                        application.getRequestId().toString());
            } catch (Exception e) {
                LOGGER.error("Error saving application with documents for ID: {}. Reason: {}",
                        application.getRequestId(), e.getMessage(), e);
                mostrarAlerta("Error al guardar la solicitud y documentos: " + e.getMessage(),
                        Alert.AlertType.ERROR);
                auditService.registerLog("SYSTEM", LocalDateTime.now(),
                        OperationType.APP_SUBMISSION_FAILED,
                        application.getRequestId().toString());
            }
        } else {
            mostrarAlerta("Error al enviar la solicitud: " + validationResult.message(),
                    Alert.AlertType.ERROR);
            auditService.registerLog("SYSTEM", LocalDateTime.now(),
                    OperationType.APP_SUBMISSION_FAILED,
                    application.getRequestId().toString());
            LOGGER.error("Application submission failed for ID: {}. Reason: {}",
                    application.getRequestId(), validationResult.message());
        }
    }

    private void resetFormState() {
        formularioState.reset();
    }

    @FXML
    private void onCalculateCreditLimit(final ActionEvent event) throws IOException {
        CreditCardApplication application = getCurrentApplication();
        auditService.registerLog("USER", LocalDateTime.now(),
                OperationType.CREDIT_LIMIT_CONTROL_BUTTON_CLICKED, application.getRequestId().toString());

        // Save current application state before switching scene
        updateApplicationFromForm();

        sceneSwitcher.openModalAndRunCallback(event,
                CreditCardView.CREDIT_CARD.getView().getFileName(),
                "Control de Límite de Crédito",
                (CreditCardViewController controller) ->
                        controller.setCreditCardApplication(application),
                this::updateCreditLimitLabel); // Callback to update label on modal close
    }

    @FXML
    private void onUploadDocuments(final ActionEvent event) throws IOException { // Renamed from onAdjuntarDocumentos
        CreditCardApplication application = getCurrentApplication();
        auditService.registerLog("USER", LocalDateTime.now(),
                OperationType.ATTACH_DOCUMENTS_BUTTON_CLICKED, application.getRequestId().toString());

        updateApplicationFromForm();

        sceneSwitcher.openModalAndRunCallback(event,
                CreditCardView.ATTACHED_DOCUMENT.getView().getFileName(),
                "Adjuntar Documentos",
                (AttachedDocumentController controller) ->
                        controller.initData(application),
                this::updateDocumentsStatusLabel); // Callback to update label on modal close
    }

    @FXML
    private void onCancel(final ActionEvent event) throws IOException {
        auditService.registerLog("USER", LocalDateTime.now(),
                OperationType.FORM_CANCELLED, getCurrentApplication().getRequestId().toString());
        if (timeline != null) {
            timeline.stop();
        }
        resetFormState();
        sceneSwitcher.switchScene(event, CreditCardView.MAIN.getView().getFileName(),
                "Módulo de Tarjeta de Crédito");
    }

    private void mostrarAlerta(final String message, final Alert.AlertType type) {
        final Alert alert = new Alert(type);
        alert.setTitle("Validación de Formulario");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
        auditService.registerLog("SYSTEM", LocalDateTime.now(),
                OperationType.VALIDATION_ALERT_DISPLAYED, getCurrentApplication().getRequestId().toString());
    }

    // Helper methods to update status labels from other controllers
    public void updateCreditLimitLabel() {
        CreditCardApplication application = getCurrentApplication();
        if (application.getCreditLimit() != null && application.getCreditLimit() > 0) {
            creditLimitLabel.setText(String.format("%.2f %s", application.getCreditLimit(),
                    application.getIncomeCurrency()));
        } else {
            creditLimitLabel.setText("Pendiente");
        }
        validateForm(); // Re-validate to update button state and status message
    }

    public void updateDocumentsStatusLabel() {
        CreditCardApplication application = getCurrentApplication();
        if (application.getAttachedDocuments() != null
                && !application.getAttachedDocuments().isEmpty()) {
            documentsStatusLabel.setText("Cargados ("
                    + application.getAttachedDocuments().size() + ")");
        } else {
            documentsStatusLabel.setText("Pendiente");
        }
        validateForm(); // Re-validate to update button state and status message
    }
}
