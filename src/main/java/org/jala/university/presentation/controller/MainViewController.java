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
import org.jala.university.domain.enums.UserRole; // Importar UserRole
import org.jala.university.presentation.state.FormularioState;
import org.jala.university.presentation.util.SceneSwitcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

/**
 * Controller for the main dashboard view.
 * This controller adapts the UI according to the current user's role and
 * state (has card / has pending applications). Navigation between views is
 * delegated to {@link SceneSwitcher} and session information is obtained
 * via {@link SessionService}.
 */
@Controller
public final class MainViewController {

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
    private Button updateButton;

    @FXML
    private Button adminCardsButton;

    private final SceneSwitcher sceneSwitcher;
    private final SessionService sessionService;
    private final CardService cardService;
    private final ApplicationService applicationService;
    private final FormularioState formularioState;

    /**
     * Constructs a new MainViewController with required services.
     *
     * @param sceneSwitcher     utility to change scenes
     * @param sessionService    service that holds the current session/user
     * @param cardService       service to query user's cards
     * @param applicationService service to query user's applications
     * @param formularioState   state management for the credit card application form
     */
    @Autowired
    public MainViewController(final SceneSwitcher sceneSwitcher,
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
     * JavaFX initialization hook. Refreshes the form to adapt to the
     * currently authenticated user.
     */
    @FXML
    public void initialize() {
        refreshForm();
    }

    /**
     * Refreshes UI content and configures the view according to the
     * authenticated user's role and state.
     */
    public void refreshForm() {
        LOGGER.info("Refreshing MainViewController UI...");
        configureViewForUser();
    }

    /**
     * Determines which dashboard layout should be shown based on the
     * current user's role and state (has card, has pending applications).
     */
    private void configureViewForUser() {
        User currentUser = sessionService.getCurrentUser();
        if (currentUser == null || currentUser.getId() == null) {
            LOGGER.warn("No user in session or user ID is null, redirecting to login.");
            redirectToLogin();
            return;
        }

        final UUID currentUserId = currentUser.getId();
        final String displayName = getDisplayName(currentUser);
        final UserRole userRole = currentUser.getRole(); // Usar el enum directamente

        hideAllButtons(); // Oculta todos los botones, excepto el de cerrar sesión que se maneja aparte.

        // El botón de cerrar sesión siempre debe estar visible
        logoutButton.setVisible(true);
        logoutButton.setManaged(true);
        logoutButton.setOnAction(this::handleCerrarSesion);

        if (userRole == null) {
            LOGGER.warn("User ID: {} has a null role. Showing default customer view.", currentUserId);
            showNewCustomerView(displayName); // Vista por defecto si el rol es nulo
            return;
        }

        switch (userRole) {
            case USER:
                handleUserView(currentUserId, displayName);
                break;
            case OFICIAL_CREDITO:
                handleCreditOfficerView(displayName);
                break;
            case ADMIN:
                handleAdminView(displayName);
                break;
            default:
                LOGGER.warn("Unsupported role '{}' for user ID: {}. Showing default customer view.",
                        userRole.name(), currentUserId);
                showNewCustomerView(displayName); // Vista por defecto para roles no esperados
                break;
        }
    }

    /**
     * Handles the view configuration for a standard user (USER role).
     * This method determines the specific view based on whether the user has
     * an active card, pending applications, or neither.
     *
     * @param userId The UUID of the current user.
     * @param displayName The display name of the current user.
     */
    private void handleUserView(final UUID userId, final String displayName) {
        boolean hasCard = userHasCard(userId);
        boolean hasPendingApplications = userHasPendingApplications(userId);

        if (hasCard) {
            showCustomerWithCardView(displayName);
        } else if (hasPendingApplications) {
            showCustomerWithApplicationsView(displayName);
        } else {
            showNewCustomerView(displayName);
        }
    }

    /**
     * Displays the view for a new customer (no card, no pending applications).
     *
     * @param displayName The display name of the current user.
     */
    private void showNewCustomerView(final String displayName) {
        welcomeLabel.setText(String.format("Bienvenido, %s", displayName));
        newCardButton.setVisible(true);
        newCardButton.setManaged(true);
        newCardButton.setOnAction(this::handleSolicitarTarjeta);
        LOGGER.info("Displaying new customer view for user: {}", displayName);
    }

    /**
     * Displays the view for a customer with pending applications.
     *
     * @param displayName The display name of the current user.
     */
    private void showCustomerWithApplicationsView(final String displayName) {
        welcomeLabel.setText(String.format("Gusto tenerte nuevamente aquí, %s", displayName));
        applicationsButton.setVisible(true);
        applicationsButton.setManaged(true);
        applicationsButton.setText("Mis Solicitudes");
        applicationsButton.setOnAction(this::handleMisSolicitudes);
        notificationsButton.setVisible(true);
        notificationsButton.setManaged(true);
        notificationsButton.setOnAction(this::handleVerNotificaciones);
        LOGGER.info("Displaying customer with pending applications view for user: {}", displayName);
    }

    /**
     * Displays the view for a customer with an approved card.
     *
     * @param displayName The display name of the current user.
     */
    private void showCustomerWithCardView(final String displayName) {
        welcomeLabel.setText(String.format("¿Preparado para gastar como millonario?, %s", displayName));
        seeCardButton.setVisible(true);
        seeCardButton.setManaged(true);
        seeCardButton.setOnAction(this::handleVerTarjeta);
        notificationsButton.setVisible(true);
        notificationsButton.setManaged(true);
        notificationsButton.setOnAction(this::handleVerNotificaciones);
        buyButton.setVisible(true);
        buyButton.setManaged(true);
        buyButton.setOnAction(this::handleComprar);
        movementsButton.setVisible(true);
        movementsButton.setManaged(true);
        movementsButton.setOnAction(this::handleMovimientos);
        updateButton.setVisible(true);
        updateButton.setManaged(true);
        updateButton.setOnAction(this::handleActualizar);
        LOGGER.info("Displaying customer with card view for user: {}", displayName);
    }

    /**
     * Handles the view configuration for a credit officer.
     *
     * @param displayName The display name of the current user.
     */
    private void handleCreditOfficerView(final String displayName) {
        welcomeLabel.setText(String.format("¿Qué tal las solicitudes de tarjetas hoy?, %s", displayName));
        applicationsButton.setVisible(true);
        applicationsButton.setManaged(true);
        applicationsButton.setText("Solicitudes"); // Cambiado de "Ver Solicitudes" a "Solicitudes"
        applicationsButton.setOnAction(this::handleVerSolicitudesOfficer);
        notificationsButton.setVisible(true);
        notificationsButton.setManaged(true);
        notificationsButton.setOnAction(this::handleVerNotificaciones);
        LOGGER.info("Displaying credit officer view for user: {}", displayName);
    }

    /**
     * Handles the view configuration for an admin user.
     *
     * @param displayName The display name of the current user.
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
     * Retrieves the display name for the current user.
     *
     * @param user The current {@link User} object.
     * @return A formatted display name.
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
     * Redirects the user to the login screen.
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
     * Hides all optional buttons on the dashboard and removes them from layout.
     * The logout button is handled separately as it should always be visible.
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
        updateButton.setVisible(false);
        updateButton.setManaged(false);
        adminCardsButton.setVisible(false);
        adminCardsButton.setManaged(false);
        // logoutButton is intentionally not hidden here, it's managed in configureViewForUser
    }

    /**
     * Checks whether the provided user has at least one associated card.
     *
     * @param userId The id of the user to check.
     * @return true if the user has at least one card; false otherwise.
     */
    private boolean userHasCard(final UUID userId) {
        try {
            Card card = cardService.getCardByUserId(userId);
            LOGGER.debug("User {} {} a card.", userId, (card != null ? "HAS" : "DOES NOT HAVE"));
            return card != null;
        } catch (Exception e) {
            LOGGER.error("Error checking user card existence for user {}: {}", userId, e.getMessage());
            return false;
        }
    }

    /**
     * Checks whether the provided user has any pending credit card applications.
     * A pending application is defined as one with status PENDIENTE, ENVIADA, or EN_REVISION.
     *
     * @param userId The id of the user to check.
     * @return true if user has pending applications; false otherwise.
     */
    private boolean userHasPendingApplications(final UUID userId) {
        try {
            List<CreditCardApplication> pendingApps = applicationService.getPendingApplicationsByUserId(userId);
            boolean hasPending = pendingApps != null && !pendingApps.isEmpty();
            LOGGER.debug("User {} {} pending applications.", userId, (hasPending ? "HAS" : "DOES NOT HAVE"));
            return hasPending;
        } catch (Exception e) {
            LOGGER.error("Error checking pending applications for user {}: {}", userId, e.getMessage());
            return false;
        }
    }

    /**
     * Handler to navigate to 'Mi Tarjeta' view.
     *
     * @param event the action event fired by the UI
     */
    @FXML
    public void handleVerTarjeta(final ActionEvent event) {
        try {
            UUID userId = sessionService.getCurrentUserId();
            if (userId != null) {
                sceneSwitcher.switchSceneToSeeCard(event, "/see-card.fxml", "Mi Tarjeta", userId);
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
     * Handler to navigate to the card application form.
     * This method prepares the {@link FormularioState} for a new application
     * before switching to the form view.
     *
     * @param event the action event fired by the UI
     */
    @FXML
    public void handleSolicitarTarjeta(final ActionEvent event) {
        try {
            UUID userId = sessionService.getCurrentUserId();
            if (userId == null) {
                LOGGER.warn("Attempted to solicit card without a logged-in user.");
                showAlert(Alert.AlertType.ERROR, "Error de Sesión", "Debe iniciar sesión para solicitar una tarjeta.");
                return;
            }

            formularioState.clear();
            formularioState.prepareForNewApplication(userId);

            LOGGER.info("Opening new credit card application form for user: {}", userId);

            sceneSwitcher.switchScene(event, "/Formulario.fxml", "Nueva Solicitud");

        } catch (IOException e) {
            LOGGER.error("Failed to open Formulario view", e);
            showAlert(Alert.AlertType.ERROR,
                    "Error",
                    "No se pudo abrir el formulario de solicitud.");
        } catch (Exception e) {
            LOGGER.error("An unexpected error occurred while preparing for new application", e);
            showAlert(Alert.AlertType.ERROR,
                    "Error Inesperado",
                    "Ocurrió un error al preparar el formulario. Intente de nuevo.");
        }
    }

    /**
     * Handler to navigate to the user's applications view.
     *
     * @param event the action event fired by the UI
     */
    @FXML
    public void handleMisSolicitudes(final ActionEvent event) {
        try {
            sceneSwitcher.switchScene(event, "/user_applications.fxml", "Mis Solicitudes");
        } catch (IOException e) {
            // Modificado para loguear la excepción completa
            LOGGER.error("Failed to open user applications view.", e);
            showAlert(Alert.AlertType.ERROR, "Error", "No se pudo abrir la vista de mis solicitudes.");
        }
    }

    /**
     * Handles the action when credit officer clicks "Solicitudes".
     * Navigates to credit officer view to review applications.
     *
     * @param event the action event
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
     * Handles the action when admin clicks "Ver Todas las Tarjetas".
     * Navigates to admin cards view showing all cards in the system.
     *
     * @param event the action event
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
     * Handler to navigate to notifications/inbox view.
     *
     * @param event the action event fired by the UI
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
     * Placeholder handler for Buy action (future feature).
     * Shows an information alert indicating the feature is coming soon.
     *
     * @param event the action event fired by the UI
     */
    @FXML
    public void handleComprar(final ActionEvent event) {
        showAlert(Alert.AlertType.INFORMATION, "Próximamente", "Esta funcionalidad estará disponible pronto.");
    }

    /**
     * Placeholder handler for Movements action (future feature).
     *
     * @param event the action event fired by the UI
     */
    @FXML
    public void handleMovimientos(final ActionEvent event) {
        showAlert(Alert.AlertType.INFORMATION, "Próximamente", "Esta funcionalidad estará disponible pronto.");
    }

    /**
     * Handler to update user or card data (placeholder for future integration).
     *
     * @param event the action event fired by the UI
     */
    @FXML
    public void handleActualizar(final ActionEvent event) {
        showAlert(Alert.AlertType.INFORMATION, "Actualizar", "Formulario de actualización disponible próximamente.");
    }

    /**
     * Handler to close current session and return to login screen.
     *
     * @param event the action event fired by the UI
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
     * Utility to show a simple alert dialog.
     *
     * @param type    alert type
     * @param title   dialog title
     * @param message dialog message
     */
    private void showAlert(final Alert.AlertType type, final String title, final String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void onGoToTransactionHistory(ActionEvent event) throws IOException {
        sceneSwitcher.switchScene(event,
                CreditCardView.TRANSACTION_HISTORY.getView().getFileName(), "Historial de Transacciones");
    }

    @FXML
    private void onSeeReceipt(ActionEvent event) throws IOException {
        sceneSwitcher.openModalAndRunCallback(
                event,
                "/receipt-view.fxml",
                "Comprobante Digital",
                (controller) -> {
                    if (controller instanceof ReceiptViewController) {
                        ((ReceiptViewController) controller).loadNullReceipt();
                    } else {
                        System.err.println("Controller no es ReceiptViewController: " + controller.getClass());
                    }
                },
                null
        );
    }

    @FXML
    public void onUpdateCard(ActionEvent event) {
      try {
        // Obtener la solicitud de tarjeta actual del usuario
        CreditCardApplication currentApplication =
            cardService.getCreditCardApplicationByUserId(
                currentUser.getUserId()
            );
        if (currentApplication == null) {
          LOGGER.warn("No se encontró una solicitud de tarjeta para el usuario: {}", currentUser.getUserId());
          return;
        }

        // Abrir el modal de actualización usando SceneSwitcher
        sceneSwitcher.openModalAndRunCallback(
            event,
            "/credit-card-update.fxml", // Este es tu FXML de actualizar tarjeta
            "Actualizar Tarjeta",
            (controller) -> {
              if (controller instanceof org.jala.university.presentation.controller.CreditCardViewController) {
                CreditCardViewController ccController =
                    (CreditCardViewController) controller;
                ccController.setCreditCardApplication(currentApplication); // Pasamos la aplicación actual
              } else {
                LOGGER.error("Controller no es CreditCardViewController: {}", controller.getClass());
              }
            },
            null // Callback adicional si quieres ejecutar algo después de cerrar
        );

      } catch (Exception ex) {
        LOGGER.error("Error al abrir el modal de actualización de tarjeta: {}", ex.getMessage(), ex);
      }
    }

}
