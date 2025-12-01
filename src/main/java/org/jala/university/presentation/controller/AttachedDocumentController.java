package org.jala.university.presentation.controller;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.jala.university.application.service.AttachedDocumentService;
import org.jala.university.application.service.AuditService;
import org.jala.university.application.service.CreditCardApplicationService;
import org.jala.university.commons.presentation.BaseController;
import org.jala.university.domain.entity.AttachedDocument;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.enums.CardType;
import org.jala.university.domain.enums.DocumentFormat;
import org.jala.university.domain.enums.DocumentType;
import org.jala.university.domain.enums.EstadoSolicitud;
import org.jala.university.presentation.util.SceneSwitcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;

/**
 * Controlador para la vista de adjuntar documentos (AttachedDocument.fxml).
 * Gestiona la subida de documentos por parte del usuario, la validación de archivos,
 * y la integración de los documentos adjuntos con la solicitud de tarjeta de crédito.
 *
 * @author Equipo de Desarrollo - Jala University
 * @version 1.0
 * @since 2024-01
 */
@Controller
public class AttachedDocumentController extends BaseController implements Initializable {
    private static final Logger LOGGER = LoggerFactory.getLogger(AttachedDocumentController.class);
    private static final long MAX_SIZE_FILE = 5 * 1024 * 1024; // 5MB

    private Map<DocumentType, AttachedDocument> uploadedDocuments = new HashMap<>();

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

    private final CreditCardApplicationService creditCardApplicationService;
    private final AttachedDocumentService attachedDocumentService;
    private final AuditService auditService;
    private final SceneSwitcher sceneSwitcher;

    /**
     * Constructor para AttachedDocumentController.
     *
     * @param creditCardApplicationService Servicio para la lógica de negocio de solicitudes.
     * @param attachedDocumentService Servicio para la gestión de documentos adjuntos.
     * @param auditService Servicio para auditoría.
     * @param sceneSwitcher Utilidad para cambio de escenas.
     */
    AttachedDocumentController(
        CreditCardApplicationService creditCardApplicationService,
        AttachedDocumentService attachedDocumentService,
        AuditService auditService,
        SceneSwitcher sceneSwitcher
    ) {
        this.creditCardApplicationService = creditCardApplicationService;
        this.attachedDocumentService = attachedDocumentService;
        this.auditService = auditService;
        this.sceneSwitcher = sceneSwitcher;
    }

    /**
     * Inicializa los datos del controlador con la aplicación de tarjeta de crédito.
     *
     * @param application La solicitud de tarjeta de crédito temporal.
     */
    public void initData(CreditCardApplication application) {
        this.tempApplication = application;
        LOGGER.info("Received temporary application with ID: {}", application.getId());
        if (application.getAttachedDocuments() != null) {
            for (AttachedDocument doc : application.getAttachedDocuments()) {
                updateStatusLabel(doc.getDocumentType(), doc.getFileName());
            }
        }
        configurarSeccionesPorSolicitud();
        validarBotonGuardarYContinuar();
        setFormEditable(application.getStatus() == EstadoSolicitud.PENDIENTE);
    }

    /**
     * Método de inicialización de la interfaz FXML.
     *
     * @param url La ubicación relativa del objeto raíz.
     * @param resourceBundle Los recursos que se utilizaron para localizar el objeto raíz.
     */
    @Override
    public void initialize(final URL url, final ResourceBundle resourceBundle) {
        // La inicialización ahora depende de initData, no hay necesidad de código aquí.
    }

    /**
     * Configura la visibilidad de las secciones de documentos según el tipo de tarjeta solicitado.
     */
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

    /**
     * Maneja la acción de subir el documento de identificación.
     */
    @FXML
    private void onSubirIdentificacion() {
        if (tempApplication != null && tempApplication.getStatus() != EstadoSolicitud.PENDIENTE) {
            mostrarAlerta("Esta solicitud ya fue enviada y no puede ser modificada.", Alert.AlertType.WARNING);
            return;
        }
        uploadDocument(DocumentType.IDENTIFICACION, lblIdentificacion, btnReplaceIdentificacion);
        validarBotonGuardarYContinuar();
    }

    /**
     * Maneja la acción de reemplazar el documento de identificación.
     */
    @FXML
    private void onReemplazarIdentificacion() {
        onSubirIdentificacion();
    }

    /**
     * Maneja la acción de subir el comprobante de ingresos.
     */
    @FXML
    private void onSubirComprobante() {
        if (tempApplication != null && tempApplication.getStatus() != EstadoSolicitud.PENDIENTE) {
            mostrarAlerta("Esta solicitud ya fue enviada y no puede ser modificada.", Alert.AlertType.WARNING);
            return;
        }
        uploadDocument(DocumentType.COMPROBANTE_INGRESOS, lblComprobante, btnReplaceComprobante);
        validarBotonGuardarYContinuar();
    }

    /**
     * Maneja la acción de reemplazar el comprobante de ingresos.
     */
    @FXML
    private void onReemplazarComprobante() {
        onSubirComprobante();
    }

    /**
     * Maneja la acción de subir el reporte de central de riesgo.
     */
    @FXML
    private void onSubirReporte() {
        if (tempApplication != null && tempApplication.getStatus() != EstadoSolicitud.PENDIENTE) {
            mostrarAlerta("Esta solicitud ya fue enviada y no puede ser modificada.", Alert.AlertType.WARNING);
            return;
        }
        uploadDocument(DocumentType.REPORTE_CENTRAL_RIESGO, lblReporte, btnReplaceReporte);
        validarBotonGuardarYContinuar();
    }

    /**
     * Maneja la acción de reemplazar el reporte de central de riesgo.
     */
    @FXML
    private void onReemplazarReporte() {
        onSubirReporte();
    }

    /**
     * Abre un diálogo de selección de archivo y procesa el documento seleccionado.
     *
     * @param documentType El tipo de documento a subir.
     * @param statusLabel La etiqueta para mostrar el estado de la carga.
     * @param replaceButton El botón de reemplazo asociado.
     */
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

                String contentType = Files.probeContentType(file.toPath());
                if (contentType == null) {
                    contentType = "application/octet-stream";
                }

                byte[] fileContent = Files.readAllBytes(file.toPath());
                DocumentFormat format = DocumentFormat.fromFileName(file.getName());

                AttachedDocument doc = new AttachedDocument();
                doc.setFileName(file.getName());
                doc.setFileContent(fileContent);
                doc.setFileSize(file.length());
                doc.setContentType(contentType);
                doc.setDocumentType(documentType);
                doc.setDocumentFormat(format);

                uploadedDocuments.put(documentType, doc);

                updateStatusLabel(documentType, file.getName());
                replaceButton.setVisible(true);

                LOGGER.info("Document selected - Type: {}, File: {}, Size: {} bytes",
                    documentType, file.getName(), file.length());

                validarBotonGuardarYContinuar();

            } catch (IOException e) {
                LOGGER.error("Error processing document file: {}", file.getName(), e);
                mostrarAlerta("Error al procesar el archivo: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    /**
     * Actualiza la etiqueta de estado para un tipo de documento específico.
     *
     * @param documentType El tipo de documento.
     * @param fileName El nombre del archivo.
     */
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

    /**
     * Obtiene el nombre legible del tipo de documento.
     *
     * @param type El {@link DocumentType}.
     * @return El nombre del tipo de documento.
     */
    private String getDocumentTypeName(DocumentType type) {
        switch (type) {
            case IDENTIFICACION: return "Documento de Identidad";
            case COMPROBANTE_INGRESOS: return "Comprobante de Ingresos";
            case REPORTE_CENTRAL_RIESGO: return "Reporte Central de Riesgo";
            default: return "Documento";
        }
    }

    /**
     * Valida si todos los documentos requeridos han sido cargados y habilita/deshabilita el botón.
     */
    private void validarBotonGuardarYContinuar() {
        if (tempApplication == null) {
            btnGuardarContinuar.setDisable(true);
            return;
        }

        boolean allDocumentsUploaded = areAllRequiredDocumentsUploaded();
        btnGuardarContinuar.setDisable(!allDocumentsUploaded);

        if (allDocumentsUploaded) {
            LOGGER.info("All required documents selected for upload.");
        } else {
            LOGGER.info("Missing required documents: {}", getMissingDocuments());
        }
    }

    /**
     * Verifica si todos los documentos requeridos para el tipo de tarjeta han sido cargados.
     *
     * @return true si todos los documentos requeridos han sido cargados, false en caso contrario.
     */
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

    /**
     * Obtiene una lista de los nombres de los documentos requeridos que faltan.
     *
     * @return Una lista de Strings con los nombres de los documentos faltantes.
     */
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

    /**
     * Maneja la acción de guardar los documentos y continuar.
     * Guarda los documentos físicamente y actualiza la aplicación temporal.
     *
     * @param event El evento de acción.
     */
    @FXML
    private void onGuardarYContinuar(final ActionEvent event) {
        LOGGER.info("Save and continue clicked in AttachedDocumentController.");

        // VALIDACIÓN CRÍTICA: Verificar que la aplicación y su ID no sean nulos.
        if (tempApplication == null || tempApplication.getId() == null) {
            LOGGER.error("Application or Application ID is null. "
                    + "Cannot save documents without a valid application ID.");
            mostrarAlerta("Error Crítico: No se puede guardar los documentos sin una solicitud asociada.",
                    Alert.AlertType.ERROR);
            return;
        }

        if (!areAllRequiredDocumentsUploaded()) {
            mostrarAlerta("Debe cargar todos los documentos requeridos:\n"
                + String.join("\n", getMissingDocuments()), Alert.AlertType.ERROR);
            return;
        }

        // Clear existing attached documents in the temporary application object
        // to replace them with the newly uploaded ones.
        tempApplication.getAttachedDocuments().clear();

        List<AttachedDocument> documentsToSave = new ArrayList<>();
        for (Map.Entry<DocumentType, AttachedDocument> entry : uploadedDocuments.entrySet()) {
            AttachedDocument doc = entry.getValue();
            // Ensure the document is associated with the current application
            doc.setSolicitud(tempApplication);
            documentsToSave.add(doc);
        }

        try {
            // Call the updated service method with the CreditCardApplication and list of AttachedDocument entities
            List<AttachedDocument> savedDocs = attachedDocumentService.saveAllDocumentsForApplication(
                tempApplication, // Pass the CreditCardApplication entity
                documentsToSave  // Pass the list of AttachedDocument entities
            );
            savedDocs.forEach(tempApplication::addAttachedDocument);

            LOGGER.info("All documents processed and attached to temporary application. Closing window.");
            closeWindow();
        } catch (Exception e) { // Catch generic Exception for now, refine later if needed
            LOGGER.error("Error saving documents for application {}: {}",
                tempApplication.getId(), e.getMessage(), e);
            mostrarAlerta("Error al guardar los documentos: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    /**
     * Cierra la ventana actual.
     */
    private void closeWindow() {
        Stage stage = (Stage) btnGuardarContinuar.getScene().getWindow();
        stage.close();
    }

    /**
     * Maneja la acción de volver al formulario principal.
     *
     * @param event El evento de acción.
     */
    @FXML
    private void onVolverAlFormulario(final ActionEvent event) {
        closeWindow();
    }

    /**
     * Muestra una alerta al usuario.
     *
     * @param mensaje El mensaje a mostrar.
     * @param tipo El tipo de alerta.
     */
    private void mostrarAlerta(final String mensaje, final Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle("Carga de documentos");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    /**
     * Establece la editabilidad de los campos del formulario.
     *
     * @param editable true para habilitar la edición, false para deshabilitarla.
     */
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
