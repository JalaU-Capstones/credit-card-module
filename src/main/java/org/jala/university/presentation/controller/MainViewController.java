package org.jala.university.presentation.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.stage.Stage;
import org.jala.university.application.service.ApplicationService;
import org.jala.university.application.service.CardService;
import org.jala.university.application.service.SessionService;
import org.jala.university.domain.entity.Card;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.entity.User;
import org.jala.university.domain.enums.CardStatus;
import org.jala.university.domain.enums.EstadoSolicitud;
import org.jala.university.domain.enums.UserRole;
import org.jala.university.presentation.state.FormularioState;
import org.jala.university.presentation.util.SceneSwitcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.io.IOException;
import java.util.List;
import java.util.Optional; // Import Optional
import java.util.UUID;

/**
 * Controller for the main application view.
 * This class manages the display logic based on the authenticated user's role and card status,
 * and handles navigation to various parts of the application.
 */
@Controller
public class MainViewController {

    private static final Logger LOGGER = LoggerFactory.getLogger(MainViewController.class);

    @FXML
    private Label welcomeLabel;
    @FXML
    private FlowPane buttonContainer;
    @FXML
    private Button newCardButton;
    @FXML
    private Button applicationsButton;
    @FXML
    private Button notificationsButton;
    @FXML
    private Button seeCardButton;
    @FXML
    private Button buyButton;
    @FXML
    private Button movementsButton;
    @FXML
    private Button logoutButton;
    @FXML
    private Button adminCardsButton;

    private final SceneSwitcher sceneSwitcher;
    private final SessionService sessionService;
    private final CardService cardService;
    private final ApplicationService applicationService;
    private final FormularioState formularioState;
    private UUID currentUserId;

    /**
     * Constructs a MainViewController with necessary dependencies.
     *
     * @param sceneSwitcher      The utility for switching scenes.
     * @param sessionService     The service for managing user sessions.
     * @param cardService        The service for card-related operations.
     * @param applicationService The service for credit card application logic.
     * @param formularioState    The state object for the application form.
     */
    @Autowired
    public MainViewController(
            final SceneSwitcher sceneSwitcher,
            final SessionService sessionService,
            final CardService cardService,
            final ApplicationService applicationService,
            final FormularioState formularioState) {
        this.sceneSwitcher = sceneSwitcher;
        this.sessionService = sessionService;
        this.cardService = cardService;
        this.applicationService = applicationService;
        this.formularioState = formularioState;
    }

    /**
     * Initializes the main view controller.
     * This method is called by JavaFX after the FXML file has been loaded.
     */
    @FXML
    public void initialize() {
        refreshForm();
    }

    /**
     * Refreshes the UI content and configures the view according to the authenticated user's role and state.
     */
    public void refreshForm() {
        LOGGER.info("Refreshing MainViewController UI...");
        configureViewForUser();
    }

    /**
     * Configures the view based on the current user's role.
     */
    private void configureViewForUser() {
        User currentUser = sessionService.getCurrentUser();
        if (currentUser == null || currentUser.getId() == null) {
            LOGGER.warn("No user in session or user ID is null, redirecting to login.");
            redirectToLogin();
            return;
        }

        this.currentUserId = currentUser.getId();
        final String displayName = getDisplayName(currentUser);
        final UserRole userRole = currentUser.getRole();

        hideAllButtons();
        logoutButton.setVisible(true);
        logoutButton.setManaged(true);
        logoutButton.setOnAction(this::handleCerrarSesion);

        if (userRole == null) {
            LOGGER.warn("User ID: {} has a null role. Showing default customer view.", currentUserId);
            showNewCustomerView(displayName);
            return;
        }

        switch (userRole) {
            case USER -> handleUserView(currentUserId, displayName);
            case OFICIAL_CREDITO -> handleCreditOfficerView(displayName);
            case ADMIN -> handleAdminView(displayName);
            default -> {
                LOGGER.warn("Unsupported role '{}' for user ID: {}. Showing default customer view.",
                        userRole.name(), currentUserId);
                showNewCustomerView(displayName);
            }
        }
    }

    /**
     * Handles the view configuration for a user with the USER role.
     *
     * @param userId      The ID of the current user.
     * @param displayName The display name of the user.
     */
    private void handleUserView(final UUID userId, final String displayName) {
        Optional<Card> userCard = getUserCard(userId); // Get Optional<Card>
        boolean hasSubmittedApplications = userHasSubmittedApplications(userId);

        if (userCard.isPresent()) {
            displayUserCardFeatures(displayName, userCard.get()); // Pass the Card object
        } else if (hasSubmittedApplications) {
            showCustomerWithApplicationsView(displayName);
        } else {
            showNewCustomerView(displayName);
        }
    }

    /**
     * Displays the view for a new customer without a card or submitted applications.
     *
     * @param displayName The display name of the user.
     */
    private void showNewCustomerView(final String displayName) {
        welcomeLabel.setText(String.format("Bienvenido, %s", displayName));
        newCardButton.setVisible(true);
        newCardButton.setManaged(true);
        newCardButton.setOnAction(this::handleSolicitarTarjeta);
        LOGGER.info("Displaying new customer view for user: {}", displayName);
    }

    /**
     * Displays the view for a customer with submitted applications but no active card.
     *
     * @param displayName The display name of the user.
     */
    private void showCustomerWithApplicationsView(final String displayName) {
        welcomeLabel.setText(String.format("Gusto tenerte nuevamente aquí, %s", displayName));
        applicationsButton.setVisible(true);
        applicationsButton.setManaged(true);
        applicationsButton.setText("Mis Solicitudes Enviadas");
        applicationsButton.setOnAction(this::handleMisSolicitudes);
        notificationsButton.setVisible(true);
        notificationsButton.setManaged(true);
        notificationsButton.setOnAction(this::handleVerNotificaciones);
        LOGGER.info("Displaying customer with submitted applications view for user: {}", displayName);
    }

    /**
     * Displays the view for a customer with an associated card, adjusting button states based on card status.
     *
     * @param displayName The display name of the user.
     * @param card        The associated card of the user.
     */
    private void displayUserCardFeatures(final String displayName, final Card card) {
        welcomeLabel.setText(String.format("¿Preparado para gastar como millonario?, %s", displayName));
        seeCardButton.setVisible(true);
        seeCardButton.setManaged(true);
        seeCardButton.setOnAction(this::handleVerTarjeta);
        notificationsButton.setVisible(true);
        notificationsButton.setManaged(true);
        notificationsButton.setOnAction(this::handleVerNotificaciones);
        buyButton.setVisible(true);
        buyButton.setManaged(true);
        movementsButton.setVisible(true);
        movementsButton.setManaged(true);
        movementsButton.setOnAction(this::handleMovimientos); // Set action for movements button

        // Logic to enable/disable buttons based on card status
        if (card.getStatus() == CardStatus.PENDING_ACTIVATION) {
            buyButton.setDisable(true);
            movementsButton.setDisable(true);
            LOGGER.info("User {} has card in PENDING_ACTIVATION status. Buy and Movements buttons disabled.",
                    displayName);
        } else if (card.getStatus() == CardStatus.ACTIVE) {
            buyButton.setDisable(false);
            movementsButton.setDisable(false);
            buyButton.setOnAction(this::handleComprar);
            LOGGER.info("User {} has card in ACTIVE status. Buy and Movements buttons enabled.", displayName);
        } else if (card.getStatus() == CardStatus.BLOCKED) {
            buyButton.setDisable(true);
            movementsButton.setDisable(false); // Movements still visible and enabled
            LOGGER.info("User {} has card in BLOCKED status. Buy button disabled, Movements enabled.", displayName);
        } else {
            // Default for other statuses (e.g., INACTIVE, EXPIRED)
            buyButton.setDisable(true);
            movementsButton.setDisable(true);
            LOGGER.warn("User {} has card in unsupported status {}. Buy and Movements buttons disabled.",
                    displayName, card.getStatus());
        }
    }

    /**
     * Handles the view configuration for a credit officer.
     *
     * @param displayName The display name of the credit officer.
     */
    private void handleCreditOfficerView(final String displayName) {
        welcomeLabel.setText(String.format("¿Qué tal las solicitudes de tarjetas hoy?, %s", displayName));
        applicationsButton.setVisible(true);
        applicationsButton.setManaged(true);
        applicationsButton.setText("Solicitudes");
        applicationsButton.setOnAction(this::handleVerSolicitudesOfficer);
        notificationsButton.setVisible(true);
        notificationsButton.setManaged(true);
        notificationsButton.setOnAction(this::handleVerNotificaciones);
        LOGGER.info("Displaying credit officer view for user: {}", displayName);
    }

    /**
     * Handles the view configuration for an administrator.
     *
     * @param displayName The display name of the administrator.
     */
    private void handleAdminView(final String displayName) {
        welcomeLabel.setText(String.format("Panel de Administración, %s", displayName));
        adminCardsButton.setVisible(true);
        adminCardsButton.setManaged(true);
        adminCardsButton.setOnAction(this::handleVerTodasLasTarjetas);
        notificationsButton.setVisible(true);
        notificationsButton.setManaged(true);
        notificationsButton.setOnAction(this::handleVerNotificaciones);
        LOGGER.info("Displaying admin view for user: {}", displayName);
    }

    /**
     * Retrieves the display name for a user.
     *
     * @param user The user object.
     * @return The formatted display name.
     */
    private String getDisplayName(final User user) {
        if (user == null) {
            return "Usuario";
        }
        String firstName = user.getFirstName();
        String lastName = user.getLastName();
        if (firstName != null && !firstName.isBlank()) {
            return lastName != null && !lastName.isBlank() ? firstName + " " + lastName : firstName;
        } else if (user.getUsername() != null && !user.getUsername().isBlank()) {
            return user.getUsername();
        }
        return "Usuario";
    }

    /**
     * Redirects the user to the login view.
     */
    private void redirectToLogin() {
        try {
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            sceneSwitcher.switchScene(stage, "/login-view.fxml", "Login");
        } catch (IOException e) {
            LOGGER.error("Failed to switch to login view after session error.", e);
            showAlert(Alert.AlertType.ERROR, "Error de Navegación",
                    "No se pudo redirigir a la pantalla de inicio de sesión.");
        }
    }

    /**
     * Hides and unmanages all dynamic buttons in the view.
     */
    private void hideAllButtons() {
        newCardButton.setVisible(false);
        newCardButton.setManaged(false);
        applicationsButton.setVisible(false);
        applicationsButton.setManaged(false);
        notificationsButton.setVisible(false);
        notificationsButton.setManaged(false);
        seeCardButton.setVisible(false);
        seeCardButton.setManaged(false);
        buyButton.setVisible(false);
        buyButton.setManaged(false);
        movementsButton.setVisible(false);
        movementsButton.setManaged(false);
        adminCardsButton.setVisible(false);
        adminCardsButton.setManaged(false);
    }

    /**
     * Checks if the current user has an associated card.
     *
     * @param userId The ID of the user.
     * @return An Optional containing the Card if found, otherwise empty.
     */
    private Optional<Card> getUserCard(final UUID userId) {
        try {
            Optional<Card> card = cardService.findByUserId(userId); // Assuming findByUserId returns Optional
            LOGGER.debug("User {} {} a card.", userId, (card.isPresent() ? "HAS" : "DOES NOT HAVE"));
            return card;
        } catch (Exception e) {
            LOGGER.error("Error checking user card existence for user {}: {}", userId, e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Checks if the current user has submitted credit card applications.
     *
     * @param userId The ID of the user.
     * @return true if the user has submitted applications, false otherwise.
     */
    private boolean userHasSubmittedApplications(final UUID userId) {
        try {
            List<CreditCardApplication> submittedApps = applicationService.getApplicationsByUserId(userId);
            boolean hasSubmitted = submittedApps != null && !submittedApps.isEmpty()
                                   && submittedApps.stream()
                    .anyMatch(app -> app.getStatus() == EstadoSolicitud.ENVIADA);
            LOGGER.debug("User {} {} submitted applications.", userId, (hasSubmitted ? "HAS" : "DOES NOT HAVE"));
            return hasSubmitted;
        } catch (Exception e) {
            LOGGER.error("Error checking submitted applications for user {}: {}", userId, e.getMessage());
            return false;
        }
    }

    /**
     * Handles the action to view card details.
     *
     * @param event the action event.
     */
    @FXML
    public void handleVerTarjeta(final ActionEvent event) {
        try {
            if (currentUserId != null) {
                sceneSwitcher.switchSceneToSeeCard(event, "/see-card.fxml", "Mi Tarjeta", currentUserId);
            } else {
                LOGGER.warn("Attempted to view card without a logged-in user.");
                showAlert(Alert.AlertType.ERROR, "Error de Sesión", "Debe iniciar sesión para ver su tarjeta.");
            }
        } catch (IOException e) {
            LOGGER.error("Failed to open see-card view: {}", e.getMessage());
            showAlert(Alert.AlertType.ERROR, "Error", "No se pudo abrir la vista de tarjeta.");
        }
    }

    /**
     * Handles the action to request a new card.
     *
     * @param event the action event.
     */
    @FXML
    public void handleSolicitarTarjeta(final ActionEvent event) {
        try {
            if (currentUserId == null) {
                LOGGER.warn("Attempted to solicit card without a logged-in user.");
                showAlert(Alert.AlertType.ERROR, "Error de Sesión", "Debe iniciar sesión para solicitar una tarjeta.");
                return;
            }

            formularioState.clear();
            formularioState.prepareForNewApplication(currentUserId);
            LOGGER.info("Opening new credit card application form for user: {}", currentUserId);
            sceneSwitcher.switchScene(event, "/Formulario.fxml", "Nueva Solicitud");
        } catch (IOException e) {
            LOGGER.error("Failed to open Formulario view", e);
            showAlert(Alert.AlertType.ERROR, "Error", "No se pudo abrir el formulario de solicitud.");
        } catch (Exception e) {
            LOGGER.error("An unexpected error occurred while preparing for new application", e);
            showAlert(Alert.AlertType.ERROR,
                    "Error Inesperado", "Ocurrió un error al preparar el formulario. Intente de nuevo.");
        }
    }

    /**
     * Handles the action to view user's applications.
     *
     * @param event the action event.
     */
    @FXML
    public void handleMisSolicitudes(final ActionEvent event) {
        try {
            sceneSwitcher.switchScene(event, "/user_applications.fxml", "Mis Solicitudes");
        } catch (IOException e) {
            LOGGER.error("Failed to open user applications view.", e);
            showAlert(Alert.AlertType.ERROR, "Error", "No se pudo abrir la vista de mis solicitudes.");
        }
    }

    /**
     * Handles the action for credit officers to view applications.
     *
     * @param event the action event.
     */
    @FXML
    private void handleVerSolicitudesOfficer(ActionEvent event) {
        try {
            LOGGER.info("Credit officer navigating to review applications");
            sceneSwitcher.switchScene(event, "/credit-officer-view.fxml", "Evaluar Solicitudes");
        } catch (Exception e) {
            LOGGER.error("Error opening credit officer view", e);
            showAlert(Alert.AlertType.ERROR, "Error", "No se pudo abrir la vista de evaluación");
        }
    }

    /**
     * Handles the action for administrators to view all cards.
     *
     * @param event the action event.
     */
    @FXML
    private void handleVerTodasLasTarjetas(ActionEvent event) {
        try {
            LOGGER.info("Admin navigating to view all cards");
            sceneSwitcher.switchScene(event, "/admin-cards-view.fxml", "Todas las Tarjetas");
        } catch (Exception e) {
            LOGGER.error("Error opening admin cards view", e);
            showAlert(Alert.AlertType.ERROR, "Error", "No se pudo abrir la vista de tarjetas");
        }
    }

    /**
     * Handles the action to view notifications.
     *
     * @param event the action event.
     */
    @FXML
    public void handleVerNotificaciones(final ActionEvent event) {
        try {
            sceneSwitcher.switchScene(event, "/inbox-view.fxml", "Bandeja de Entrada");
        } catch (IOException e) {
            LOGGER.error("Failed to open inbox view: {}", e.getMessage());
            showAlert(Alert.AlertType.ERROR, "Error", "No se pudo abrir la bandeja de entrada.");
        }
    }

    /**
     * Handles the buy action, navigating to the card selection view.
     *
     * @param event the action event.
     */
    @FXML
    public void handleComprar(final ActionEvent event) {
        try {
            if (currentUserId == null) {
                LOGGER.warn("Attempted to initiate purchase without a logged-in user.");
                showAlert(Alert.AlertType.ERROR, "Error de Sesión", "Debe iniciar sesión para realizar una compra.");
                return;
            }
            sceneSwitcher.switchScene(event, "/select_credit_card.fxml", "Seleccionar Tarjeta");
        } catch (IOException e) {
            LOGGER.error("Failed to open select_credit_card view for purchase: {}", e.getMessage());
            showAlert(Alert.AlertType.ERROR, "Error", "No se pudo abrir la vista de selección de tarjeta.");
        }
    }

    /**
     * Handles the action to view transaction movements, navigating to the transaction history view.
     *
     * @param event the action event.
     */
    @FXML
    public void handleMovimientos(final ActionEvent event) {
        try {
            if (currentUserId == null) {
                LOGGER.warn("Attempted to view movements without a logged-in user.");
                showAlert(Alert.AlertType.ERROR, "Error de Sesión", "Debe iniciar sesión para ver sus movimientos.");
                return;
            }
            sceneSwitcher.switchScene(
                    event,
                    "/transaction-history-view.fxml",
                    "Historial de Transacciones",
                    (TransactionHistoryController controller) -> controller.initData(currentUserId)
            );
        } catch (IOException e) {
            LOGGER.error("Failed to open transaction history view: {}", e.getMessage());
            showAlert(Alert.AlertType.ERROR, "Error", "No se pudo abrir el historial de transacciones.");
        }
    }

    /**
     * Handles the logout action, clearing the session and redirecting to the login view.
     *
     * @param event the action event.
     */
    @FXML
    public void handleCerrarSesion(final ActionEvent event) {
        sessionService.clearSession();
        try {
            sceneSwitcher.switchScene(event, "/login-view.fxml", "Login");
        } catch (IOException e) {
            LOGGER.error("Failed to switch to login view", e);
            showAlert(Alert.AlertType.ERROR, "Error", "No se pudo cerrar la sesión correctamente.");
        }
    }

    /**
     * Displays an alert dialog.
     *
     * @param type    The type of alert.
     * @param title   The title of the alert window.
     * @param message The message content of the alert.
     */
    private void showAlert(final Alert.AlertType type, final String title, final String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Removed onGoToTransactionHistory and onSeeReceipt as they are not used or replaced by handleMovimientos
}
