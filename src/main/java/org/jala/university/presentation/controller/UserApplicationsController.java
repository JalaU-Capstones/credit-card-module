package org.jala.university.presentation.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import org.jala.university.ServiceFactory;
import org.jala.university.application.service.CreditCardService;
import org.jala.university.application.service.SessionService;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.presentation.util.SceneSwitcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public final class UserApplicationsController {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserApplicationsController.class);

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

    private final CreditCardService creditCardService;
    private final SessionService sessionService;
    private final SceneSwitcher sceneSwitcher;

    private final ObservableList<CreditCardApplication> applications =
            FXCollections.observableArrayList();

    public UserApplicationsController() {
        ServiceFactory serviceFactory = ServiceFactory.getInstance();
        this.creditCardService = serviceFactory.createCreditCardService();
        this.sessionService = serviceFactory.createSessionService();
        this.sceneSwitcher = new SceneSwitcher();
    }

    @FXML
    public void initialize() {
        if (sessionService.getCurrentUserId() == null) {
            try {
                sceneSwitcher.switchScene(applicationsTable.getScene(), "/view/LoginView.fxml");
            } catch (IOException e) {
                LOGGER.error("Failed to switch to login view", e);
            }
            return;
        }

        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        cardTypeColumn.setCellValueFactory(new PropertyValueFactory<>("cardTypeRequested"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        applicationsTable.setItems(applications);
        applicationsTable.setOnMouseClicked(this::handleTableClick);

        loadApplications();
    }

    public void loadApplications() {
        UUID currentUserId = sessionService.getCurrentUserId();
        if (currentUserId != null) {
            try {
                final List<CreditCardApplication> userApplications =
                        creditCardService.getApplicationsByUserId(currentUserId);
                applications.setAll(userApplications);
                LOGGER.info("Loaded applications for user: {}", currentUserId);
            } catch (final Exception e) {
                LOGGER.error("Failed to load applications", e);
            }
        }
    }

    @FXML
    private void handleFilter() {
        UUID currentUserId = sessionService.getCurrentUserId();
        if (currentUserId != null) {
            try {
                List<CreditCardApplication> allApplications =
                        creditCardService.getApplicationsByUserId(currentUserId);

                String selectedStatus = statusFilter.getSelectionModel().getSelectedItem();
                LocalDate selectedDate = dateFilter.getValue();

                List<CreditCardApplication> filteredApplications = allApplications.stream()
                    .filter(app -> (selectedStatus == null || app.getStatus().name().equalsIgnoreCase(selectedStatus)))
                    .filter(app -> (selectedDate == null || app.getCreatedAt().toLocalDate().equals(selectedDate)))
                    .collect(Collectors.toList());

                applications.setAll(filteredApplications);
            } catch (Exception e) {
                LOGGER.error("Failed to filter applications", e);
            }
        }
    }

    @FXML
    private void handleClearFilter() {
        statusFilter.getSelectionModel().clearSelection();
        dateFilter.setValue(null);
        loadApplications();
    }

    @FXML
    private void handleVolver(ActionEvent event) throws IOException {
        sceneSwitcher.switchScene(((Node) event.getSource()).getScene(), "/view/MainView.fxml");
    }

    private void handleTableClick(MouseEvent event) {
        if (event.getClickCount() == 2) { // Double-click
            CreditCardApplication selectedApplication = applicationsTable.getSelectionModel().getSelectedItem();
            if (selectedApplication != null) {
                try {
                    // Suponiendo que tienes un controlador de detalles y una vista FXML
                    // sceneSwitcher.switchScene(
                    //         ((Node) event.getSource()).getScene(),
                    //         "/view/ApplicationDetailView.fxml",
                    //         (ApplicationDetailViewController controller) ->
                    //                 controller.setApplication(selectedApplication)
                    // );
                    LOGGER.info("Action 'handleTableClick' is not yet implemented.");
                } catch (Exception e) {
                    LOGGER.error("Failed to load application detail view", e);
                }
            }
        }
    }
}
