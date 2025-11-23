package org.jala.university.presentation.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import org.jala.university.ServiceFactory;
import org.jala.university.application.service.CreditCardService;
import org.jala.university.application.service.SessionService;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.presentation.CreditCardView;
import org.jala.university.presentation.state.FormularioState;
import org.jala.university.presentation.util.SceneSwitcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.UUID;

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

    public MainViewController() {
        ServiceFactory serviceFactory = ServiceFactory.getInstance();
        this.sceneSwitcher = new SceneSwitcher();
        this.formularioState = new FormularioState();
        this.creditCardService = serviceFactory.createCreditCardService();
        this.sessionService = serviceFactory.createSessionService();
    }

    @FXML
    public void initialize() {
        if (sessionService.getCurrentUserId() == null) {
            try {
                sceneSwitcher.switchScene(logoutButton.getScene(), "/view/LoginView.fxml");
            } catch (IOException e) {
                LOGGER.error("Failed to switch to login view", e);
            }
            return;
        }
        refreshForm();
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

        sceneSwitcher.switchScene(((Node) event.getSource()).getScene(),
                CreditCardView.FORMULARIO.getView().getFileName());
    }

    @FXML
    private void onOfficialCreditAccess(ActionEvent event) throws IOException {
        sceneSwitcher.switchScene(((Node) event.getSource()).getScene(),
                CreditCardView.OFFICIALCREDIT.getView().getFileName());
    }

    @FXML
    private void onShowInbox(ActionEvent event) throws IOException {
        sceneSwitcher.switchScene(((Node) event.getSource()).getScene(), CreditCardView.INBOX.getView().getFileName());
    }

    @FXML
    private void handleMisSolicitudes(ActionEvent event) throws IOException {
        sceneSwitcher.switchScene(((Node) event.getSource()).getScene(), "/view/UserApplicationsView.fxml");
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
            sceneSwitcher.switchScene(((Node) event.getSource()).getScene(), "/view/LoginView.fxml");
        } catch (IOException e) {
            LOGGER.error("Failed to switch to login view", e);
        }
    }
}
