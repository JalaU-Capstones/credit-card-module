package org.jala.university.presentation.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import org.jala.university.ServiceFactory;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.commons.presentation.BaseController;
import org.jala.university.presentation.CreditCardView;
import org.jala.university.presentation.util.SceneSwitcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Controller for the main view of the credit card application module.
 * This class handles user interactions on the main screen, such as navigating to
 * the credit card application form or the credit limit control view.
 */
public final class MainViewController extends BaseController {

    private static final Logger LOGGER = LoggerFactory.getLogger(MainViewController.class);

    private CreditCardApplication currentApplication;

    /**
     * Initializes the controller. This method is automatically called after the FXML file has been loaded.
     * It retrieves the current credit card application instance from the {@link ServiceFactory}.
     */
    @FXML
    public void initialize() {
        currentApplication = ServiceFactory.getCreditCardApplication();
    }

    /**
     * Handles the action when the "Card Application" button is clicked.
     * Switches the scene to the credit card application form.
     *
     * @param event The {@link ActionEvent} triggered by the button click.
     * @throws IOException If the FXML file for the credit card application form cannot be loaded.
     */
    @FXML
    private void onCardApplication(ActionEvent event) throws IOException {
        SceneSwitcher.switchScene(event, CreditCardView.FORMULARIO.getView().getFileName(),
                "Formulario de Solicitud de Tarjeta");
    }

    /**
     * Handles the action when the "Credit Limit Control" button is clicked.
     * Switches the scene to the credit limit control view.
     *
     * @param event The {@link ActionEvent} triggered by the button click.
     * @throws IOException If the FXML file for the credit limit control view cannot be loaded.
     */
    @FXML
    private void onCreditLimitControl(ActionEvent event) throws IOException {
        // Assuming CreditCardView.CREDIT_LIMIT_CONTROL exists and provides the correct FXML path
        // If not, this needs to be defined in CreditCardView enum.
        SceneSwitcher.switchScene(event, CreditCardView.CREDIT_LIMIT_CONTROL.getView().getFileName(),
                "Control de Límite de Crédito");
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
        SceneSwitcher.switchScene(event, CreditCardView.INBOX.getView().getFileName(), "Bandeja de Entrada");
    }
}
