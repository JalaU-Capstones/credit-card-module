package org.jala.university.presentation.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import org.jala.university.application.service.SessionService; // Import SessionService
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.infrastructure.persistence.dao.CreditCardApplicationDAO;
import org.jala.university.presentation.util.SceneSwitcher;
import org.springframework.stereotype.Controller;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.input.MouseEvent;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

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

    private final CreditCardApplicationDAO creditCardApplicationDAO;
    private final SceneSwitcher sceneSwitcher;
    private final SessionService sessionService; // Injected SessionService

    public CreditOfficerViewController(CreditCardApplicationDAO creditCardApplicationDAO,
                                       SceneSwitcher sceneSwitcher,
                                       SessionService sessionService) { // Added SessionService
        this.creditCardApplicationDAO = creditCardApplicationDAO;
        this.sceneSwitcher = sceneSwitcher;
        this.sessionService = sessionService; // Assigned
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
                        cellData.getValue().getSubmittedAt() != null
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
                FXCollections.observableArrayList(creditCardApplicationDAO.findAll());
        applicationsTable.setItems(data);
    }

    @FXML
    private void handleTableClick(MouseEvent event) throws IOException {
        if (event.getClickCount() == 2) { // Double-click
            CreditCardApplication selectedApplication = applicationsTable.getSelectionModel().getSelectedItem();
            if (selectedApplication != null) {
                UUID actingUserId = sessionService.getCurrentUserId(); // Get acting user ID
                sceneSwitcher.switchScene(
                        (javafx.scene.Node) event.getSource(),
                        "/evaluacion-solicitudes.fxml",
                        "Evaluación de Solicitud",
                        (EvaluacionSolicitudesController controller) -> {
                            controller.setApplication(selectedApplication);
                            controller.setActingUserId(actingUserId); // Pass acting user ID
                        }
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
}
