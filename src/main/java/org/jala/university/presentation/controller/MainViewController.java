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
        sceneSwitcher.switchScene(event, CreditCardView.CREDIT_OFFICER.getView().getFileName(),
                "Vista del Oficial de Crédito");
    }

    @FXML
    private void onCreditLimitControl(ActionEvent event) throws IOException {
        sceneSwitcher.switchScene(event, CreditCardView.CREDIT_LIMIT_CONTROL.getView().getFileName(),
                "Control de Límite de Crédito");
    }
}
