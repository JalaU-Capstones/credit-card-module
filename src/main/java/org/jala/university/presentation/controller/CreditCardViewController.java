package org.jala.university.presentation.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.jala.university.application.service.CreditCardService;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.presentation.util.SceneSwitcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

@Controller
public final class CreditCardViewController implements Initializable {

  private static final Logger LOGGER = LoggerFactory.getLogger(CreditCardViewController.class);

  @FXML
  private TextField txtLimit;

  @FXML
  private Label lblResult;

  @FXML
  private Button btnValidate;

  private final CreditCardService creditCardService;
  private CreditCardApplication creditCardApplication; // Will be set via setter
  private final SceneSwitcher sceneSwitcher;

  public CreditCardViewController(
      CreditCardService creditCardService,
      SceneSwitcher sceneSwitcher) {
    this.creditCardService = creditCardService;
    this.sceneSwitcher = sceneSwitcher;
  }

  public void setCreditCardApplication(CreditCardApplication application) {
    this.creditCardApplication = application;
  }

  @Override
  public void initialize(URL url, ResourceBundle resourceBundle) {
    if (creditCardApplication != null && creditCardApplication.getCreditLimit()
        != null && creditCardApplication.getCreditLimit() > 0) {
      txtLimit.setText(String.valueOf(creditCardApplication.getCreditLimit()));
      lblResult.setText("Límite actual: " + creditCardApplication.getCreditLimit());
      lblResult.setStyle("-fx-text-fill: blue;");
    } else {
      lblResult.setText("Ingrese un límite para validar.");
      lblResult.setStyle("-fx-text-fill: black;");
    }
  }

  @FXML
  private void validateCreditLimit(ActionEvent event) {
    if (creditCardApplication == null) {
      LOGGER.error("CreditCardApplication is null in CreditCardViewController.");
      lblResult.setText("Error: No se ha cargado la solicitud de tarjeta.");
      lblResult.setStyle("-fx-text-fill: red;");
      return;
    }

    LOGGER.info("Validate Credit Limit button clicked for application ID: {}",
        creditCardApplication.getId());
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

  @FXML
  private void onReturnToForm(ActionEvent event) {
    if (creditCardApplication != null) {
      try {
        double limit = Double.parseDouble(txtLimit.getText());
        creditCardApplication.setCreditLimit(limit);
      } catch (NumberFormatException e) {
        LOGGER.warn("Could not parse and save credit limit before returning to form: {}", e.getMessage());
      }
    }

    // Close the modal window
    Stage stage = (Stage) txtLimit.getScene().getWindow();
    stage.close();
  }

  @FXML
  public void updateCreditCardApplication(ActionEvent event) {
    if (creditCardApplication == null) {
      LOGGER.error("No hay una solicitud de tarjeta cargada para actualizar.");
      lblResult.setText("Error: No hay tarjeta para actualizar.");
      lblResult.setStyle("-fx-text-fill: red;");
      return;
    }

    try {
      double updatedLimit = Double.parseDouble(txtLimit.getText());

      double income = Optional.ofNullable(creditCardApplication.getMonthlyIncome())
          .orElseThrow(() -> new IllegalArgumentException("El ingreso mensual es requerido."));
      creditCardService.validateCreditLimit(updatedLimit, income);

      creditCardApplication.setCreditLimit(updatedLimit);

      creditCardService.updateCreditCardApplication(creditCardApplication);

      lblResult.setText("Tarjeta actualizada correctamente. Límite: " + updatedLimit);
      lblResult.setStyle("-fx-text-fill: green;");
      LOGGER.info("Solicitud de tarjeta ID {} actualizada correctamente con límite {}",
          creditCardApplication.getId(), updatedLimit);

      Stage stage = (Stage) txtLimit.getScene().getWindow();
      stage.close();

    } catch (NumberFormatException ex) {
      LOGGER.warn("El valor ingresado no es numérico: {}", ex.getMessage());
      lblResult.setText("Ingrese un número válido para el límite.");
      lblResult.setStyle("-fx-text-fill: orange;");
    } catch (IllegalArgumentException ex) {
      LOGGER.warn("Validación de límite fallida: {}", ex.getMessage());
      lblResult.setText("Error: " + ex.getMessage());
      lblResult.setStyle("-fx-text-fill: red;");
    } catch (Exception ex) {
      LOGGER.error("Error inesperado al actualizar la tarjeta: {}", ex.getMessage(), ex);
      lblResult.setText("Error inesperado al actualizar la tarjeta.");
      lblResult.setStyle("-fx-text-fill: red;");
    }
  }
}
