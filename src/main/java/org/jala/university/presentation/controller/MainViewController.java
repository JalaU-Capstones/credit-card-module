package org.jala.university.presentation.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import org.jala.university.application.service.CreditCardService;
import org.jala.university.application.service.SessionService;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.presentation.CreditCardView;
import org.jala.university.presentation.state.FormularioState;
import org.jala.university.presentation.util.SceneSwitcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;

import java.io.IOException;
import java.util.UUID;

@Controller
public final class MainViewController {

    private static final Logger LOGGER = LoggerFactory.getLogger(MainViewController.class);

    @FXML
    private Button seeCardButton;
    @FXML
    private Button logoutButton;

    private final SceneSwitcher sceneSwitcher;
    private final FormularioState formularioState;
    private final CreditCardService creditCardService;
    private final SessionService sessionService;

    public MainViewController(SceneSwitcher sceneSwitcher, FormularioState formularioState,
                              CreditCardService creditCardService, SessionService sessionService) {
        this.sceneSwitcher = sceneSwitcher;
        this.formularioState = formularioState;
        this.creditCardService = creditCardService;
        this.sessionService = sessionService;
    }

    @FXML
    public void initialize() {
        refreshForm();
    }

    public void loadIfNotAuthenticated(Stage stage) {
        if (sessionService.getCurrentUserId() == null) {
            try {
                sceneSwitcher.switchScene(stage, "/login-view.fxml", "Login");
            } catch (IOException e) {
                LOGGER.error("Failed to switch to login view", e);
            }
        }
    }

    public void refreshForm() {
        LOGGER.info("Refreshing MainViewController UI...");
        // La lógica de cardService.existsAnyCard() debe ser implementada o ajustada
        // boolean cardExists = creditCardService.existsAnyCard();
        // seeCardButton.setVisible(cardExists);
        // LOGGER.info("See Card Button visibility set to: {}", cardExists);
    }

    @FXML
    private void onCardApplication(ActionEvent event) throws IOException {
        CreditCardApplication newApplication = new CreditCardApplication();
        formularioState.setSolicitudActual(newApplication);

        sceneSwitcher.switchScene(event,
                CreditCardView.FORMULARIO.getView().getFileName(), "Formulario de Solicitud");
    }

    @FXML
    private void onOfficialCreditAccess(ActionEvent event) throws IOException {
        sceneSwitcher.switchScene(event,
                CreditCardView.OFFICIALCREDIT.getView().getFileName(), "Acceso Oficial de Crédito");
    }

    @FXML
    private void onShowInbox(ActionEvent event) throws IOException {
        sceneSwitcher.switchScene(event, CreditCardView.INBOX.getView().getFileName(), "Bandeja de Entrada");
    }

    @FXML
    private void handleMisSolicitudes(ActionEvent event) throws IOException {
        sceneSwitcher.switchScene(event, "/user_applications.fxml", "Mis Solicitudes");
    }

    @FXML
    private void onSeeCard(ActionEvent event) throws IOException {
        UUID currentUserId = sessionService.getCurrentUserId();
        if (currentUserId != null) {
            // Asumiendo que tienes una vista para esto y el sceneSwitcher lo maneja
            // sceneSwitcher.switchSceneToSeeCard(event, "/see-card.fxml", "Detalles de la Tarjeta", currentUserId);
            LOGGER.info("Action 'onSeeCard' is not yet implemented.");
        }
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        sessionService.clearSession();
        try {
            sceneSwitcher.switchScene(event, "/login-view.fxml", "Login");
        } catch (IOException e) {
            LOGGER.error("Failed to switch to login view", e);
        }
    }
}
