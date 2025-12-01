package org.jala.university.presentation.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID; // Import UUID
import java.util.stream.Collectors;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.VBox;
import org.jala.university.application.service.ApplicationService;
import org.jala.university.application.service.CardService;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.enums.EstadoSolicitud;
import org.jala.university.presentation.util.SceneSwitcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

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
    private ListView<String> listaDocumentos;
    @FXML
    private ProgressIndicator progressIndicator;

    private CreditCardApplication currentApplication;
    private UUID actingUserId; // New field to store the acting user's ID
    private final ApplicationService applicationService;
    private final SceneSwitcher sceneSwitcher;
    private final CardService cardService;

    @Autowired
    public EvaluacionSolicitudesController(
            ApplicationService applicationService,
            SceneSwitcher sceneSwitcher,
            CardService cardService) {
        this.applicationService = applicationService;
        this.sceneSwitcher = sceneSwitcher;
        this.cardService = cardService;
    }

    @FXML
    public void initialize() {
        panelDetalles.setVisible(false);
    }

    public void setApplication(CreditCardApplication application) {
        this.currentApplication = application;
        if (application != null) {
            lblIdSolicitud.setText(application.getRequestNumber());
            lblNombreCliente.setText(application.getFullName());
            lblDni.setText(application.getDocumentNumber());
            lblTelefono.setText(application.getPhoneNumber());
            lblEmail.setText(application.getEmail());
            String fullAddress = String.format("%s %s, %s, %s, %s %s",
                    Objects.toString(application.getAddressStreet(), ""),
                    Objects.toString(application.getAddressNumber(), ""),
                    Objects.toString(application.getAddressZone(), ""),
                    Objects.toString(application.getAddressCity(), ""),
                    Objects.toString(application.getAddressCountry(), ""),
                    Objects.toString(application.getAddressZipCode(), "")
            ).trim().replaceAll(",\\s*,", ",").replaceAll("^,\\s*", "").replaceAll(",\\s*$", "");
            lblDireccion.setText(fullAddress);

            lblEmpresa.setText(application.getCompanyName());
            lblCargo.setText(application.getPosition());
            lblAntiguedad.setText(String.format("%d meses",
                    application.getEmploymentTenureMonths()));
            lblTipoContrato.setText(application.getContractType());
            lblIngresoMensual.setText(String.format("%.2f", application.getMonthlyIncome()));
            lblEgresoMensual.setText(String.format("%.2f", application.getMonthlyExpenses()));
            lblOtrosIngresos.setText(String.format("%.2f", application.getOtherIncome()));
            lblCapacidadPago.setText(String.format("%.2f", application.getPaymentCapacity()));
            lblLimiteMaximo.setText(String.format("%.2f", application.getMaxCreditLimit()));

            if (application.getAttachedDocuments() != null
                    && !application.getAttachedDocuments().isEmpty()) {
                List<String> documentStrings = application.getAttachedDocuments().stream()
                                .map(doc -> doc.getDocumentType().name() + ": "
                                        + doc.getFileName())
                                .collect(Collectors.toCollection(ArrayList::new));
                listaDocumentos.getItems().setAll(documentStrings);
            } else {
                listaDocumentos.getItems().clear();
                listaDocumentos.getItems().add("No hay documentos adjuntos.");
            }

            panelDetalles.setVisible(true);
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
                applicationService.updateApplicationStatus(currentApplication.getId(),
                        EstadoSolicitud.APROBADA.name(), actingUserId); // Pass actingUserId
                cardService.createCard(currentApplication);
                System.out.println("Solicitud " + currentApplication.getRequestNumber()
                        + " aprobada y tarjeta creada.");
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
                        EstadoSolicitud.RECHAZADA.name(), actingUserId); // Pass actingUserId
                System.out.println("Solicitud " + currentApplication.getRequestNumber()
                        + " rechazada.");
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
        sceneSwitcher.switchScene((javafx.scene.Node) event.getSource(),
                "/credit-officer-view.fxml", "Panel del Oficial de Crédito");
    }

    private void showAlert(String title, String message, Alert.AlertType alertType) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
