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
import org.jala.university.domain.enums.UserRole;
import org.jala.university.presentation.CreditCardView;
import org.jala.university.presentation.state.FormularioState;
import org.jala.university.presentation.util.SceneSwitcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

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
    private Button updateButton;
    @FXML
    private Button adminCardsButton;

    private final SceneSwitcher sceneSwitcher;
    private final SessionService sessionService;
    private final CardService cardService;
    private final ApplicationService applicationService;
    private final FormularioState formularioState;
    private UUID currentUserId;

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
     * Subclasses overriding this method should call super.initialize() to maintain base behavior.
     */
    @FXML
    public void initialize() {
        refreshForm();
    }

    /**
     * Refreshes the UI content and configures the view according to the authenticated user's role and state.
     * Subclasses can override this method to add custom refresh logic.
     */
    public void refreshForm() {
        LOGGER.info("Refreshing MainViewController UI...");
        configureViewForUser();
    }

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

    private void showNewCustomerView(final String displayName) {
        welcomeLabel.setText(String.format("Bienvenido, %s", displayName));
        newCardButton.setVisible(true);
        newCardButton.setManaged(true);
        newCardButton.setOnAction(this::handleSolicitarTarjeta);
        LOGGER.info("Displaying new customer view for user: {}", displayName);
    }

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
    }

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
     * Handles the action to view card details.
     * Subclasses extending this behavior should document any additional preconditions or side effects.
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
     * Subclasses extending this behavior should document any additional preconditions or side effects.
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
     * Subclasses extending this behavior should document any additional preconditions or side effects.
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
     * Subclasses extending this behavior should document any additional preconditions or side effects.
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
     * Handles the buy action.
     * Subclasses extending this behavior should document any additional preconditions or side effects.
     * @param event the action event.
     */
    @FXML
    public void handleComprar(final ActionEvent event) {
        showAlert(Alert.AlertType.INFORMATION, "Próximamente", "Esta funcionalidad estará disponible pronto.");
    }

    /**
     * Handles the action to view movements.
     * Subclasses extending this behavior should document any additional preconditions or side effects.
     * @param event the action event.
     */
    @FXML
    public void handleMovimientos(final ActionEvent event) {
        showAlert(Alert.AlertType.INFORMATION, "Próximamente", "Esta funcionalidad estará disponible pronto.");
    }

    /**
     * Handles the update action.
     * Subclasses extending this behavior should document any additional preconditions or side effects.
     * @param event the action event.
     */
    @FXML
    public void handleActualizar(final ActionEvent event) {
        showAlert(Alert.AlertType.INFORMATION, "Actualizar", "Formulario de actualización disponible próximamente.");
    }

    /**
     * Handles the logout action.
     * Subclasses extending this behavior should document any additional preconditions or side effects.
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
        sceneSwitcher.openModalAndRunCallback(event, "/receipt-view.fxml", "Comprobante Digital", (controller) -> {
            if (controller instanceof ReceiptViewController) {
                ((ReceiptViewController) controller).loadNullReceipt();
            } else {
                System.err.println("Controller no es ReceiptViewController: " + controller.getClass());
            }
        }, null);
    }

    /**
     * Handles the action to update a card.
     * Subclasses extending this behavior should document any additional preconditions or side effects.
     * @param event the action event.
     */
    @FXML
    public void onUpdateCard(ActionEvent event) {
        try {
            if (currentUserId == null) {
                LOGGER.warn("No user is logged in to update a card.");
                return;
            }

            CreditCardApplication currentApplication = applicationService.getApplicationByUserId(currentUserId);
            if (currentApplication == null) {
                LOGGER.warn("No credit card application found for user: {}", currentUserId);
                return;
            }

            sceneSwitcher.openModalAndRunCallback(event, "/credit-card-update.fxml", "Actualizar Tarjeta",
                    (controller) -> {
                if (controller instanceof CreditCardViewController) {
                    CreditCardViewController ccController = (CreditCardViewController) controller;
                    ccController.setCreditCardApplication(currentApplication);
                } else {
                    LOGGER.error("Controller is not of type CreditCardViewController: {}", controller.getClass());
                }
            }, null);

        } catch (Exception ex) {
            LOGGER.error("Error opening the card update modal: {}", ex.getMessage(), ex);
        }
    }
}
