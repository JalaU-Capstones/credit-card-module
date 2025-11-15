package org.jala.university.presentation.controller;
//CAMBIO MINIMO

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import org.jala.university.ServiceFactory;
import org.jala.university.application.service.CreditCardService;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.presentation.CreditCardView;
import org.jala.university.presentation.util.SceneSwitcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Controller for the credit card limit control view (credit-card-view.fxml).
 * This class handles the logic for validating and calculating credit limits
 * based on user input and interacts with the {@link CreditCardService}.
 */
public final class CreditCardViewController implements Initializable {

    private static final Logger LOGGER = LoggerFactory.getLogger(CreditCardViewController.class);

    @FXML
    private TextField txtLimit;

    @FXML
    private Label lblResult;

    @FXML
    private Button btnValidate;

    private CreditCardService creditCardService;
    private CreditCardApplication creditCardApplication;

    /**
     * Initializes the controller after its root element has been completely processed.
     * This method retrieves service and application instances and pre-fills fields
     * if data exists in the {@link CreditCardApplication} object.
     *
     * @param url The location used to resolve relative paths for the root object,
     *            or {@code null} if the location is not known.
     * @param resourceBundle The resources used to localize the root object,
     *                       or {@code null} if the root object was not localized.
     */
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        this.creditCardService = ServiceFactory.getCreditCardService();
        this.creditCardApplication = ServiceFactory.getCreditCardApplication();
        LOGGER.debug("CreditCardViewController initialized for application ID: {}",
                creditCardApplication.getRequestId());

        // Pre-fill fields if data exists in the application object
        if (creditCardApplication.getCreditLimit() > 0) {
            txtLimit.setText(String.valueOf(creditCardApplication.getCreditLimit()));
            lblResult.setText("Límite actual: " + creditCardApplication.getCreditLimit());
            lblResult.setStyle("-fx-text-fill: blue;");
            LOGGER.debug("Pre-filled credit limit field with: {}",
                    creditCardApplication.getCreditLimit());
        }
    }

    /**
     * Handles the action when the "Validate Credit Limit" button is clicked.
     * Parses user input for income and desired limit, then uses {@link CreditCardService}
     * to validate the limit and update the UI with the result.
     *
     * @param event The {@link ActionEvent} triggered by the button click.
     */
    @FXML
    private void validateCreditLimit(ActionEvent event) {
        LOGGER.info("Validate Credit Limit button clicked for application ID: {}",
                creditCardApplication.getRequestId());
        try {
            double income = Optional.ofNullable(creditCardApplication.getMonthlyIncome())
                    .orElseThrow(() -> new IllegalArgumentException("El ingreso mensual es requerido."));
            double limit = Double.parseDouble(txtLimit.getText());

            creditCardService.validateCreditLimit(limit, income);
            double maxLimit = creditCardService.calculateMaxLimit(income);

            creditCardApplication.setCreditLimit(limit); // Set the validated limit

            lblResult.setText("Límite válido. Monto máximo: " + maxLimit
                    + ". Límite asignado: " + limit);
            lblResult.setStyle("-fx-text-fill: green;");
            LOGGER.info("Credit limit validated successfully. Max limit: {}, Assigned limit: {}",
                    maxLimit, limit);

        } catch (NumberFormatException ex) {
            LOGGER.warn("Invalid numeric input for income or limit: {}", ex.getMessage());
            lblResult.setText("Ingrese valores numéricos válidos.");
            lblResult.setStyle("-fx-text-fill: orange;");
        } catch (IllegalArgumentException ex) {
            LOGGER.warn("Credit limit validation failed: {}", ex.getMessage());
            lblResult.setText("Error! " + ex.getMessage());
            lblResult.setStyle("-fx-text-fill: red;");
        } catch (Exception ex) {
            LOGGER.error("An unexpected error occurred during credit limit validation: {}",
                    ex.getMessage(), ex);
            lblResult.setText("Error inesperado.");
            lblResult.setStyle("-fx-text-fill: red;");
        }
    }

    /**
     * Handles the action when the "Return to Form" button is clicked.
     * Switches the scene back to the credit card application form.
     *
     * @param event The {@link ActionEvent} triggered by the button click.
     * @throws IOException If the FXML file for the form cannot be loaded.
     */
    @FXML
    private void onReturnToForm(ActionEvent event) throws IOException {
        LOGGER.info("Returning to Formulario view for application ID: {}",
                creditCardApplication.getRequestId());
        try {
            double limit = Double.parseDouble(txtLimit.getText());
            creditCardApplication.setCreditLimit(limit);
        } catch (NumberFormatException e) {
            LOGGER.warn("Could not parse and save credit limit before returning to form.");
        }
        SceneSwitcher.switchScene(event, CreditCardView.FORMULARIO.getView().getFileName(),
                "Formulario de Solicitud de Tarjeta");
    }
}
