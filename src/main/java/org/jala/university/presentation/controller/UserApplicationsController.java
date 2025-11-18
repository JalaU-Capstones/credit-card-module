package org.jala.university.presentation.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import org.jala.university.application.service.ApplicationService;
import org.jala.university.application.SessionManager;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.infrastructure.util.LoggerUtil;
import org.jala.university.presentation.util.SceneSwitcher;
import org.springframework.stereotype.Controller;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Controller for the 'User Applications' view.
 * This class is final to prevent extension.
 */
@Controller
public final class UserApplicationsController {

    @FXML
    private TableView<CreditCardApplication> applicationsTable;
    @FXML
    private TableColumn<CreditCardApplication, UUID> idColumn;
    @FXML
    private TableColumn<CreditCardApplication, LocalDate> dateColumn;
    @FXML
    private TableColumn<CreditCardApplication, String> cardTypeColumn;
    @FXML
    private TableColumn<CreditCardApplication, String> statusColumn;
    @FXML
    private DatePicker dateFilter;
    @FXML
    private ComboBox<String> statusFilter;

    private final ApplicationService applicationService;
    private final SessionManager sessionManager;
    private final SceneSwitcher sceneSwitcher;

    private final ObservableList<CreditCardApplication> applications =
            FXCollections.observableArrayList();

    /**
     * Constructor for UserApplicationsController.
     * Spring will inject dependencies.
     *
     * @param applicationService The service for application-related operations.
     * @param sessionManager     The manager for user session.
     * @param sceneSwitcher      The utility for switching scenes.
     */
    public UserApplicationsController(ApplicationService applicationService,
                                      SessionManager sessionManager,
                                      SceneSwitcher sceneSwitcher) {
        this.applicationService = applicationService;
        this.sessionManager = sessionManager;
        this.sceneSwitcher = sceneSwitcher;
    }

    /**
     * Initializes the controller.
     * This method is called automatically by JavaFX.
     */
    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        cardTypeColumn.setCellValueFactory(new PropertyValueFactory<>("cardTypeRequested"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        applicationsTable.setItems(applications);

        // Add double-click listener to the table
        applicationsTable.setOnMouseClicked(this::handleTableClick);
    }

    /**
     * Loads the applications for the current user.
     */
    public void loadApplications() {
        if (sessionManager.isUserAuthenticated()) {
            try {
                final List<CreditCardApplication> userApplications =
                        applicationService.getApplicationsByUserId(
                                sessionManager.getCurrentUser().getId());
                applications.setAll(userApplications);
                LoggerUtil.logInfo("Loaded applications for user: "
                        + sessionManager.getCurrentUser().getId());
            } catch (final SQLException e) {
                LoggerUtil.logSevere("Failed to load applications", e);
            }
        }
    }

    /**
     * Handles the filter action.
     */
    @FXML
    private void handleFilter() {
        if (sessionManager.isUserAuthenticated()) {
            try {
                List<CreditCardApplication> allApplications =
                        applicationService.getApplicationsByUserId(
                                sessionManager.getCurrentUser().getId());

                String selectedStatus = statusFilter.getSelectionModel().getSelectedItem();
                LocalDate selectedDate = dateFilter.getValue();

                List<CreditCardApplication> filteredApplications =
                        applicationService.filterApplications(
                                allApplications, selectedStatus, selectedDate);
                applications.setAll(filteredApplications);
            } catch (SQLException e) {
                LoggerUtil.logSevere("Failed to filter applications", e);
            }
        }
    }

    /**
     * Handles the clear filter action.
     */
    @FXML
    private void handleClearFilter() {
        statusFilter.getSelectionModel().clearSelection();
        dateFilter.setValue(null);
        loadApplications();
    }

    /**
     * Handles the action of returning to the main menu view.
     * This method is triggered when the "Volver" button is clicked.
     *
     * @param event The ActionEvent that triggered this method.
     * @throws IOException if the FXML file for the main view cannot be loaded.
     */
    @FXML
    private void handleVolver(ActionEvent event) throws IOException {
        sceneSwitcher.switchScene((javafx.scene.Node) event.getSource(),
                "/main-view.fxml", "Menú Principal");
        // Removed programmatic app.css application as it's handled in FXML
    }

    /**
     * Handles mouse click events on the applications table.
     * On a double-click, it navigates to the application detail view.
     *
     * @param event The MouseEvent that triggered this method.
     */
    private void handleTableClick(MouseEvent event) {
        if (event.getClickCount() == 2) { // Double-click
            CreditCardApplication selectedApplication = applicationsTable.getSelectionModel().getSelectedItem();
            if (selectedApplication != null) {
                try {
                    sceneSwitcher.switchScene(
                            (javafx.scene.Node) event.getSource(),
                            "/application_detail_view.fxml", // Updated FXML path
                            "Detalles de Solicitud",
                            (ApplicationDetailViewController controller) ->
                                    controller.setApplication(selectedApplication)
                    );
                    // Removed programmatic app.css application as it's handled in FXML
                } catch (IOException e) {
                    LoggerUtil.logSevere("Failed to load application detail view", e);
                }
            }
        }
    }
}
