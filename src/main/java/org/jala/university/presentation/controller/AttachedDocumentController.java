package org.jala.university.presentation.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import org.jala.university.ServiceFactory;
import org.jala.university.application.dto.AttachedDocumentDto;
import org.jala.university.application.service.AttachedDocumentService;
import org.jala.university.commons.presentation.BaseController;
import org.jala.university.domain.entity.DocumentType;

import java.io.File;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.UUID;

public final class AttachedDocumentController extends BaseController implements Initializable {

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
    private static final long MAX_SIZE_FILE = 5 * 1024 * 1024;
    private final UUID clienteId = UUID.randomUUID();

    private String tipoSolicitud;


    public AttachedDocumentController() {
        this.attachedDocumentService = ServiceFactory.getAttachedDocumentService();
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        tipoSolicitud = "CREDITO";
        configurarSeccionesPorSolicitud();
        validarBotonGuardarYContinuar();
    }

    private void configurarSeccionesPorSolicitud() {
        boolean esCredito = "Credito".equalsIgnoreCase(tipoSolicitud);
        seccionIdentificacion.setVisible(true);
        seccionComprobante.setVisible(esCredito);
        seccionReporte.setVisible(esCredito);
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
            AttachedDocumentDto resultado = attachedDocumentService.uploadDocument(clienteId, type, archivo);
            System.out.println("Docuemnto guardado: " + resultado.getDocumentType());
        } catch (Exception e) {
            mostrarAlerta("Error al subir el documento: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void validarBotonGuardarYContinuar() {
        boolean esCredito = "CREDITO".equalsIgnoreCase(tipoSolicitud);
        boolean valido = identificacionFile != null && (!esCredito || (comprobanteFile != null && reporteFile != null));
        btnGuardarContinuar.setDisable(!valido);
    }
    @FXML
    private void onGuardarYContinuar() {
        if (identificacionFile != null) {
            subirDocumento(DocumentType.IDENTIFICACION, identificacionFile);
        }
        if ("CREDITO".equalsIgnoreCase(tipoSolicitud)) {
            if (comprobanteFile != null) {
                subirDocumento(DocumentType.COMPROBANTE_INGRESOS, comprobanteFile);
            }
            if (reporteFile != null) {
                subirDocumento(DocumentType.REPORTE_CENTRAL_RIESGO, reporteFile);
            }
        }
        mostrarAlerta("Todos los docuemtnos se han cargado correctamente.", Alert.AlertType.INFORMATION);
    }
    private void mostrarAlerta(String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle("Carga de documentos");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
