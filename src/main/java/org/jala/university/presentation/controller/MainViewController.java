package org.jala.university.presentation.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import org.jala.university.ServiceFactory;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.commons.presentation.BaseController;
import org.jala.university.presentation.CreditCardView;
import org.jala.university.presentation.state.FormularioState;
import org.jala.university.presentation.util.SceneSwitcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;

import java.io.IOException;

@Controller
public final class MainViewController extends BaseController {

    private static final Logger LOGGER = LoggerFactory.getLogger(MainViewController.class);

    private final SceneSwitcher sceneSwitcher;
    private final FormularioState formularioState; // Inject FormularioState

    /**
     * Constructs the main view controller.
     *
     * @param sceneSwitcher   The utility for switching scenes.
     * @param formularioState The state of the form.
     */
    public MainViewController(SceneSwitcher sceneSwitcher, FormularioState formularioState) {
        this.sceneSwitcher = sceneSwitcher;
        this.formularioState = formularioState; // Initialize FormularioState
    }

    @FXML
    public void initialize() {
        // No es necesario inicializar currentApplication aquí si siempre se crea una nueva en onCardApplication
    }

    @FXML
    private void onCardApplication(ActionEvent event) throws IOException {
        // Siempre crear una nueva CreditCardApplication para el formulario
        CreditCardApplication newApplication = ServiceFactory.getCreditCardApplication();
        formularioState.setSolicitudActual(newApplication);

        sceneSwitcher.switchScene(event, CreditCardView.FORMULARIO.getView().getFileName(),
                "Formulario de Solicitud de Tarjeta");
    }

    @FXML
    private void onOfficialCreditAccess(ActionEvent event) throws IOException {
        sceneSwitcher.switchScene(event, CreditCardView.OFFICIALCREDIT.getView().getFileName(),
                "Vista del Oficial de Crédito");
    }

    /**
     * Handles the action when the "Inbox" button is clicked.
     * Switches the scene to the notification inbox view.
     *
     * @param event The {@link ActionEvent} triggered by the button click.
     * @throws IOException If the FXML file for the inbox view cannot be loaded.
     */
    @FXML
    private void onShowInbox(ActionEvent event) throws IOException {
        sceneSwitcher.switchScene(event, CreditCardView.INBOX.getView().getFileName(), "Bandeja de Entrada");
    }

    /**
     * Handles the action of navigating to the "My Applications" view.
     * This method is triggered when the "Mis Solicitudes" button is clicked.
     *
     * @param event The ActionEvent that triggered this method.
     * @throws IOException if the FXML file for the my applications view cannot be loaded.
     */
    @FXML
    private void handleMisSolicitudes(ActionEvent event) throws IOException {
        sceneSwitcher.switchScene((javafx.scene.Node) event.getSource(),
                "/user_applications.fxml", "Mis Solicitudes"); // Updated FXML path
    }
}
