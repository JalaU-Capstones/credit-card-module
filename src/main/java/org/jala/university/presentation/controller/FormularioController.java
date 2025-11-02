package org.jala.university.presentation.controller;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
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
import org.jala.university.commons.presentation.BaseController;
import org.jala.university.commons.presentation.ViewSwitcher;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.presentation.CreditCardView;

import java.time.LocalDate;
import java.time.Period;
import java.util.UUID;
import java.util.regex.Pattern;

public final class FormularioController extends BaseController {
    private static final int SECONDS_PER_MINUTE = 60;
    private static final int TIMER_MINUTES = 15;
    private static final int TIMER_SECONDS = TIMER_MINUTES * SECONDS_PER_MINUTE;
    private static final int SPINNER_MAX_ANTIQUITY = 60;
    private static final int MIN_AGE = 18;
    private static final int MAX_AGE = 100;

    // Personal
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

    // Direccion
    @FXML private TextField tfDirPais;
    @FXML private TextField tfDirCiudad;
    @FXML private TextField tfDirCp;
    @FXML private TextField tfDirCalle;
    @FXML private TextField tfDirNumero;
    @FXML private TextField tfDirZona;
    @FXML private ComboBox<String> cbVivienda;

    // Laboral
    @FXML private ComboBox<String> cbSituacion;
    @FXML private TextField tfEmpresa;
    @FXML private TextField tfCargo;
    @FXML private Spinner<Integer> spAntiguedad;
    @FXML private ComboBox<String> cbContrato;
    @FXML private TextField tfIngreso;
    @FXML private ComboBox<String> cbMoneda;
    @FXML private TextField tfOtrosIngresos;
    @FXML private TextField tfTotalIngresos;

    // Financieros
    @FXML private TextField tfSaldoCuenta;
    @FXML private ComboBox<String> cbMonedaSaldo;
    @FXML private ComboBox<String> cbTipoTarjeta;
    @FXML private CheckBox chkTerminos;
    @FXML private CheckBox chkCentrales;

    @FXML private Button btnGuardar;
    @FXML private Label lblTimer;
    @FXML private Label lblMensaje;
    @FXML private Label lblStatus;

    // timer
    private Timeline timeline;
    private int secondsLeft = TIMER_SECONDS;

    // regex
    private final Pattern reOnlyLetters = Pattern.compile("^[A-Za-zÀ-ÿ\\s]+$");
    private final Pattern reNumDoc = Pattern.compile("^\\d{1,10}$");
    private final Pattern rePhone = Pattern.compile("^\\+\\d{4,15}$");
    private final Pattern reEmail = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private final Pattern reCp = Pattern.compile("^\\d{4,11}$");
    private final Pattern reDecimal = Pattern.compile("^\\d+(\\.\\d+)?$");

    private CreditCardApplication application;

    @FXML
    public void initialize() {
        this.application = ServiceFactory.getCreditCardApplication();

        // initialize spinners
        spAntiguedad.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, SPINNER_MAX_ANTIQUITY, 0));

        // set defaults (optional)
        if (cbTipoDoc != null) {
            cbTipoDoc.getSelectionModel().selectFirst();
        }
        if (cbEstadoCivil != null) {
            cbEstadoCivil.getSelectionModel().selectFirst();
        }
        if (cbVivienda != null) {
            cbVivienda.getSelectionModel().selectFirst();
        }
        if (cbSituacion != null) {
            cbSituacion.getSelectionModel().selectFirst();
        }
        if (cbContrato != null) {
            cbContrato.getSelectionModel().selectFirst();
        }
        if (cbMoneda != null) {
            cbMoneda.getSelectionModel().selectFirst();
        }
        if (cbMonedaSaldo != null) {
            cbMonedaSaldo.getSelectionModel().selectFirst();
        }
        if (cbTipoTarjeta != null) {
            cbTipoTarjeta.getSelectionModel().selectFirst();
        }

        // listeners to validate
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

        // start timer
        startTimer();

        // initial calc
        recalcTotal();
        validateForm();
    }

    private void startTimer() {
        lblStatus.setText("Completa en 15 minutos");
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), ev -> {
            secondsLeft--;
            if (secondsLeft <= 0) {
                timeline.stop();
                onTimeout();
            }
            int m = secondsLeft / SECONDS_PER_MINUTE;
            int s = secondsLeft % SECONDS_PER_MINUTE;
            lblTimer.setText(String.format("Tiempo restante: %02d:%02d", m, s));
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private void onTimeout() {
        lblMensaje.setText("Tiempo agotado. Solicitud marcada como inatendida.");
        btnGuardar.setDisable(true);
        disableAll(true);
    }

    private void disableAll(final boolean value) {
        tfNumDoc.setDisable(value);
        tfNombre.setDisable(value);
        dpFechaNac.setDisable(value);
        tfTelefono.setDisable(value);
        tfTelefonoRef.setDisable(value);
        tfIngreso.setDisable(value);
        tfOtrosIngresos.setDisable(value);
        chkTerminos.setDisable(value);
        chkCentrales.setDisable(value);
    }

    private void recalcTotal() {
        double a = parseDoubleSafe(tfIngreso.getText());
        double b = parseDoubleSafe(tfOtrosIngresos.getText());
        double total = a + b;
        String moneda = (cbMoneda != null && cbMoneda.getValue() != null) ? cbMoneda.getValue() : "";
        tfTotalIngresos.setText(String.format("%.2f %s", total, moneda));
    }

    private double parseDoubleSafe(final String s) {
        try {
            if (s == null || s.isBlank()) {
                return 0.0;
            }
            return Double.parseDouble(s.trim());
        } catch (Exception e) {
            return 0.0;
        }
    }

    private boolean validateForm() {
        lblMensaje.setText("");

        if (!reNumDoc.matcher(tfNumDoc.getText().trim()).matches()) {
            lblMensaje.setText("Número de documento inválido (solo dígitos, máx 10).");
            btnGuardar.setDisable(true);
            return false;
        }
        if (!reOnlyLetters.matcher(tfNombre.getText().trim()).matches()) {
            lblMensaje.setText("Nombre inválido (solo letras y espacios).");
            btnGuardar.setDisable(true);
            return false;
        }

        LocalDate nac = dpFechaNac.getValue();
        if (nac == null || !validAge(nac)) {
            lblMensaje.setText("Fecha inválida: debe tener entre 18 y 100 años.");
            btnGuardar.setDisable(true);
            return false;
        }

        if (!rePhone.matcher(tfTelefono.getText().trim()).matches()) {
            lblMensaje.setText("Teléfono inválido. Debe incluir '+' y prefijo (ej. +5917...).");
            btnGuardar.setDisable(true);
            return false;
        }
        if (!rePhone.matcher(tfTelefonoRef.getText().trim()).matches()) {
            lblMensaje.setText("Teléfono referencia inválido. Debe incluir '+' y prefijo.");
            btnGuardar.setDisable(true);
            return false;
        }
        if (!reCp.matcher(tfDirCp.getText().trim()).matches()) {
            lblMensaje.setText("Código postal inválido (4-11 dígitos).");
            btnGuardar.setDisable(true);
            return false;
        }
        if (!reDecimal.matcher(tfIngreso.getText().trim()).matches()) {
            lblMensaje.setText("Ingreso mensual inválido (debe ser >= 0).");
            btnGuardar.setDisable(true);
            return false;
        }
        if (!tfOtrosIngresos.getText().trim().isBlank()
                && !reDecimal.matcher(tfOtrosIngresos.getText().trim()).matches()) {
            lblMensaje.setText("Otros ingresos inválidos.");
            btnGuardar.setDisable(true);
            return false;
        }
        if (!chkTerminos.isSelected() || !chkCentrales.isSelected()) {
            lblMensaje.setText("Debes aceptar los términos y el tratamiento de datos.");
            btnGuardar.setDisable(true);
            return false;
        }

        lblMensaje.setText("");
        btnGuardar.setDisable(false);
        return true;
    }

    private boolean validAge(final LocalDate nac) {
        if (nac == null) {
            return false;
        }
        int years = Period.between(nac, LocalDate.now()).getYears();
        return years >= MIN_AGE && years <= MAX_AGE;
    }

    @FXML
    private void onGuardar() {
        if (timeline != null) {
            timeline.stop();
        }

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
        application.setTotalIncome(parseDoubleSafe(tfTotalIngresos.getText().split(" ")[0])); // Assuming format "X.XX CURRENCY"

        application.setAccountBalance(parseDoubleSafe(tfSaldoCuenta.getText()));
        application.setAccountBalanceCurrency(cbMonedaSaldo.getValue());
        application.setCardTypeRequested(cbTipoTarjeta.getValue());
        application.setTermsAccepted(chkTerminos.isSelected());
        application.setDataProcessingConsent(chkCentrales.isSelected());

        // Set placeholder IDs for now
        application.setAccountId(UUID.randomUUID());
        application.setUserId(UUID.randomUUID());

        application.setFormComplete(true);
        ViewSwitcher.switchTo(CreditCardView.ATTACHED_DOCUMENT.getView());
    }
}
