package org.jala.university.presentation.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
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
import org.jala.university.ServiceFactory;
import org.jala.university.application.dto.UpdateResultDTO;
import org.jala.university.application.service.AuditService;
import org.jala.university.application.service.CreditCardService;
import org.jala.university.commons.presentation.BaseController;
import org.jala.university.domain.entity.CardType;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.entity.OperationType;
import org.jala.university.presentation.CreditCardView;
import org.jala.university.presentation.state.FormularioState;
import org.jala.university.presentation.util.SceneSwitcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Controller for the credit card application form (Formulario.fxml).
 * This class manages user input, form validation, and navigation for the credit card application process.
 */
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
    @FXML private TextField tfSaldoCuenta;
    @FXML private ComboBox<String> cbMonedaSaldo;
    @FXML private ComboBox<CardType> cbTipoTarjeta; // Changed to CardType enum
    @FXML private CheckBox chkTerminos;
    @FXML private CheckBox chkCentrales;

    // Control Buttons and Labels
    @FXML private Button btnGuardar;
    @FXML private Label lblTimer;
    @FXML private Label lblMensaje;
    @FXML private Label lblStatus;

    // Timer related fields
    private Timeline timeline;
    private int secondsLeft = TIMER_SECONDS;

    // Regex patterns for validation
    private final Pattern reOnlyLetters = Pattern.compile("^[A-Za-zÀ-ÿ\\s]+$");
    private final Pattern reNumDoc = Pattern.compile("^\\d{1,10}$");
    private final Pattern rePhone = Pattern.compile("^\\+\\d{4,15}$");
    private final Pattern reCp = Pattern.compile("^\\d{4,11}$");
    private final Pattern reDecimal = Pattern.compile("^\\d+(\\.\\d+)?$");

    private CreditCardApplication application;
    private final AuditService auditService;
    private CreditCardService creditCardService;

    /**
     * Constructs a {@code FormularioController}.
     * Initializes the {@link AuditService} using the {@link ServiceFactory}.
     */
    public FormularioController() {
        this.auditService = ServiceFactory.getAuditService();
    }

    /**
     * Initializes the controller. This method is automatically called after the FXML file has been loaded.
     * It sets up spinner value factories, default selections for combo boxes, adds listeners for validation,
     * starts the inactivity timer, and performs initial calculations and form validation.
     */
    @FXML
    public void initialize() {
        this.application = ServiceFactory.getCreditCardApplication();
        this.creditCardService = ServiceFactory.getCreditCardService();
        auditService.registerLog("SYSTEM", LocalDateTime.now(),
                OperationType.FORM_INITIALIZED, application.getRequestId().toString());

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
            if (application != null) {
                application.setCardTypeRequested(newV);
                FormularioState.getInstance().setSolicitudActual(application);
            }
        });

        // Start inactivity timer
        startTimer();

        // Load state if available
        CreditCardApplication savedApplication = FormularioState.getInstance().getSolicitudActual();
        if (savedApplication != null) {
            application = savedApplication;
            // Populate fields from savedApplication
            cbTipoDoc.setValue(String.valueOf(application.getDocumentType()));
            tfNumDoc.setText(String.valueOf(application.getDocumentNumber()));
            tfNombre.setText(String.valueOf(application.getFullName()));
            dpFechaNac.setValue(application.getDateOfBirth());
            tfPaisNac.setText(String.valueOf(application.getCountryOfBirth()));
            cbEstadoCivil.setValue(String.valueOf(application.getMaritalStatus()));
            tfTelefono.setText(String.valueOf(application.getPhoneNumber()));
            tfRefNombre.setText(String.valueOf(application.getReferenceName()));
            tfRefParentesco.setText(String.valueOf(application.getReferenceRelationship()));
            tfTelefonoRef.setText(String.valueOf(application.getReferencePhoneNumber()));

            tfDirPais.setText(String.valueOf(application.getAddressCountry()));
            tfDirCiudad.setText(String.valueOf(application.getAddressCity()));
            tfDirCp.setText(String.valueOf(application.getAddressZipCode()));
            tfDirCalle.setText(String.valueOf(application.getAddressStreet()));
            tfDirNumero.setText(String.valueOf(application.getAddressNumber()));
            tfDirZona.setText(String.valueOf(application.getAddressZone()));
            cbVivienda.setValue(String.valueOf(application.getHousingType()));

            cbSituacion.setValue(String.valueOf(application.getEmploymentStatus()));
            tfEmpresa.setText(String.valueOf(application.getCompanyName()));
            tfCargo.setText(String.valueOf(application.getPosition()));
            spAntiguedad.getValueFactory().setValue(application.getEmploymentTenureMonths());
            cbContrato.setValue(String.valueOf(application.getContractType()));
            tfIngreso.setText(String.valueOf(application.getMonthlyIncome()));
            String incomeCurrency = application.getIncomeCurrency();
            cbMoneda.setValue(incomeCurrency);
            tfOtrosIngresos.setText(String.valueOf(application.getOtherIncome()));
            tfTotalIngresos.setText(String.format("%.2f %s", application.getTotalIncome(), incomeCurrency));

            tfSaldoCuenta.setText(String.valueOf(application.getAccountBalance()));
            cbMonedaSaldo.setValue(String.valueOf(application.getAccountBalanceCurrency()));
            cbTipoTarjeta.setValue(application.getCardTypeRequested()); // Set CardType enum value
            chkTerminos.setSelected(application.isTermsAccepted());
            chkCentrales.setSelected(application.isDataProcessingConsent());
        }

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

    /**
     * Sets the first item as selected in a ComboBox if it's not null.
     * @param <T> The type of the items in the ComboBox.
     * @param comboBox The ComboBox to set the default selection for.
     */
    private <T> void setDefaultComboBoxSelection(final ComboBox<T> comboBox) {
        if (comboBox != null && !comboBox.getItems().isEmpty()) {
            comboBox.getSelectionModel().selectFirst();
        }
    }

    /**
     * Starts a countdown timer for form completion. If the timer runs out,
     * the form fields are disabled, and a timeout message is displayed.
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
                application.getRequestId().toString());
    }

    /**
     * Handles the event when the form timer runs out. Disables form fields and displays a message.
     */
    private void onTimeout() {
        lblMensaje.setText("Tiempo agotado. Solicitud marcada como inatendida.");
        btnGuardar.setDisable(true);
        disableAll(true);
        auditService.registerLog("SYSTEM", LocalDateTime.now(), OperationType.FORM_TIMEOUT,
                application.getRequestId().toString());
        LOGGER.warn("Form timeout for application ID: {}", application.getRequestId());
    }

    /**
     * Disables or enables all input fields and controls on the form.
     *
     * @param value {@code true} to disable all fields, {@code false} to enable them.
     */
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
        auditService.registerLog("SYSTEM", LocalDateTime.now(),
                OperationType.FORM_FIELDS_DISABLED, application.getRequestId().toString());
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
        btnGuardar.setDisable(!editable);
    }

    /**
     * Recalculates the total income based on monthly income and other incomes.
     * The result is displayed in the {@code tfTotalIngresos} field.
     */
    private void recalcTotal() {
        final double monthlyIncome = parseDoubleSafe(tfIngreso.getText());
        final double otherIncome = parseDoubleSafe(tfOtrosIngresos.getText());
        final double total = monthlyIncome + otherIncome;
        final String currency = (cbMoneda != null && cbMoneda.getValue() != null)
                ? cbMoneda.getValue() : "";
        tfTotalIngresos.setText(String.format("%.2f %s", total, currency));
        auditService.registerLog("SYSTEM", LocalDateTime.now(),
                OperationType.TOTAL_INCOME_RECALCULATED, application.getRequestId().toString());
    }

    /**
     * Safely parses a string to a double. Returns 0.0 if parsing fails or the string is empty/null.
     *
     * @param s The string to parse.
     * @return The parsed double value, or 0.0 if parsing is unsuccessful.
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
                    application.getRequestId().toString());
            LOGGER.error("Error parsing string to double: '{}'. Returning 0.0. Error: {}",
                    s, e.getMessage(), e);
            return 0.0;
        }
    }

    /**
     * Validates all fields in the form and updates the UI with error messages if any.
     *
     * @return {@code true} if the form is valid, {@code false} otherwise.
     */
    private boolean validateForm() {
        lblMensaje.setText("");
        final StringBuilder errors = new StringBuilder();

        validatePersonalData(errors);
        validateAddressData(errors);
        validateEmploymentData(errors);
        validateFinancialData(errors);
        validateDocumentAndCreditLimitData(errors); // This now only validates the credit limit

        if (errors.length() > 0) {
            lblMensaje.setText(errors.toString());
            btnGuardar.setDisable(true);
            auditService.registerLog("SYSTEM", LocalDateTime.now(),
                    OperationType.APP_SUBMISSION_FAILED_VALIDATION,
                    application.getRequestId().toString());
            // LOGGER.warn("Form validation failed for application ID {}. Errors: \n{}",
            //        application.getRequestId(), errors.toString().trim());
            return false;
        }

        lblMensaje.setText("");
        btnGuardar.setDisable(false);
        auditService.registerLog("SYSTEM", LocalDateTime.now(),
                OperationType.FORM_VALIDATION_SUCCESSFUL, application.getRequestId().toString());
        return true;
    }

    private void validatePersonalData(final StringBuilder errors) {
        if (cbTipoDoc.getValue() == null || cbTipoDoc.getValue().isEmpty()) {
            errors.append("Tipo de documento es obligatorio.\n");
        }
        final String numDoc = String.valueOf(tfNumDoc.getText());
        if (numDoc.trim().isEmpty() || !reNumDoc.matcher(numDoc.trim()).matches()) {
            errors.append("Número de documento inválido (solo dígitos, máx 10).\n");
        }
        if (String.valueOf(tfNombre.getText()).trim().isEmpty()
                || !reOnlyLetters.matcher(tfNombre.getText().trim()).matches()) {
            errors.append("Nombre inválido (solo letras y espacios).\n");
        }
        final LocalDate nac = dpFechaNac.getValue();
        if (nac == null || !validAge(nac)) {
            errors.append("Fecha de nacimiento inválida: debe tener entre 18 y 100 años.\n");
        }
        if (String.valueOf(tfPaisNac.getText()).trim().isEmpty()) {
            errors.append("País de nacimiento es obligatorio.\n");
        }
        if (cbEstadoCivil.getValue() == null || cbEstadoCivil.getValue().isEmpty()) {
            errors.append("Estado civil es obligatorio.\n");
        }
        final String telefono = String.valueOf(tfTelefono.getText());
        if (telefono.trim().isEmpty() || !rePhone.matcher(telefono.trim()).matches()) {
            errors.append("Teléfono móvil inválido. Debe incluir '+' y prefijo (ej. +5917...).\n");
        }
        if (String.valueOf(tfRefNombre.getText()).trim().isEmpty()) {
            errors.append("Nombre de referencia es obligatorio.\n");
        }
        if (String.valueOf(tfRefParentesco.getText()).trim().isEmpty()) {
            errors.append("Parentesco de referencia es obligatorio.\n");
        }
        final String telefonoRef = String.valueOf(tfTelefonoRef.getText());
        if (telefonoRef.trim().isEmpty()
                || !rePhone.matcher(telefonoRef.trim()).matches()) {
            errors.append("Teléfono de referencia inválido. Debe incluir '+' y prefijo.\n");
        }
    }

    private void validateAddressData(final StringBuilder errors) {
        if (tfDirPais.getText().trim().isEmpty()) {
            errors.append("País de dirección es obligatorio.\n");
        }
        if (tfDirCiudad.getText().trim().isEmpty()) {
            errors.append("Ciudad de dirección es obligatoria.\n");
        }
        if (tfDirCp.getText().trim().isEmpty()
                || !reCp.matcher(tfDirCp.getText().trim()).matches()) {
            errors.append("Código postal inválido (4-11 dígitos).\n");
        }
        if (tfDirCalle.getText().trim().isEmpty()) {
            errors.append("Calle de dirección es obligatoria.\n");
        }
        if (tfDirNumero.getText().trim().isEmpty()) {
            errors.append("Número de dirección es obligatorio.\n");
        }
        if (tfDirZona.getText().trim().isEmpty()) {
            errors.append("Zona de dirección es obligatoria.\n");
        }
        if (cbVivienda.getValue() == null || cbVivienda.getValue().isEmpty()) {
            errors.append("Tipo de vivienda es obligatorio.\n");
        }
    }

    private void validateEmploymentData(final StringBuilder errors) {
        if (cbSituacion.getValue() == null || cbSituacion.getValue().isEmpty()) {
            errors.append("Situación laboral es obligatoria.\n");
        }
        if (tfEmpresa.getText().trim().isEmpty()) {
            errors.append("Nombre de empresa es obligatorio.\n");
        }
        if (tfCargo.getText().trim().isEmpty()) {
            errors.append("Cargo actual es obligatorio.\n");
        }
        if (spAntiguedad.getValue() == null || spAntiguedad.getValue() < 0) {
            errors.append("Antigüedad laboral inválida.\n");
        }
        if (cbContrato.getValue() == null || cbContrato.getValue().isEmpty()) {
            errors.append("Tipo de contrato es obligatorio.\n");
        }
        if (tfIngreso.getText().trim().isEmpty()
                || !reDecimal.matcher(tfIngreso.getText().trim()).matches()
                || parseDoubleSafe(tfIngreso.getText()) < 0) {
            errors.append("Ingreso mensual inválido (debe ser >= 0).\n");
        }
        if (cbMoneda.getValue() == null || cbMoneda.getValue().isEmpty()) {
            errors.append("Moneda de ingreso es obligatoria.\n");
        }
        if (!tfOtrosIngresos.getText().trim().isBlank()
                && (!reDecimal.matcher(tfOtrosIngresos.getText().trim()).matches()
                || parseDoubleSafe(tfOtrosIngresos.getText()) < 0)) {
            errors.append("Otros ingresos inválidos.\n");
        }
        if (tfTotalIngresos.getText().trim().isEmpty()) {
            errors.append("Total ingresos es obligatorio.\n");
        }
    }

    private void validateFinancialData(final StringBuilder errors) {
        if (tfSaldoCuenta.getText().trim().isEmpty()
                || !reDecimal.matcher(tfSaldoCuenta.getText().trim()).matches()
                || parseDoubleSafe(tfSaldoCuenta.getText()) < 0) {
            errors.append("Saldo de cuenta inválido (debe ser >= 0).\n");
        }
        if (cbMonedaSaldo.getValue() == null || cbMonedaSaldo.getValue().isEmpty()) {
            errors.append("Moneda del balance es obligatoria.\n");
        }
        if (cbTipoTarjeta.getValue() == null) { // Check for null CardType enum
            errors.append("Tipo de tarjeta solicitada es obligatoria.\n");
        }
        if (!chkTerminos.isSelected()) {
            errors.append("Debe aceptar los términos y condiciones del crédito.\n");
        }
        if (!chkCentrales.isSelected()) {
            errors.append("Debe autorizar la consulta de centrales de riesgo y tratamiento de datos personales.\n");
        }
    }

    private void validateDocumentAndCreditLimitData(final StringBuilder errors) {
        // This validation is now handled in the AttachedDocumentController
        // and the CreditCardViewController, so this method is intentionally left empty.

        // We only validate the credit limit here, as it is part of this form's responsibility.
        if (application.getCreditLimit() <= 0) {
            errors.append("Debe calcular y validar el límite de crédito.\n");
        }
    }

    private void updateApplicationFromForm() {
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

        // Save the updated application state
        FormularioState.getInstance().setSolicitudActual(application);
    }

    /**
     * Validates if the given birth date results in an age within the acceptable range (18-100 years).
     *
     * @param birthDate The {@link LocalDate} representing the date of birth.
     * @return {@code true} if the age is valid, {@code false} otherwise.
     */
    private boolean validAge(final LocalDate birthDate) {
        if (birthDate == null) {
            return false;
        }
        final int years = Period.between(birthDate, LocalDate.now()).getYears();
        return years >= MIN_AGE && years <= MAX_AGE;
    }

    /**
     * Handles the action when the "Guardar" (Save) button is clicked.
     * Populates the {@link CreditCardApplication} object with current form data,
     * performs final validation, and then navigates to the main view.
     *
     * @param event The {@link ActionEvent} triggered by the button click.
     * @throws IOException If the FXML file for the main view cannot be loaded.
     */
    @FXML
    private void onGuardar(final ActionEvent event) throws IOException {
        auditService.registerLog("USER", LocalDateTime.now(),
                OperationType.VERIFY_AND_SEND_BUTTON_CLICKED, application.getRequestId().toString());

        if (timeline != null) {
            timeline.stop();
        }

        updateApplicationFromForm();

        if (!validateForm()) {
            mostrarAlerta("Por favor, corrija los siguientes errores:\n" + lblMensaje.getText(),
                    Alert.AlertType.ERROR);
            auditService.registerLog("SYSTEM", LocalDateTime.now(),
                    OperationType.APP_SUBMISSION_FAILED_VALIDATION,
                    application.getRequestId().toString());
            // LOGGER.warn("Application submission failed due to validation errors for application ID: {}",
            //        application.getRequestId(), errors.toString().trim());
            return;
        }

        final UpdateResultDTO submissionResult = creditCardService.submitRequest(application);

        if (submissionResult.success()) {
            auditService.registerLog("SYSTEM", LocalDateTime.now(),
                    OperationType.APP_DATA_SUBMITTED_SUCCESSFULLY,
                    application.getRequestId().toString());

            mostrarAlerta("Solicitud enviada con éxito.", Alert.AlertType.INFORMATION);
            resetFormState();

            SceneSwitcher.switchScene(event, CreditCardView.MAIN.getView().getFileName(),
                    "Módulo de Tarjeta de Crédito");
            auditService.registerLog("USER", LocalDateTime.now(),
                    OperationType.NAVIGATED_TO_MAIN_VIEW,
                    application.getRequestId().toString());
        } else {
            mostrarAlerta("Error al enviar la solicitud: " + submissionResult.message(),
                    Alert.AlertType.ERROR);
            auditService.registerLog("SYSTEM", LocalDateTime.now(),
                    OperationType.APP_SUBMISSION_FAILED,
                    application.getRequestId().toString());
            LOGGER.error("Application submission failed for ID: {}. Reason: {}",
                    application.getRequestId(), submissionResult.message());
        }
    }

    private void resetFormState() {
        FormularioState.getInstance().reset();
        ServiceFactory.resetCreditCardApplication();
    }

    /**
     * Handles the action when the "Credit Limit Control" button is clicked.
     * Switches the scene to the credit limit control view.
     *
     * @param event The {@link ActionEvent} triggered by the button click.
     * @throws IOException If the FXML file for the credit limit control view cannot be loaded.
     */
    @FXML
    private void onCreditLimitControl(final ActionEvent event) throws IOException {
        auditService.registerLog("USER", LocalDateTime.now(),
                OperationType.CREDIT_LIMIT_CONTROL_BUTTON_CLICKED, application.getRequestId().toString());

        // Save current application state before switching scene
        updateApplicationFromForm();

        SceneSwitcher.switchScene(event, CreditCardView.CREDIT_CARD.getView().getFileName(),
                "Control de Límite de Crédito");
    }

    /**
     * Handles the action when the "Adjuntar Documentos" (Attach Documents) button is clicked.
     * Switches the scene to the attached documents view.
     *
     * @param event The {@link ActionEvent} triggered by the button click.
     * @throws IOException If the FXML file for the attached documents view cannot be loaded.
     */
    @FXML
    private void onAdjuntarDocumentos(final ActionEvent event) throws IOException {
        auditService.registerLog("USER", LocalDateTime.now(),
                OperationType.ATTACH_DOCUMENTS_BUTTON_CLICKED, application.getRequestId().toString());

        updateApplicationFromForm();

        SceneSwitcher.switchScene(event, CreditCardView.ATTACHED_DOCUMENT.getView().getFileName(),
                "Adjuntar Documentos");
    }

    /**
     * Displays an alert dialog to the user.
     *
     * @param message The message to display in the alert.
     * @param type The {@link Alert.AlertType} of the alert (e.g., ERROR, INFORMATION).
     */
    private void mostrarAlerta(final String message, final Alert.AlertType type) {
        final Alert alert = new Alert(type);
        alert.setTitle("Validación de Formulario");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
        auditService.registerLog("SYSTEM", LocalDateTime.now(),
                OperationType.VALIDATION_ALERT_DISPLAYED, application.getRequestId().toString());
    }
}
