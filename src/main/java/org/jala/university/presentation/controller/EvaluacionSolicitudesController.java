package org.jala.university.presentation.controller;

import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import org.jala.university.application.dto.AttachedDocumentDto;
import org.jala.university.application.mapper.AttachedDocumentMapper;
import org.jala.university.application.service.ApplicationService;
import org.jala.university.application.service.CardService;
import org.jala.university.application.service.DocumentStorageService;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.enums.EstadoSolicitud;
import org.jala.university.presentation.util.SceneSwitcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

/**
 * Controller for the application evaluation view for credit officers.
 * This class allows credit officers to review credit card applications,
 * approve or reject them, and view attached documents.
 */
@Controller
public final class EvaluacionSolicitudesController {

    private static final Logger LOGGER = LoggerFactory.getLogger(EvaluacionSolicitudesController.class);

    @FXML
    private VBox panelDetalles;
    @FXML
    private Label lblIdSolicitud;
    @FXML
    private Label lblNombreCliente;
    @FXML
    private Label lblDni;
    @FXML
    private Label lblTelefono;
    @FXML
    private Label lblEmail;
    @FXML
    private Label lblDireccion;
    @FXML
    private Label lblEmpresa;
    @FXML
    private Label lblCargo;
    @FXML
    private Label lblAntiguedad;
    @FXML
    private Label lblTipoContrato;
    @FXML
    private Label lblIngresoMensual;
    @FXML
    private Label lblEgresoMensual;
    @FXML
    private Label lblOtrosIngresos;
    @FXML
    private Label lblCapacidadPago;
    @FXML
    private Label lblLimiteMaximo;
    @FXML
    private ListView<AttachedDocumentDto> listaDocumentos;
    @FXML
    private ProgressIndicator progressIndicator;
    @FXML
    private Button aprobarButton;
    @FXML
    private Button rechazarButton;

    private CreditCardApplication currentApplication;
    private EstadoSolicitud originalStatus;
    private UUID actingUserId;
    private final ApplicationService applicationService;
    private final SceneSwitcher sceneSwitcher;
    private final CardService cardService;
    private final DocumentStorageService documentStorageService;
    private final AttachedDocumentMapper attachedDocumentMapper;

    /**
     * Constructs an EvaluacionSolicitudesController with necessary dependencies.
     *
     * @param applicationService     The service for application-related operations.
     * @param sceneSwitcher          The utility for switching scenes.
     * @param cardService            The service for card-related operations.
     * @param documentStorageService The service for document storage operations.
     * @param attachedDocumentMapper The mapper for AttachedDocument entities and DTOs.
     */
    @Autowired
    public EvaluacionSolicitudesController(
            ApplicationService applicationService,
            SceneSwitcher sceneSwitcher,
            CardService cardService,
            DocumentStorageService documentStorageService,
            AttachedDocumentMapper attachedDocumentMapper) {
        this.applicationService = applicationService;
        this.sceneSwitcher = sceneSwitcher;
        this.cardService = cardService;
        this.documentStorageService = documentStorageService;
        this.attachedDocumentMapper = attachedDocumentMapper;
    }

    /**
     * Initializes the controller. This method is called by JavaFX after the FXML file has been loaded.
     */
    @FXML
    public void initialize() {
        panelDetalles.setVisible(false);
        setupDocumentListView();
    }

    /**
     * Sets up the custom cell factory and double-click event handler for the document list view.
     */
    private void setupDocumentListView() {
        listaDocumentos.setCellFactory(lv -> new ListCell<AttachedDocumentDto>() {
            @Override
            protected void updateItem(AttachedDocumentDto item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item.getDocumentType().name() + ": " + item.getFileName());
            }
        });

        listaDocumentos.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                handleDocumentDoubleClick(event);
            }
        });
    }

    /**
     * Handles the double-click event on a document in the list view.
     * Opens a modal window to display the document content.
     *
     * @param event The MouseEvent that triggered this method.
     */
    private void handleDocumentDoubleClick(MouseEvent event) {
        AttachedDocumentDto selectedDocument = listaDocumentos.getSelectionModel().getSelectedItem();
        if (selectedDocument != null) {
            try {
                sceneSwitcher.openModalAndRunCallback(
                        (javafx.scene.Node) event.getSource(),
                        "/document-viewer.fxml",
                        "Visualizador de Documento",
                        // Pass storagePath and DocumentFormat to DocumentViewerController
                        (DocumentViewerController controller) -> controller.initData(
                                selectedDocument.getStoragePath(), selectedDocument.getDocumentFormat()),
                        null
                );
            } catch (IOException e) {
                LOGGER.error("Failed to open viewer for {}: {}",
                        selectedDocument.getFileName(), e.getMessage(), e);
                showAlert("Error", "No se pudo abrir el visualizador de documentos.",
                        Alert.AlertType.ERROR);
            } catch (Exception e) {
                LOGGER.error("An unexpected error occurred while viewing document {}: {}",
                        selectedDocument.getFileName(), e.getMessage(), e);
                showAlert("Error", "Ocurrió un error inesperado al visualizar el documento.",
                        Alert.AlertType.ERROR);
            }
        }
    }

    /**
     * Sets the application details to be displayed and evaluated.
     *
     * @param application The credit card application to display.
     */
    public void setApplication(CreditCardApplication application) {
        this.currentApplication = application;
        if (application != null) {
            this.originalStatus = application.getStatus();

            if (originalStatus != EstadoSolicitud.RECHAZADA
                    && originalStatus != EstadoSolicitud.APROBADA) {
                try {
                    this.currentApplication = applicationService.updateApplicationStatus(
                            application.getId(), EstadoSolicitud.EN_REVISION.name(), actingUserId);
                } catch (Exception e) {
                    LOGGER.error("Error setting application status to EN_REVISION for {}: {}",
                            application.getId(), e.getMessage());
                    showAlert("Error", "No se pudo actualizar el estado a EN_REVISION.",
                            Alert.AlertType.ERROR);
                }
            }

            lblIdSolicitud.setText(currentApplication.getRequestNumber());
            lblNombreCliente.setText(currentApplication.getFullName());
            lblDni.setText(currentApplication.getDocumentNumber());
            lblTelefono.setText(currentApplication.getPhoneNumber());
            lblEmail.setText(currentApplication.getEmail());
            String fullAddress = String.format("%s %s, %s, %s, %s %s",
                    Objects.toString(currentApplication.getAddressStreet(), ""),
                    Objects.toString(currentApplication.getAddressNumber(), ""),
                    Objects.toString(currentApplication.getAddressZone(), ""),
                    Objects.toString(currentApplication.getAddressCity(), ""),
                    Objects.toString(currentApplication.getAddressCountry(), ""),
                    Objects.toString(currentApplication.getAddressZipCode(), "")
            ).trim().replaceAll(",\\s*,", ",").replaceAll("^,\\s*", "").replaceAll(",\\s*$", "");
            lblDireccion.setText(fullAddress);

            lblEmpresa.setText(currentApplication.getCompanyName());
            lblCargo.setText(currentApplication.getPosition());
            lblAntiguedad.setText(String.format("%d meses",
                    currentApplication.getEmploymentTenureMonths()));
            lblTipoContrato.setText(currentApplication.getContractType());
            lblIngresoMensual.setText(String.format("%.2f", currentApplication.getMonthlyIncome()));
            lblEgresoMensual.setText(String.format("%.2f", currentApplication.getMonthlyExpenses()));
            lblOtrosIngresos.setText(String.format("%.2f", currentApplication.getOtherIncome()));
            lblCapacidadPago.setText(String.format("%.2f", currentApplication.getPaymentCapacity()));
            lblLimiteMaximo.setText(String.format("%.2f", currentApplication.getMaxCreditLimit()));

            if (currentApplication.getAttachedDocuments() != null
                    && !currentApplication.getAttachedDocuments().isEmpty()) {
                List<AttachedDocumentDto> documentDtos = currentApplication.getAttachedDocuments().stream()
                        .map(attachedDocumentMapper::toDto)
                        .collect(Collectors.toList());
                listaDocumentos.getItems().setAll(documentDtos);
            } else {
                listaDocumentos.getItems().clear();
                listaDocumentos.setPlaceholder(new Label("No hay documentos adjuntos."));
            }

            panelDetalles.setVisible(true);

            boolean isFinalStatus = (currentApplication.getStatus() == EstadoSolicitud.RECHAZADA
                                  || currentApplication.getStatus() == EstadoSolicitud.APROBADA);
            aprobarButton.setDisable(isFinalStatus);
            rechazarButton.setDisable(isFinalStatus);

        } else {
            panelDetalles.setVisible(false);
        }
    }

    /**
     * Sets the ID of the user currently performing actions in this controller.
     * This ID is used for auditing and notification purposes.
     *
     * @param actingUserId The UUID of the acting user.
     */
    public void setActingUserId(UUID actingUserId) {
        this.actingUserId = actingUserId;
    }

    /**
     * Handles the action to approve the current credit card application.
     *
     * @param event The ActionEvent that triggered this method.
     * @throws IOException if the FXML file for the credit officer view cannot be loaded.
     */
    @FXML
    private void handleAprobar(ActionEvent event) throws IOException {
        if (currentApplication != null) {
            try {
                if (actingUserId == null) {
                    showAlert("Error de Sesión",
                        "No se pudo identificar al oficial de crédito.",
                        Alert.AlertType.ERROR);
                    return;
                }
                this.currentApplication = applicationService.updateApplicationStatus(currentApplication.getId(),
                        EstadoSolicitud.APROBADA.name(), actingUserId);

                // 1. Create the account and get its ID
                UUID newAccountId = cardService.createAccountForApplication(currentApplication);
                // 2. Set the new account ID back into the application object
                currentApplication.setAccountId(newAccountId);
                // 3. Create the card, which will now use the associatedAccountId from the application
                cardService.createCard(currentApplication);

                LOGGER.info("Application {} approved and card created.", currentApplication.getRequestNumber());
                sceneSwitcher.switchScene((javafx.scene.Node) event.getSource(),
                        "/credit-officer-view.fxml", "Panel del Oficial de Crédito");
            } catch (Exception e) {
                LOGGER.error("Error approving application {}", currentApplication.getId(), e);
                showAlert("Error",
                          "No se pudo aprobar la solicitud: " + e.getMessage(),
                          Alert.AlertType.ERROR);
            }
        }
    }

    /**
     * Handles the action to reject the current credit card application.
     *
     * @param event The ActionEvent that triggered this method.
     * @throws IOException if the FXML file for the credit officer view cannot be loaded.
     */
    @FXML
    private void handleRechazar(ActionEvent event) throws IOException {
        if (currentApplication != null) {
            try {
                if (actingUserId == null) {
                    showAlert("Error de Sesión",
                        "No se pudo identificar al oficial de crédito.",
                        Alert.AlertType.ERROR);
                    return;
                }
                applicationService.updateApplicationStatus(currentApplication.getId(),
                        EstadoSolicitud.RECHAZADA.name(), actingUserId);
                LOGGER.info("Application {} rejected.", currentApplication.getRequestNumber());
                sceneSwitcher.switchScene((javafx.scene.Node) event.getSource(),
                        "/credit-officer-view.fxml", "Panel del Oficial de Crédito");
            } catch (Exception e) {
                LOGGER.error("Error rejecting application {}", currentApplication.getId(), e);
                showAlert("Error", "No se pudo rechazar la solicitud: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    /**
     * Handles the action of returning to the Credit Officer view.
     * This method is triggered when the "Volver" button is clicked.
     *
     * @param event the action event triggered by the button click
     * @throws IOException if the FXML file for the credit officer view cannot be loaded.
     */
    @FXML
    private void handleVolver(ActionEvent event) throws IOException {
        if (currentApplication != null && originalStatus != EstadoSolicitud.RECHAZADA
                && originalStatus != EstadoSolicitud.APROBADA
                && currentApplication.getStatus() == EstadoSolicitud.EN_REVISION) {
            try {
                applicationService.updateApplicationStatus(currentApplication.getId(),
                        EstadoSolicitud.PENDIENTE.name(), actingUserId);
                LOGGER.info("Application {} reverted to PENDIENTE status upon exiting review.",
                        currentApplication.getId());
            } catch (Exception e) {
                LOGGER.error("Error reverting application status to PENDIENTE for {}: {}",
                        currentApplication.getId(), e.getMessage());
                showAlert("Error", "No se pudo revertir el estado a PENDIENTE.",
                        Alert.AlertType.ERROR);
            }
        }
        sceneSwitcher.switchScene((javafx.scene.Node) event.getSource(),
                "/credit-officer-view.fxml", "Panel del Oficial de Crédito");
    }

    /**
     * Displays an alert dialog.
     *
     * @param title     The title of the alert.
     * @param message   The message content of the alert.
     * @param alertType The type of alert to display.
     */
    private void showAlert(String title, String message, Alert.AlertType alertType) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
