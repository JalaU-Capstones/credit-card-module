package org.jala.university.presentation.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button; // Import Button
import javafx.scene.control.TextArea;
import javafx.stage.FileChooser; // Import FileChooser
import javafx.stage.Stage;
import org.jala.university.domain.enums.DocumentFormat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * Controller for the document viewer modal window.
 * This controller displays the content of a document in a non-editable text area
 * or provides an option to download binary files.
 */
@Controller
public class DocumentViewerController {

    private static final Logger LOGGER = LoggerFactory.getLogger(DocumentViewerController.class);

    @FXML
    private TextArea documentContentArea;
    @FXML
    private Button downloadButton; // FXML field for the download button

    private String currentStoragePath;
    private DocumentFormat currentDocumentFormat;

    /**
     * Initializes the controller. This method is called by JavaFX after the FXML file has been loaded.
     */
    @FXML
    public void initialize() {
        // Initialization logic if needed
    }

    /**
     * Initializes the controller with the document's storage path and format.
     * It either displays text content or enables a download option for binary files.
     *
     * @param storagePath    The absolute path to the document in storage.
     * @param documentFormat The format of the document.
     */
    public void initData(String storagePath, DocumentFormat documentFormat) {
        this.currentStoragePath = storagePath;
        this.currentDocumentFormat = documentFormat;

        if (storagePath == null || storagePath.trim().isEmpty()) {
            documentContentArea.setText("Error: Ruta de almacenamiento no válida.");
            downloadButton.setDisable(true);
            return;
        }
        if (documentFormat == null) {
            documentContentArea.setText("Error: Formato de documento no especificado.");
            downloadButton.setDisable(true);
            return;
        }

        File file = new File(storagePath);

        if (!file.exists() || !file.canRead()) {
            documentContentArea.setText("Error: Documento no encontrado o no se puede leer en: " + storagePath);
            downloadButton.setDisable(true);
            LOGGER.warn("Document not found or not readable at path: {}", storagePath);
            return;
        }

        downloadButton.setVisible(true); // Always show download button if file exists
        downloadButton.setDisable(false);

        // For text-based formats, display content in the TextArea
        if (documentFormat == DocumentFormat.TXT
                || documentFormat == DocumentFormat.DOC
                || documentFormat == DocumentFormat.DOCX
                || documentFormat == DocumentFormat.XLS
                || documentFormat == DocumentFormat.XLSX) { // Assuming these can be read as text
            try {
                String content = Files.readString(Paths.get(storagePath), StandardCharsets.UTF_8);
                documentContentArea.setText(content);
                documentContentArea.positionCaret(0); // Scroll to top
            } catch (IOException e) {
                documentContentArea.setText("Error: No se pudo leer el contenido del documento como texto. "
                        + "Formato: " + documentFormat.name() + ". Intente descargarlo.");
                LOGGER.error("Failed to read document {} content as text: {}", storagePath, e.getMessage(), e);
            }
        } else {
            // For binary files, display a message
            documentContentArea.setText("El contenido de este documento (" + documentFormat.name()
                    + ") no puede ser mostrado directamente en texto. "
                    + "Por favor, use el botón 'Descargar' para guardarlo y abrirlo con una aplicación externa.");
        }
    }

    /**
     * Handles the action to download the current document to a user-specified location.
     */
    @FXML
    private void handleDownload() {
        if (currentStoragePath == null || currentStoragePath.trim().isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Error de Descarga", "No hay un documento válido para descargar.");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Guardar Documento");

        // Set initial directory and file name
        File sourceFile = new File(currentStoragePath);
        fileChooser.setInitialFileName(sourceFile.getName());

        // Show save file dialog
        Stage stage = (Stage) documentContentArea.getScene().getWindow();
        File destinationFile = fileChooser.showSaveDialog(stage);

        if (destinationFile != null) {
            try {
                Files.copy(sourceFile.toPath(), destinationFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                showAlert(Alert.AlertType.INFORMATION, "Descarga Exitosa",
                        "Documento guardado en: " + destinationFile.getAbsolutePath());
                LOGGER.info("Document downloaded from {} to {}", currentStoragePath, destinationFile.getAbsolutePath());
            } catch (IOException e) {
                showAlert(Alert.AlertType.ERROR, "Error de Descarga",
                        "No se pudo guardar el documento: " + e.getMessage());
                LOGGER.error("Failed to download document from {} to {}: {}",
                        currentStoragePath, destinationFile.getAbsolutePath(), e.getMessage(), e);
            }
        }
    }

    /**
     * Handles the action to close the document viewer modal window.
     */
    @FXML
    private void handleClose() {
        Stage stage = (Stage) documentContentArea.getScene().getWindow();
        stage.close();
    }

    /**
     * Displays an alert dialog.
     *
     * @param type    The type of alert.
     * @param title   The title of the alert window.
     * @param message The message content of the alert.
     */
    private void showAlert(final Alert.AlertType type, final String title, final String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
