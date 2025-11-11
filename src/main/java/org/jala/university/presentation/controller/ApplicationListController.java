package org.jala.university.presentation.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;
import org.jala.university.application.ApplicationService;
import org.jala.university.application.SessionManager;
import org.jala.university.domain.entity.Application;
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
    private TableView<Application> applicationsTable;
    @FXML
    private TableColumn<Application, UUID> idColumn;
    @FXML
    private TableColumn<Application, LocalDate> dateColumn;
    @FXML
    private TableColumn<Application, String> cardTypeColumn;
    @FXML
    private TableColumn<Application, String> statusColumn;
    @FXML
    private DatePicker dateFilter;
    @FXML
    private ComboBox<String> statusFilter;

    private ApplicationService applicationService;
    private SessionManager sessionManager;

    private final ObservableList<Application> applications = FXCollections.observableArrayList();

    /**
     * Initializes the controller.
     * This method is called automatically by JavaFX.
     */
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("submissionDate"));
        cardTypeColumn.setCellValueFactory(new PropertyValueFactory<>("cardType"));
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
                final List<Application> userApplications = applicationService.getApplicationsByUserId(
                        sessionManager.getCurrentUser().getId());
                applications.setAll(userApplications);
                LoggerUtil.logInfo("Loaded applications for user: " + sessionManager.getCurrentUser().getId());
            } catch (final SQLException e) {
                LoggerUtil.logSevere("Failed to load applications", e);
            }
        }
    }
}
