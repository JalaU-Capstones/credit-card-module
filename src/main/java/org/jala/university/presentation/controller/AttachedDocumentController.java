package org.jala.university.presentation.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import org.jala.university.ServiceFactory;
import org.jala.university.application.dto.AttachedDocumentDto;
import org.jala.university.application.dto.UpdateResultDTO;
import org.jala.university.application.service.AttachedDocumentService;
import org.jala.university.application.service.AuditService;
import org.jala.university.application.service.CreditCardService;
import org.jala.university.commons.presentation.BaseController;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.entity.DocumentType;
import org.jala.university.presentation.CreditCardView;
import org.jala.university.presentation.util.SceneSwitcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.ResourceBundle;

public final class AttachedDocumentController extends BaseController implements Initializable {
    private static final Logger LOGGER = LoggerFactory.getLogger(AttachedDocumentController.class);

    @FXML
    private VBox seccionIdentificacion;

    @FXML
    private VBox seccionComprobante;

    @FXML
    private VBox seccionReporte;

    @FXML private Label lblIdentificacion;
    @FXML private Label lblComprobante;
    @FXML private Label lblReporte;

    @FXML private Button btnUploadIdentificacion;
    @FXML private Button btnReplaceIdentificacion;
    @FXML private Button btnUploadComprobante;
    @FXML private Button btnReplaceComprobante;
    @FXML private Button btnUploadReporte;
    @FXML private Button btnReplaceReporte;
    @FXML private Button btnGuardarContinuar;

    private File identificacionFile;
    private File comprobanteFile;
    private File reporteFile;

    private final AttachedDocumentService attachedDocumentService;
    private final CreditCardService creditCardService;
    private final CreditCardApplication creditCardApplication;
    private final AuditService auditService;
    private static final long MAX_SIZE_FILE = 5 * 1024 * 1024;

    public AttachedDocumentController() {
        this.attachedDocumentService = ServiceFactory.getAttachedDocumentService();
        this.creditCardApplication = ServiceFactory.getCreditCardApplication();
        this.creditCardService = ServiceFactory.getCreditCardService();
        this.auditService = ServiceFactory.getAuditService();
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurarSeccionesPorSolicitud();
        validarBotonGuardarYContinuar();
    }

    private void configurarSeccionesPorSolicitud() {
        String cardType = creditCardApplication.getCardTypeRequested();
        if ("Débito".equalsIgnoreCase(cardType)) {
            seccionIdentificacion.setVisible(true);
            seccionComprobante.setVisible(false);
            seccionReporte.setVisible(false);
            seccionComprobante.setManaged(false); // Oculta y no ocupa espacio
            seccionReporte.setManaged(false);     // Oculta y no ocupa espacio
        } else {
            // Para "Crédito" o cualquier otro tipo, mantener la lógica actual
            seccionIdentificacion.setVisible(true);
            seccionComprobante.setVisible(true);
            seccionReporte.setVisible(true);
            seccionComprobante.setManaged(true);
            seccionReporte.setManaged(true);
        }
    }

    @FXML
    private void onSubirIdentificacion() {
        identificacionFile = seleccionarArchivo(
                "Documento de Identificacion",
                lblIdentificacion, btnReplaceIdentificacion);
        validarBotonGuardarYContinuar();
    }

    @FXML
    private void onReemplazarIdentificacion() {
        onSubirIdentificacion();
    }
    @FXML
    private void onSubirComprobante() {
        comprobanteFile = seleccionarArchivo("Comprobante de ingresos", lblComprobante, btnReplaceComprobante);
        validarBotonGuardarYContinuar();
    }

    @FXML
    private void onReemplazarComprobante() {
        onSubirComprobante();
    }

    @FXML
    private void onSubirReporte() {
        reporteFile = seleccionarArchivo("Reporte Central de Riesgo", lblReporte, btnReplaceReporte);
        validarBotonGuardarYContinuar();
    }

    @FXML
    private void onReemplazarReporte() {
        onSubirReporte();
    }

    private File seleccionarArchivo(String tipo, Label statusLabel, Button replaceButton) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleccionar " + tipo);
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Documentos e Imagenes", "*.pdf", "*.jpg", "*.png"),
                new FileChooser.ExtensionFilter("PDF", "*.pdf"),
                new FileChooser.ExtensionFilter("Imagenes JPG/PNG ", "*.jpg", "*.png")
        );
        File archivo = fileChooser.showOpenDialog(null);
        if (archivo == null) {
            return null;
        }
        if (archivo.length() > MAX_SIZE_FILE) {
            mostrarAlerta("El archivo supera los 5 MB permitidos. ", Alert.AlertType.ERROR);
            return null;
        }
        statusLabel.setStyle("-fx-text-fill: #4CAF50; -fx-font-weight: bold;");
        statusLabel.setText(archivo.getName());
        replaceButton.setVisible(true);
        mostrarAlerta(tipo + " cargado correctamente.", Alert.AlertType.INFORMATION);
        return archivo;
    }
    private void subirDocumento(DocumentType type, File archivo) {
        try {
            AttachedDocumentDto resultado = attachedDocumentService.uploadDocument(
                    creditCardApplication.getRequestId(), type, archivo);
            // Store document ID in CreditCardApplication
            if (type == DocumentType.IDENTIFICACION) {
                creditCardApplication.setIdentificationDocumentId(resultado.documentId());
            } else if (type == DocumentType.COMPROBANTE_INGRESOS) {
                creditCardApplication.setProofOfIncomeDocumentId(resultado.documentId());
            } else if (type == DocumentType.REPORTE_CENTRAL_RIESGO) {
                creditCardApplication.setCreditReportDocumentId(resultado.documentId());
            }

        } catch (Exception e) {
            mostrarAlerta("Error al subir el documento: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void validarBotonGuardarYContinuar() {
        String cardType = creditCardApplication.getCardTypeRequested();
        boolean valido;

        if ("Débito".equalsIgnoreCase(cardType)) {
            valido = identificacionFile != null;
        } else {
            valido = identificacionFile != null && comprobanteFile != null && reporteFile != null;
        }
        btnGuardarContinuar.setDisable(!valido);
    }
    @FXML
    private void onGuardarYContinuar(ActionEvent event) throws IOException {
        String cardType = creditCardApplication.getCardTypeRequested();

        if (identificacionFile != null) {
            subirDocumento(DocumentType.IDENTIFICACION, identificacionFile);
        }

        if (!"Débito".equalsIgnoreCase(cardType)) {
            if (comprobanteFile != null) {
                subirDocumento(DocumentType.COMPROBANTE_INGRESOS, comprobanteFile);
            }
            if (reporteFile != null) {
                subirDocumento(DocumentType.REPORTE_CENTRAL_RIESGO, reporteFile);
            }
        }
        creditCardApplication.setDocumentsAttached(true);

        UpdateResultDTO result = creditCardService.submitRequest(creditCardApplication);

        if (result.success()) {
            mostrarAlerta(result.message(), Alert.AlertType.INFORMATION);
            SceneSwitcher.switchScene(event, CreditCardView.FORMULARIO.getView().getFileName(),
                    "Formulario de Solicitud de Tarjeta");
        } else {
            mostrarAlerta(result.message(), Alert.AlertType.ERROR);
        }
    }

    /**
     * Handles the action of returning to the main form.
     * @param event The action event.
     * @throws IOException If the FXML file cannot be loaded.
     */
    @FXML
    private void onVolverAlFormulario(ActionEvent event) throws IOException {
        auditService.registerLog("USER", LocalDateTime.now(),
                "User returned to the form from document attachment", creditCardApplication.getRequestId().toString());
        LOGGER.info("User returned to the form from document attachment for application ID: {}",
                creditCardApplication.getRequestId());

        SceneSwitcher.switchScene(event, CreditCardView.FORMULARIO.getView().getFileName(),
                "Formulario de Solicitud de Tarjeta");
    }

    private void mostrarAlerta(String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle("Carga de documentos");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
