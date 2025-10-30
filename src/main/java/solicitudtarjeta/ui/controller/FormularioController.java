package solicitudtarjeta.ui.controller;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.Duration;

import java.time.LocalDate;
import java.time.Period;
import java.util.regex.Pattern;

public class FormularioController {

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
    @FXML private TextField tfDirPais, tfDirCiudad, tfDirCp, tfDirCalle, tfDirNumero, tfDirZona;
    @FXML private ComboBox<String> cbVivienda;

    // Laboral
    @FXML private ComboBox<String> cbSituacion;
    @FXML private TextField tfEmpresa, tfCargo;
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
    @FXML private CheckBox chkTerminos, chkCentrales;

    @FXML private Button btnGuardar;
    @FXML private Label lblTimer;
    @FXML private Label lblMensaje, lblStatus;

    // timer
    private Timeline timeline;
    private int secondsLeft = 15 * 60;

    // regex
    private final Pattern reOnlyLetters = Pattern.compile("^[A-Za-zÀ-ÿ\\s]+$");
    private final Pattern reNumDoc = Pattern.compile("^\\d{1,10}$");
    private final Pattern rePhone = Pattern.compile("^\\+\\d{4,15}$");
    private final Pattern reEmail = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private final Pattern reCp = Pattern.compile("^\\d{4,11}$");
    private final Pattern reDecimal = Pattern.compile("^\\d+(\\.\\d+)?$");

    @FXML
    public void initialize() {
        // initialize spinners
        spAntiguedad.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 600, 0));

        // set defaults (optional)
        if (cbTipoDoc != null) cbTipoDoc.getSelectionModel().selectFirst();
        if (cbEstadoCivil != null) cbEstadoCivil.getSelectionModel().selectFirst();
        if (cbVivienda != null) cbVivienda.getSelectionModel().selectFirst();
        if (cbSituacion != null) cbSituacion.getSelectionModel().selectFirst();
        if (cbContrato != null) cbContrato.getSelectionModel().selectFirst();
        if (cbMoneda != null) cbMoneda.getSelectionModel().selectFirst();
        if (cbMonedaSaldo != null) cbMonedaSaldo.getSelectionModel().selectFirst();
        if (cbTipoTarjeta != null) cbTipoTarjeta.getSelectionModel().selectFirst();

        // listeners to validate
        tfNumDoc.textProperty().addListener((o, oldV, newV) -> validateForm());
        tfNombre.textProperty().addListener((o, oldV, newV) -> validateForm());
        dpFechaNac.valueProperty().addListener((o, oldV, newV) -> validateForm());
        tfTelefono.textProperty().addListener((o, oldV, newV) -> validateForm());
        tfTelefonoRef.textProperty().addListener((o, oldV, newV) -> validateForm());
        tfDirCp.textProperty().addListener((o, oldV, newV) -> validateForm());
        tfIngreso.textProperty().addListener((o, oldV, newV) -> { recalcTotal(); validateForm(); });
        tfOtrosIngresos.textProperty().addListener((o, oldV, newV) -> { recalcTotal(); validateForm(); });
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
            int m = secondsLeft / 60;
            int s = secondsLeft % 60;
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

    private void disableAll(boolean value) {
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

    private double parseDoubleSafe(String s) {
        try {
            if (s == null || s.isBlank()) return 0.0;
            return Double.parseDouble(s.trim());
        } catch (Exception e) { return 0.0; }
    }

    private boolean validateForm() {
        lblMensaje.setText("");

        if (!reNumDoc.matcher(tfNumDoc.getText().trim()).matches()) {
            lblMensaje.setText("Número de documento inválido (solo dígitos, máx 10).");
            btnGuardar.setDisable(true); return false;
        }
        if (!reOnlyLetters.matcher(tfNombre.getText().trim()).matches()) {
            lblMensaje.setText("Nombre inválido (solo letras y espacios).");
            btnGuardar.setDisable(true); return false;
        }

        LocalDate nac = dpFechaNac.getValue();
        if (nac == null || !validAge(nac)) {
            lblMensaje.setText("Fecha inválida: debe tener entre 18 y 100 años.");
            btnGuardar.setDisable(true); return false;
        }

        if (!rePhone.matcher(tfTelefono.getText().trim()).matches()) {
            lblMensaje.setText("Teléfono inválido. Debe incluir '+' y prefijo (ej. +5917...).");
            btnGuardar.setDisable(true); return false;
        }
        if (!rePhone.matcher(tfTelefonoRef.getText().trim()).matches()) {
            lblMensaje.setText("Teléfono referencia inválido. Debe incluir '+' y prefijo.");
            btnGuardar.setDisable(true); return false;
        }
        if (!reCp.matcher(tfDirCp.getText().trim()).matches()) {
            lblMensaje.setText("Código postal inválido (4-11 dígitos).");
            btnGuardar.setDisable(true); return false;
        }
        if (!reDecimal.matcher(tfIngreso.getText().trim()).matches()) {
            lblMensaje.setText("Ingreso mensual inválido (debe ser >= 0).");
            btnGuardar.setDisable(true); return false;
        }
        if (!tfOtrosIngresos.getText().trim().isBlank() &&
                !reDecimal.matcher(tfOtrosIngresos.getText().trim()).matches()) {
            lblMensaje.setText("Otros ingresos inválidos.");
            btnGuardar.setDisable(true); return false;
        }
        if (!chkTerminos.isSelected() || !chkCentrales.isSelected()) {
            lblMensaje.setText("Debes aceptar los términos y el tratamiento de datos.");
            btnGuardar.setDisable(true); return false;
        }

        lblMensaje.setText("");
        btnGuardar.setDisable(false);
        return true;
    }

    private boolean validAge(LocalDate nac) {
        if (nac == null) return false;
        int years = Period.between(nac, LocalDate.now()).getYears();
        return years >= 18 && years <= 100;
    }

    @FXML
    private void onGuardar() {
        if (timeline != null) timeline.stop();
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Solicitud");
        a.setHeaderText("Formulario guardado");
        a.setContentText("Solicitud guardada correctamente. Avanza al siguiente paso.");
        a.showAndWait();
        disableAll(true);
        btnGuardar.setDisable(true);
    }
}
