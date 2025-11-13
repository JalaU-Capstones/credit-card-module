package org.jala.university.presentation.controller;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.UUID;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import org.jala.university.application.service.AuditService;
import org.jala.university.application.service.CreditCardService;
import org.jala.university.commons.presentation.BaseController;
import org.jala.university.domain.enums.CardType;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.enums.DocumentType;
import org.jala.university.domain.entity.AttachedDocument;
import org.jala.university.domain.enums.DocumentFormat; // Import DocumentFormat
import org.jala.university.presentation.util.SceneSwitcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;

@Controller
public final class AttachedDocumentController extends BaseController implements Initializable {
    private static final Logger LOGGER = LoggerFactory.getLogger(AttachedDocumentController.class);
    private static final long MAX_SIZE_FILE = 5 * 1024 * 1024; // 5MB

    private Map<DocumentType, DocumentData> uploadedDocuments = new HashMap<>();

    private CreditCardApplication tempApplication;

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

    @FXML private Button btnUploadIdentificacion;
    @FXML private Button btnReplaceIdentificacion;
    @FXML private Button btnUploadComprobante;
    @FXML private Button btnReplaceComprobante;
    @FXML private Button btnUploadReporte;
    @FXML private Button btnReplaceReporte;

    @FXML
    private Button btnGuardarContinuar;

    private final CreditCardService creditCardService;
    private final AuditService auditService;
    private final SceneSwitcher sceneSwitcher;

    private static class DocumentData {
        String fileName;
        byte[] fileData;
        DocumentType documentType;
        DocumentFormat documentFormat; // Added document format
        LocalDateTime uploadedAt;

        DocumentData(String fileName, byte[] fileData, DocumentType documentType, DocumentFormat documentFormat) {
            this.fileName = fileName;
            this.fileData = fileData;
            this.documentType = documentType;
            this.documentFormat = documentFormat;
            this.uploadedAt = LocalDateTime.now();
        }
    }

    AttachedDocumentController(
        CreditCardService creditCardService,
        AuditService auditService,
        SceneSwitcher sceneSwitcher
    ) {
        this.creditCardService = creditCardService;
        this.auditService = auditService;
        this.sceneSwitcher = sceneSwitcher;
    }

    public void initData(CreditCardApplication application) {
        this.tempApplication = application;
        LOGGER.info("Received temporary application with ID: {}", application.getId()); // Changed from getRequestId()
        // Si ya hay documentos cargados previamente, cargarlos en la memoria
        if (application.getAttachedDocuments() != null) {
            for (AttachedDocument doc : application.getAttachedDocuments()) {
                // When re-initializing, if a document already has fileContent, preserve it.
                // If it has urlStorage, it means it's already persisted, and fileContent will be null (transient).
                // In that case, we don't need to store fileData in DocumentData, as it won't be re-uploaded.
                // We just need to mark it as "uploaded" in the UI.
                uploadedDocuments.put(doc.getDocumentType(),
                    new DocumentData(
                        doc.getFileName(),
                        doc.getFileContent(), // Preserve fileContent if it exists
                        doc.getDocumentType(),
                        doc.getDocumentFormat()
                    )
                );
                updateStatusLabel(doc.getDocumentType(), doc.getFileName());
            }
        }
        configurarSeccionesPorSolicitud();
        validarBotonGuardarYContinuar();
        setFormEditable(!application.isEnviada());
    }

    @Override
    public void initialize(final URL url, final ResourceBundle resourceBundle) {
        // La inicialización ahora depende de initData, no hay necesidad de código aquí.
    }

    private void configurarSeccionesPorSolicitud() {
        if (tempApplication == null) {
            return;
        }
        final CardType cardType = tempApplication.getCardTypeRequested();
        final boolean isDebit = cardType == CardType.DEBIT;

        seccionComprobante.setVisible(!isDebit);
        seccionReporte.setVisible(!isDebit);
        seccionComprobante.setManaged(!isDebit);
        seccionReporte.setManaged(!isDebit);
    }

    @FXML
    private void onSubirIdentificacion() {
        if (tempApplication != null && tempApplication.isEnviada()) {
            mostrarAlerta("Esta solicitud ya fue enviada y no puede ser modificada.", Alert.AlertType.WARNING);
            return;
        }
        uploadDocument(DocumentType.IDENTIFICACION, lblIdentificacion, btnReplaceIdentificacion);
        validarBotonGuardarYContinuar();
    }

    @FXML
    private void onReemplazarIdentificacion() {
        onSubirIdentificacion();
    }

    @FXML
    private void onSubirComprobante() {
        if (tempApplication != null && tempApplication.isEnviada()) {
            mostrarAlerta("Esta solicitud ya fue enviada y no puede ser modificada.", Alert.AlertType.WARNING);
            return;
        }
        uploadDocument(DocumentType.COMPROBANTE_INGRESOS, lblComprobante, btnReplaceComprobante);
        validarBotonGuardarYContinuar();
    }

    @FXML
    private void onReemplazarComprobante() {
        onSubirComprobante();
    }

    @FXML
    private void onSubirReporte() {
        if (tempApplication != null && tempApplication.isEnviada()) {
            mostrarAlerta("Esta solicitud ya fue enviada y no puede ser modificada.", Alert.AlertType.WARNING);
            return;
        }
        uploadDocument(DocumentType.REPORTE_CENTRAL_RIESGO, lblReporte, btnReplaceReporte);
        validarBotonGuardarYContinuar();
    }

    @FXML
    private void onReemplazarReporte() {
        onSubirReporte();
    }

    private void uploadDocument(DocumentType documentType, Label statusLabel, Button replaceButton) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleccionar " + getDocumentTypeName(documentType));

        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("PDF", "*.pdf"),
            new FileChooser.ExtensionFilter("Imágenes", "*.jpg", "*.jpeg", "*.png")
        );

        File file = fileChooser.showOpenDialog(statusLabel.getScene().getWindow());

        if (file != null) {
            try {
                if (file.length() > MAX_SIZE_FILE) {
                    mostrarAlerta("El archivo es demasiado grande. Máximo 5MB.", Alert.AlertType.ERROR);
                    return;
                }

                byte[] fileData = Files.readAllBytes(file.toPath());
                DocumentFormat format = getDocumentFormat(file.getName());

                DocumentData docData = new DocumentData(file.getName(), fileData, documentType, format);
                uploadedDocuments.put(documentType, docData);

                updateStatusLabel(documentType, file.getName());
                replaceButton.setVisible(true);

                LOGGER.info("Document uploaded to memory - Type: {}, File: {}, Size: {} bytes",
                    documentType, file.getName(), fileData.length);

                validarBotonGuardarYContinuar();

            } catch (IOException e) {
                LOGGER.error("Error reading document file: {}", file.getName(), e);
                mostrarAlerta("Error al leer el archivo: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    private DocumentFormat getDocumentFormat(String fileName) {
        String extension = "";
        int i = fileName.lastIndexOf('.');
        if (i > 0) {
            extension = fileName.substring(i + 1).toLowerCase();
        }

        return switch (extension) {
            case "pdf" -> DocumentFormat.PDF;
            case "jpg", "jpeg" -> DocumentFormat.JPEG;
            case "png" -> DocumentFormat.PNG;
            default -> DocumentFormat.UNKNOWN;
        };
    }

    private void updateStatusLabel(DocumentType documentType, String fileName) {
        switch (documentType) {
            case IDENTIFICACION:
                lblIdentificacion.setText("✓ " + fileName);
                lblIdentificacion.setStyle("-fx-text-fill: green;");
                btnReplaceIdentificacion.setVisible(true);
                break;
            case COMPROBANTE_INGRESOS:
                lblComprobante.setText("✓ " + fileName);
                lblComprobante.setStyle("-fx-text-fill: green;");
                btnReplaceComprobante.setVisible(true);
                break;
            case REPORTE_CENTRAL_RIESGO:
                lblReporte.setText("✓ " + fileName);
                lblReporte.setStyle("-fx-text-fill: green;");
                btnReplaceReporte.setVisible(true);
                break;
            default:
                break;
        }
    }

    private String getDocumentTypeName(DocumentType type) {
        switch (type) {
            case IDENTIFICACION: return "Documento de Identidad";
            case COMPROBANTE_INGRESOS: return "Comprobante de Ingresos";
            case REPORTE_CENTRAL_RIESGO: return "Reporte Central de Riesgo";
            default: return "Documento";
        }
    }

    private void validarBotonGuardarYContinuar() {
        if (tempApplication == null) {
            btnGuardarContinuar.setDisable(true);
            return;
        }

        boolean allDocumentsUploaded = areAllRequiredDocumentsUploaded();
        btnGuardarContinuar.setDisable(!allDocumentsUploaded);

        if (allDocumentsUploaded) {
            LOGGER.info("All required documents uploaded");
        } else {
            LOGGER.info("Missing documents: {}", getMissingDocuments());
        }
    }

    private boolean areAllRequiredDocumentsUploaded() {
        if (tempApplication == null) {
            return false;
        }

        List<DocumentType> requiredDocs;
        final CardType cardType = tempApplication.getCardTypeRequested();

        if (cardType == CardType.DEBIT) {
            requiredDocs = List.of(DocumentType.IDENTIFICACION);
        } else {
            requiredDocs = List.of(DocumentType.IDENTIFICACION, DocumentType.COMPROBANTE_INGRESOS,
                DocumentType.REPORTE_CENTRAL_RIESGO);
        }

        for (DocumentType docType : requiredDocs) {
            if (!uploadedDocuments.containsKey(docType)) {
                return false;
            }
        }
        return true;
    }

    private List<String> getMissingDocuments() {
        List<String> missing = new ArrayList<>();
        if (tempApplication == null) {
            return missing;
        }

        List<DocumentType> requiredDocs;
        final CardType cardType = tempApplication.getCardTypeRequested();

        if (cardType == CardType.DEBIT) {
            requiredDocs = List.of(DocumentType.IDENTIFICACION);
        } else {
            requiredDocs = List.of(DocumentType.IDENTIFICACION, DocumentType.COMPROBANTE_INGRESOS,
                DocumentType.REPORTE_CENTRAL_RIESGO);
        }

        for (DocumentType docType : requiredDocs) {
            if (!uploadedDocuments.containsKey(docType)) {
                missing.add(getDocumentTypeName(docType));
            }
        }
        return missing;
    }

    @FXML
    private void onGuardarYContinuar(final ActionEvent event) {
        LOGGER.info("Save and continue clicked");

        if (!areAllRequiredDocumentsUploaded()) {
            mostrarAlerta("Debe cargar todos los documentos requeridos:\n"
                + String.join("\n", getMissingDocuments()), Alert.AlertType.ERROR);
            return;
        }

        // Convertir DocumentData a AttachedDocument y asignarlos a tempApplication
        List<AttachedDocument> documentsToAttach = new ArrayList<>();
        for (Map.Entry<DocumentType, DocumentData> entry : uploadedDocuments.entrySet()) {
            DocumentData docData = entry.getValue();
            AttachedDocument doc = new AttachedDocument();
            doc.setId(UUID.randomUUID()); // Changed from setDocumentId()
            doc.setDocumentType(docData.documentType);
            doc.setFileName(docData.fileName);
            doc.setFileContent(docData.fileData);
            doc.setDocumentFormat(docData.documentFormat);
            doc.setUploadedAt(docData.uploadedAt);
            doc.setSolicitudId(tempApplication.getId()); // Changed from getRequestId()
            doc.setClienteId(tempApplication.getUserId()); // Set the clienteId here
            // Establecer el tamaño del documento aquí
            if (docData.fileData != null) {
                doc.setDocumentSize((long) docData.fileData.length);
            } else {
                doc.setDocumentSize(0L);
            }
            documentsToAttach.add(doc);
        }
        tempApplication.setAttachedDocuments(documentsToAttach);

        LOGGER.info("All documents attached to temporary application. Closing window.");
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) btnGuardarContinuar.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void onVolverAlFormulario(final ActionEvent event) {
        closeWindow();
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
