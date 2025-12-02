package org.jala.university.presentation.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import org.jala.university.application.service.SessionService;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.enums.EstadoSolicitud;
import org.jala.university.infrastructure.persistence.dao.CreditCardApplicationDAO;
import org.jala.university.presentation.util.SceneSwitcher;
import org.springframework.stereotype.Controller;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.input.MouseEvent;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Controller for the Credit Officer's view, displaying credit card applications for review.
 * This class manages the table of applications, allows navigation to application evaluation,
 * and refreshes the list of applications.
 */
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

    @FXML
    private javafx.scene.control.Button refreshButton;

    private final CreditCardApplicationDAO creditCardApplicationDAO;
    private final SceneSwitcher sceneSwitcher;
    private final SessionService sessionService;

    /**
     * Constructs a CreditOfficerViewController with necessary dependencies.
     *
     * @param creditCardApplicationDAO DAO for CreditCardApplication entities.
     * @param sceneSwitcher            Utility for switching scenes.
     * @param sessionService           Service for managing user sessions.
     */
    public CreditOfficerViewController(CreditCardApplicationDAO creditCardApplicationDAO,
                                       SceneSwitcher sceneSwitcher,
                                       SessionService sessionService) {
        this.creditCardApplicationDAO = creditCardApplicationDAO;
        this.sceneSwitcher = sceneSwitcher;
        this.sessionService = sessionService;
    }

    /**
     * Initializes the controller. This method is called by JavaFX after the FXML file has been loaded.
     */
    @FXML
    public void initialize() {
        // Configure cell value factories for table columns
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

    /**
     * Loads credit card applications from the DAO and populates the table.
     * Ensures that the fullName field is populated for display.
     */
    private void loadApplications() {
        List<EstadoSolicitud> desiredStatuses = Arrays.asList(
            EstadoSolicitud.EN_REVISION,
            EstadoSolicitud.RECHAZADA,
            EstadoSolicitud.ENVIADA,
            EstadoSolicitud.PENDIENTE
        );
        List<CreditCardApplication> applications = creditCardApplicationDAO.findByStatuses(desiredStatuses);

        // Ensure fullName is populated for display in the table
        applications.forEach(app -> {
            if (app.getFullName() == null || app.getFullName().isBlank()) {
                app.setFullName("N/A"); // Fallback if fullName is null or blank
            }
        });

        ObservableList<CreditCardApplication> data = FXCollections.observableArrayList(applications);
        applicationsTable.setItems(data);
    }

    /**
     * Handles double-click events on the applications table.
     * Navigates to the application evaluation view for the selected application.
     *
     * @param event The MouseEvent that triggered this method.
     * @throws IOException if the FXML file for the evaluation view cannot be loaded.
     */
    @FXML
    private void handleTableClick(MouseEvent event) throws IOException {
        if (event.getClickCount() == 2) {
            CreditCardApplication selectedApplication = applicationsTable.getSelectionModel().getSelectedItem();
            if (selectedApplication != null) {
                UUID actingUserId = sessionService.getCurrentUserId();
                sceneSwitcher.switchScene(
                        (javafx.scene.Node) event.getSource(),
                        "/evaluacion-solicitudes.fxml",
                        "Evaluación de Solicitud",
                        (EvaluacionSolicitudesController controller) -> {
                            controller.setApplication(selectedApplication);
                            controller.setActingUserId(actingUserId);
                        }
                );
            }
        }
    }

    /**
     * Handles the action to refresh the list of applications.
     *
     * @param event The ActionEvent that triggered this method.
     */
    @FXML
    private void handleRefreshApplications(ActionEvent event) {
        loadApplications();
    }

    /**
     * Handles the action of returning to the main menu.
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
