package org.jala.university.presentation.controller;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import org.jala.university.ServiceFactory;
import org.jala.university.application.dto.AttachedDocumentDto;
import org.jala.university.application.dto.UpdateResultDTO;
import org.jala.university.application.service.AttachedDocumentService;
import org.jala.university.application.service.AuditService;
import org.jala.university.application.service.CreditCardService;
import org.jala.university.application.validation.DocumentValidationFactory;
import org.jala.university.application.validation.DocumentValidationStrategy;
import org.jala.university.commons.presentation.BaseController;
import org.jala.university.domain.entity.CardType;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.entity.DocumentType;
import org.jala.university.domain.entity.OperationType;
import org.jala.university.presentation.CreditCardView;
import org.jala.university.presentation.util.SceneSwitcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Controller for the document attachment view.
 */
public final class AttachedDocumentController extends BaseController implements Initializable {
    private static final Logger LOGGER = LoggerFactory.getLogger(AttachedDocumentController.class);
    private static final long MAX_SIZE_FILE = 5 * 1024 * 1024;

    @FXML
    private VBox seccionIdentificacion;
    @FXML
    private VBox seccionComprobante;
    @FXML
    private VBox seccionReporte;
    @FXML
    private Label lblIdentificacion;
    @FXML
    private Label lblComprobante;
    @FXML
    private Label lblReporte;

    // FXML buttons for document upload/replace
    @FXML private Button btnUploadIdentificacion;
    @FXML private Button btnReplaceIdentificacion;
    @FXML private Button btnUploadComprobante;
    @FXML private Button btnReplaceComprobante;
    @FXML private Button btnUploadReporte;
    @FXML private Button btnReplaceReporte;

    @FXML
    private Button btnGuardarContinuar;

    private File identificacionFile;
    private File comprobanteFile;
    private File reporteFile;

    private final AttachedDocumentService attachedDocumentService;
    private final CreditCardService creditCardService;
    private final CreditCardApplication creditCardApplication;
    private final AuditService auditService;

    /**
     * Constructs an AttachedDocumentController.
     */
    public AttachedDocumentController() {
        this.attachedDocumentService = ServiceFactory.getAttachedDocumentService();
        this.creditCardApplication = ServiceFactory.getCreditCardApplication();
        this.creditCardService = ServiceFactory.getCreditCardService();
        this.auditService = ServiceFactory.getAuditService();
    }

    @Override
    public void initialize(final URL url, final ResourceBundle resourceBundle) {
        configurarSeccionesPorSolicitud();
        validarBotonGuardarYContinuar();

        if (creditCardApplication.isEnviada()) {
            setFormEditable(false);
            mostrarAlerta("Esta solicitud ya fue enviada y no puede ser modificada.", Alert.AlertType.INFORMATION);
        } else {
            setFormEditable(true);
        }
    }

    private void configurarSeccionesPorSolicitud() {
        final CardType cardType = creditCardApplication.getCardTypeRequested();
        final boolean isDebit = cardType == CardType.DEBIT;

        seccionComprobante.setVisible(!isDebit);
        seccionReporte.setVisible(!isDebit);
        seccionComprobante.setManaged(!isDebit);
        seccionReporte.setManaged(!isDebit);
    }

    @FXML
    private void onSubirIdentificacion() {
        if (creditCardApplication.isEnviada()) {
            mostrarAlerta("Esta solicitud ya fue enviada y no puede ser modificada.", Alert.AlertType.WARNING);
            return;
        }
        identificacionFile = seleccionarArchivo("Documento de Identificacion",
                lblIdentificacion, btnReplaceIdentificacion);
        validarBotonGuardarYContinuar();
    }

    @FXML
    private void onReemplazarIdentificacion() {
        if (creditCardApplication.isEnviada()) {
            mostrarAlerta("Esta solicitud ya fue enviada y no puede ser modificada.", Alert.AlertType.WARNING);
            return;
        }
        onSubirIdentificacion();
    }

    @FXML
    private void onSubirComprobante() {
        if (creditCardApplication.isEnviada()) {
            mostrarAlerta("Esta solicitud ya fue enviada y no puede ser modificada.", Alert.AlertType.WARNING);
            return;
        }
        comprobanteFile = seleccionarArchivo("Comprobante de ingresos", lblComprobante, btnReplaceComprobante);
        validarBotonGuardarYContinuar();
    }

    @FXML
    private void onReemplazarComprobante() {
        if (creditCardApplication.isEnviada()) {
            mostrarAlerta("Esta solicitud ya fue enviada y no puede ser modificada.", Alert.AlertType.WARNING);
            return;
        }
        onSubirComprobante();
    }

    @FXML
    private void onSubirReporte() {
        if (creditCardApplication.isEnviada()) {
            mostrarAlerta("Esta solicitud ya fue enviada y no puede ser modificada.", Alert.AlertType.WARNING);
            return;
        }
        reporteFile = seleccionarArchivo("Reporte Central de Riesgo", lblReporte, btnReplaceReporte);
        validarBotonGuardarYContinuar();
    }

    @FXML
    private void onReemplazarReporte() {
        if (creditCardApplication.isEnviada()) {
            mostrarAlerta("Esta solicitud ya fue enviada y no puede ser modificada.", Alert.AlertType.WARNING);
            return;
        }
        onSubirReporte();
    }

    private File seleccionarArchivo(final String tipo, final Label statusLabel, final Button replaceButton) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleccionar " + tipo);
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Documentos e Imagenes", "*.pdf", "*.jpg", "*.png"));
        File archivo = fileChooser.showOpenDialog(null);
        if (archivo == null) {
            return null;
        }
        if (archivo.length() > MAX_SIZE_FILE) {
            mostrarAlerta("El archivo supera los 5 MB permitidos.", Alert.AlertType.ERROR);
            return null;
        }
        statusLabel.setStyle("-fx-text-fill: #4CAF50; -fx-font-weight: bold;");
        statusLabel.setText(archivo.getName());
        replaceButton.setVisible(true);
        mostrarAlerta(tipo + " cargado correctamente.", Alert.AlertType.INFORMATION);
        return archivo;
    }

    private void subirDocumento(final DocumentType type, final File archivo) {
        if (archivo == null) {
            return;
        }
        try {
            final AttachedDocumentDto resultado = attachedDocumentService.uploadDocument(
                    creditCardApplication.getRequestId(), type, archivo);

            switch (type) {
                case IDENTIFICACION:
                    creditCardApplication.setIdentificationDocumentId(resultado.documentId());
                    break;
                case COMPROBANTE_INGRESOS:
                    creditCardApplication.setProofOfIncomeDocumentId(resultado.documentId());
                    break;
                case REPORTE_CENTRAL_RIESGO:
                    creditCardApplication.setCreditReportDocumentId(resultado.documentId());
                    break;
                default:
                    break;
            }
        } catch (final Exception e) {
            mostrarAlerta("Error al subir el documento: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void validarBotonGuardarYContinuar() {
        final CardType cardType = creditCardApplication.getCardTypeRequested();
        boolean valido;

        if (cardType == CardType.DEBIT) {
            valido = identificacionFile != null;
        } else {
            valido = identificacionFile != null && comprobanteFile != null && reporteFile != null;
        }
        btnGuardarContinuar.setDisable(!valido);
    }

    @FXML
    private void onGuardarYContinuar(final ActionEvent event) throws IOException {
        if (creditCardApplication.isEnviada()) {
            mostrarAlerta("Esta solicitud ya fue enviada y no puede ser modificada.", Alert.AlertType.WARNING);
            return;
        }

        final CardType cardType = creditCardApplication.getCardTypeRequested();

        // 1. Upload selected files and update the application object
        subirDocumento(DocumentType.IDENTIFICACION, identificacionFile);
        if (cardType == CardType.CREDIT) {
            subirDocumento(DocumentType.COMPROBANTE_INGRESOS, comprobanteFile);
            subirDocumento(DocumentType.REPORTE_CENTRAL_RIESGO, reporteFile);
        }

        // 2. Get the appropriate validation strategy
        final DocumentValidationStrategy strategy = DocumentValidationFactory.getStrategy(creditCardApplication);
        final List<String> errors = strategy.validate(creditCardApplication);

        // 3. If validation fails, show errors and stop
        if (!errors.isEmpty()) {
            final String errorMessages = String.join("\n", errors);
            mostrarAlerta("Por favor, corrija los siguientes errores:\n" + errorMessages, Alert.AlertType.ERROR);
            return;
        }

        // 4. If validation succeeds, proceed with submission
        creditCardApplication.setDocumentsAttached(true);
        final UpdateResultDTO result = creditCardService.submitRequest(creditCardApplication);

        if (result.success()) {
            auditService.registerLog("USER", LocalDateTime.now(),
                OperationType.DOCUMENT_UPLOADED, creditCardApplication.getRequestId().toString());
            mostrarAlerta(result.message(), Alert.AlertType.INFORMATION);
            SceneSwitcher.switchScene(event, CreditCardView.FORMULARIO.getView().getFileName(),
                    "Formulario de Solicitud de Tarjeta");
        } else {
            mostrarAlerta(result.message(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void onVolverAlFormulario(final ActionEvent event) throws IOException {
        auditService.registerLog("USER", LocalDateTime.now(),
                OperationType.USER_RETURNED_TO_FORM, creditCardApplication.getRequestId().toString());

        SceneSwitcher.switchScene(event, CreditCardView.FORMULARIO.getView().getFileName(),
                "Formulario de Solicitud de Tarjeta");
    }

    private void mostrarAlerta(final String mensaje, final Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle("Carga de documentos");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void setFormEditable(boolean editable) {
        btnUploadIdentificacion.setDisable(!editable);
        btnReplaceIdentificacion.setDisable(!editable);
        btnUploadComprobante.setDisable(!editable);
        btnReplaceComprobante.setDisable(!editable);
        btnUploadReporte.setDisable(!editable);
        btnReplaceReporte.setDisable(!editable);
        btnGuardarContinuar.setDisable(!editable);
    }
}
