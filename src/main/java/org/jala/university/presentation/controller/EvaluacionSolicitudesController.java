package org.jala.university.presentation.controller;

import java.io.IOException;
import java.util.ArrayList; // Added import for ArrayList
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.VBox;
import org.jala.university.application.service.CardService;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.infrastructure.persistence.dao.CreditCardApplicationDAO;
import org.jala.university.presentation.util.SceneSwitcher;
import org.springframework.stereotype.Controller;

@Controller
public final class EvaluacionSolicitudesController {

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
    private final CreditCardApplicationDAO creditCardApplicationDAO;
    private final SceneSwitcher sceneSwitcher;
    private final CardService cardService;

    public EvaluacionSolicitudesController(
            CreditCardApplicationDAO creditCardApplicationDAO,
            SceneSwitcher sceneSwitcher,
            CardService cardService) {
        this.creditCardApplicationDAO = creditCardApplicationDAO;
        this.sceneSwitcher = sceneSwitcher;
        this.cardService = cardService;
    }

    @FXML
    public void initialize() {
        // Initialize any components or hide elements if necessary
        panelDetalles.setVisible(false); // Hide details until an application is set
    }

    public void setApplication(CreditCardApplication application) {
        this.currentApplication = application;
        if (application != null) {
            lblIdSolicitud.setText(application.getRequestNumber());
            lblNombreCliente.setText(application.getFullName());
            lblDni.setText(application.getDocumentNumber());
            lblTelefono.setText(application.getPhoneNumber());
            lblEmail.setText(application.getEmail());
            // Corrected: getAddress() -> concatenate address fields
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
            // Corrected: getSeniority() -> getEmploymentTenureMonths()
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

    @FXML
    private void handleAprobar(ActionEvent event) throws IOException {
        if (currentApplication != null) {
            creditCardApplicationDAO.updateApplicationStatus(currentApplication.getId(), "APPROVED");
            cardService.createCard(currentApplication);
            System.out.println("Solicitud " + currentApplication.getRequestNumber() + " aprobada y tarjeta creada.");
            // Corrected: Pass Node directly
            sceneSwitcher.switchScene((javafx.scene.Node) event.getSource(),
                    "/credit-officer-view.fxml", "Panel del Oficial de Crédito"); // Corrected path
        }
    }

    @FXML
    private void handleRechazar(ActionEvent event) throws IOException {
        if (currentApplication != null) {
            creditCardApplicationDAO.updateApplicationStatus(currentApplication.getId(), "REJECTED");
            System.out.println("Solicitud " + currentApplication.getRequestNumber() + " rechazada.");
            // Corrected: Pass Node directly
            sceneSwitcher.switchScene((javafx.scene.Node) event.getSource(),
                    "/credit-officer-view.fxml", "Panel del Oficial de Crédito"); // Corrected path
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
}
