package org.jala.university.presentation.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import org.jala.university.application.service.ApplicationService;
import org.jala.university.application.service.SessionService;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.enums.EstadoSolicitud;
import org.jala.university.presentation.util.SceneSwitcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;

/**
 * Controller for the user's applications view.
 * This class is designed for extension and is not final.
 */
@Controller
public class UserApplicationsController {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserApplicationsController.class);

    @FXML private TableView<CreditCardApplication> applicationsTable;
    @FXML private TableColumn<CreditCardApplication, String> idColumn; // Usamos idColumn del FXML
    @FXML private TableColumn<CreditCardApplication, LocalDate> dateColumn;
    @FXML private TableColumn<CreditCardApplication, String> cardTypeColumn;
    @FXML private TableColumn<CreditCardApplication, String> statusColumn;
    @FXML private DatePicker dateFilter;
    @FXML private ComboBox<String> statusFilter;

    private final ApplicationService applicationService;
    private final SessionService sessionService;
    private final SceneSwitcher sceneSwitcher;

    private final ObservableList<CreditCardApplication> applications = FXCollections.observableArrayList();

    /**
     * Constructs a UserApplicationsController with the necessary dependencies.
     * This method can be overridden by subclasses if customization is required.
     *
     * @param applicationService The service for managing applications.
     * @param sessionService     The service for managing user session information.
     * @param sceneSwitcher      The utility for switching scenes.
     */
    public UserApplicationsController(
            final ApplicationService applicationService,
            final SessionService sessionService,
            final SceneSwitcher sceneSwitcher) {
        this.applicationService = applicationService;
        this.sessionService = sessionService;
        this.sceneSwitcher = sceneSwitcher;
    }

    /**
     * Initializes the controller after its root element has been processed.
     * This method can be overridden by subclasses if customization is required.
     */
    @FXML
    public void initialize() {
        if (sessionService.getCurrentUserId() == null) {
            try {
                sceneSwitcher.switchScene(applicationsTable, "/login-view.fxml", "Login");
            } catch (IOException e) {
                LOGGER.error("Failed to switch to login view", e);
            }
            return;
        }

        // Corregido: Usar idColumn que sí existe en el FXML para la propiedad "requestNumber"
        idColumn.setCellValueFactory(new PropertyValueFactory<>("requestNumber"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        cardTypeColumn.setCellValueFactory(new PropertyValueFactory<>("cardTypeRequested"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        applicationsTable.setItems(applications);
        applicationsTable.setOnMouseClicked(this::handleTableClick);

        statusFilter.setItems(FXCollections.observableArrayList(
                java.util.Arrays.stream(EstadoSolicitud.values())
                        .map(EstadoSolicitud::name)
                        .collect(Collectors.toList())
        ));

        loadApplications();
    }

    /**
     * Loads the applications for the current user into the table.
     * This method can be overridden by subclasses if customization is required.
     */
    public void loadApplications() {
        UUID currentUserId = sessionService.getCurrentUserId();
        if (currentUserId != null) {
            try {
                final List<CreditCardApplication> userApplications =
                        applicationService.getApplicationsByUserId(currentUserId);
                applications.setAll(userApplications);
                LOGGER.info("Loaded {} applications for user: {}", userApplications.size(), currentUserId);
            } catch (final Exception e) {
                LOGGER.error("Failed to load applications", e);
            }
        }
    }

    /**
     * Handles the action of filtering the applications.
     * This method can be overridden by subclasses if customization is required.
     */
    @FXML
    private void handleFilter() {
        UUID currentUserId = sessionService.getCurrentUserId();
        if (currentUserId != null) {
            try {
                List<CreditCardApplication> allApplications =
                        applicationService.getApplicationsByUserId(currentUserId);

                String selectedStatusString = statusFilter.getSelectionModel().getSelectedItem();
                EstadoSolicitud selectedStatus = null;
                if (selectedStatusString != null && !selectedStatusString.isEmpty()) {
                    selectedStatus = EstadoSolicitud.valueOf(selectedStatusString);
                }
                LocalDate selectedDate = dateFilter.getValue();

                final EstadoSolicitud finalSelectedStatus = selectedStatus;
                List<CreditCardApplication> filteredApplications = allApplications.stream()
                        .filter(app -> (finalSelectedStatus == null || app.getStatus() == finalSelectedStatus))
                        .filter(app -> (selectedDate == null || app.getCreatedAt().toLocalDate().equals(selectedDate)))
                        .collect(Collectors.toList());

                applications.setAll(filteredApplications);
            } catch (Exception e) {
                LOGGER.error("Failed to filter applications", e);
            }
        }
    }

    /**
     * Handles the action of clearing the filters.
     * This method can be overridden by subclasses if customization is required.
     */
    @FXML
    private void handleClearFilter() {
        statusFilter.getSelectionModel().clearSelection();
        dateFilter.setValue(null);
        loadApplications();
    }

    /**
     * Handles the action of returning to the main menu.
     * This method can be overridden by subclasses if customization is required.
     *
     * @param event The ActionEvent that triggered this method.
     * @throws IOException if the FXML file for the main view cannot be loaded.
     */
    @FXML
    private void handleVolver(final ActionEvent event) throws IOException {
        sceneSwitcher.switchScene(event, "/main-view.fxml", "Main View");
    }

    /**
     * Handles mouse clicks on the table.
     * If a double-click occurs on an application, it navigates to the application detail view.
     *
     * @param event The MouseEvent that triggered this method.
     */
    private void handleTableClick(final MouseEvent event) {
        if (event.getClickCount() == 2) {
            CreditCardApplication selectedApplication = applicationsTable.getSelectionModel().getSelectedItem();
            if (selectedApplication != null) {
                LOGGER.info("Double-clicked on application: {}", selectedApplication.getRequestNumber());
                try {
                    sceneSwitcher.switchScene(
                            (javafx.scene.Node) event.getSource(),
                            "/application_detail_view.fxml",
                            "Detalle de Solicitud",
                            (ApplicationDetailViewController controller)
                                    -> controller.setApplication(selectedApplication)
                    );
                } catch (IOException e) {
                    LOGGER.error("Failed to open application detail view for application {}: {}",
                            selectedApplication.getRequestNumber(), e.getMessage(), e);
                    // Optionally show an alert to the user
                }
            }
        }
    }
}
