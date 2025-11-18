package org.jala.university.presentation.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.infrastructure.persistence.dao.CreditCardApplicationDAO;
import org.jala.university.presentation.util.SceneSwitcher;
import org.springframework.stereotype.Controller;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.input.MouseEvent;

import java.io.IOException;
import java.time.format.DateTimeFormatter;

@Controller
public final class CreditOfficerViewController {

    @FXML
    private TableView<CreditCardApplication> applicationsTable;

    @FXML
    private TableColumn<CreditCardApplication, String> fullNameColumn;

    @FXML
    private TableColumn<CreditCardApplication, String> cardKindColumn;

    @FXML
    private TableColumn<CreditCardApplication, String> dateColumn;

    @FXML
    private TableColumn<CreditCardApplication, String> statusColumn;

    @FXML
    private TableColumn<CreditCardApplication, String> requestNumberColumn;

    // Sprint 2 Refactor: moved to evaluacion-solicitudes.fxml
    // @FXML
    // private Button approveButton;

    // Sprint 2 Refactor: moved to evaluacion-solicitudes.fxml
    // @FXML
    // private Button rejectButton;

    private final CreditCardApplicationDAO dao;
    private final SceneSwitcher sceneSwitcher;

    public CreditOfficerViewController(CreditCardApplicationDAO dao, SceneSwitcher sceneSwitcher) {
        this.dao = dao;
        this.sceneSwitcher = sceneSwitcher;
    }

    @FXML
    public void initialize() {

        cardKindColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        cellData.getValue().getCardTypeRequested() != null
                                ? cellData.getValue().getCardTypeRequested().toString()
                                : "N/A"
                )
        );

        dateColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        cellData.getValue().getSubmittedAt() != null // Changed from getSubmissionDate()
                                ? cellData.getValue().getSubmittedAt()
                                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                                : "—"
                )
        );


        fullNameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        requestNumberColumn.setCellValueFactory(new PropertyValueFactory<>("requestNumber"));

        loadApplications();
    }

    private void loadApplications() {
        ObservableList<CreditCardApplication> data =
                FXCollections.observableArrayList(dao.findAllSentApplications());
        applicationsTable.setItems(data);
    }

    @FXML
    private void handleTableClick(MouseEvent event) throws IOException {
        if (event.getClickCount() == 2) { // Double-click
            CreditCardApplication selectedApplication = applicationsTable.getSelectionModel().getSelectedItem();
            if (selectedApplication != null) {
                // Using the modified switchScene that accepts a Node
                sceneSwitcher.switchScene(
                        (javafx.scene.Node) event.getSource(), // Pass the Node directly
                        "/evaluacion-solicitudes.fxml", // Corrected path to be absolute
                        "Evaluación de Solicitud",
                        (EvaluacionSolicitudesController controller) -> controller.setApplication(selectedApplication)
                );
            }
        }
    }

    /**
     * Handles the action of returning to the main menu.
     * This method is triggered when the "Volver al Menú Principal" button is clicked.
     *
     * @param event The ActionEvent that triggered this method.
     * @throws IOException if the FXML file for the main view cannot be loaded.
     */
    @FXML
    private void handleVolverAlMenuPrincipal(ActionEvent event) throws IOException {
        sceneSwitcher.switchScene((javafx.scene.Node) event.getSource(),
                "/main-view.fxml", "Menú Principal");
    }

    // Sprint 2 Refactor: moved to evaluacion-solicitudes.fxml
    // @FXML
    // private void onApproveApplication() {
    //     CreditCardApplication selected = applicationsTable.getSelectionModel().getSelectedItem();
    //     if (selected != null) {
    //         dao.updateApplicationStatus(selected.getId(), "APPROVED"); // Changed from getRequestId()
    //         loadApplications();
    //     }
    // }

    // Sprint 2 Refactor: moved to evaluacion-solicitudes.fxml
    // @FXML
    // private void onRejectApplication() {
    //     CreditCardApplication selected = applicationsTable.getSelectionModel().getSelectedItem();
    //     if (selected != null) {
    //         dao.updateApplicationStatus(selected.getId(), "REJECTED"); // Changed from getRequestId()
    //         loadApplications();
    //     }
    // }
}
