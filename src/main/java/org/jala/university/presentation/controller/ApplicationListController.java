package org.jala.university.presentation.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;
import org.jala.university.application.service.ApplicationService;
import org.jala.university.application.SessionManager;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.infrastructure.util.LoggerUtil;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Controller for the 'My Applications' view.
 * This class is final to prevent extension.
 */
public final class ApplicationListController {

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

    private ApplicationService applicationService;
    private SessionManager sessionManager;

    private final ObservableList<CreditCardApplication> applications = FXCollections.observableArrayList();

    /**
     * Initializes the controller.
     * This method is called automatically by JavaFX.
     */
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        cardTypeColumn.setCellValueFactory(new PropertyValueFactory<>("cardTypeRequested"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        applicationsTable.setItems(applications);
    }

    /**
     * Sets the application service.
     * @param service The application service.
     */
    public void setApplicationService(final ApplicationService service) {
        this.applicationService = service;
    }

    /**
     * Sets the session manager.
     * @param manager The session manager.
     */
    public void setSessionManager(final SessionManager manager) {
        this.sessionManager = manager;
    }

    /**
     * Loads the applications for the current user.
     */
    public void loadApplications() {
        if (sessionManager.isUserAuthenticated()) {
            try {
                final List<CreditCardApplication> userApplications = applicationService.getApplicationsByUserId(
                        sessionManager.getCurrentUser().getId());
                applications.setAll(userApplications);
                LoggerUtil.logInfo("Loaded applications for user: " + sessionManager.getCurrentUser().getId());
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
                List<CreditCardApplication> allApplications = applicationService.getApplicationsByUserId(
                        sessionManager.getCurrentUser().getId());

                String selectedStatus = statusFilter.getSelectionModel().getSelectedItem();
                LocalDate selectedDate = dateFilter.getValue();

                List<CreditCardApplication> filteredApplications = applicationService.filterApplications(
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
}
