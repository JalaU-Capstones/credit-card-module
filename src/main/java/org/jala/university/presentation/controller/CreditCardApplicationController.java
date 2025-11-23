package org.jala.university.presentation.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.jala.university.application.service.CreditCardApplicationService;
import org.jala.university.application.service.CreditCardService;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.presentation.util.SceneSwitcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.UUID;

@Controller
public final class CreditCardApplicationController implements Initializable {

  private static final Logger LOGGER = LoggerFactory.getLogger(CreditCardApplicationController.class);

  @FXML
  private TextField txtLimit;

  @FXML
  private Label lblResult;

  @FXML
  private Button btnValidate;

  @FXML
  private Button btnSave;

  private final CreditCardService creditCardService;
  private final CreditCardApplicationService creditCardApplicationService;
  private final SceneSwitcher sceneSwitcher;

  private CreditCardApplication creditCardApplication;

  public CreditCardApplicationController(CreditCardService creditCardService,
      CreditCardApplicationService creditCardApplicationService,
      SceneSwitcher sceneSwitcher) {
    this.creditCardService = creditCardService;
    this.creditCardApplicationService = creditCardApplicationService;
    this.sceneSwitcher = sceneSwitcher;
  }

  public void setCreditCardApplication(CreditCardApplication application) {
    this.creditCardApplication = application;
  }

  @Override
  public void initialize(URL url, ResourceBundle resourceBundle) {
    if (creditCardApplication != null && creditCardApplication.getCreditLimit() != null) {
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
      lblResult.setText("Error: No se ha cargado la solicitud de tarjeta.");
      lblResult.setStyle("-fx-text-fill: red;");
      return;
    }

    try {
      double income = Optional.ofNullable(creditCardApplication.getMonthlyIncome())
          .orElseThrow(() -> new IllegalArgumentException("El ingreso mensual es requerido."));
      double limit = Double.parseDouble(txtLimit.getText());

      creditCardService.validateCreditLimit(limit, income);
      double maxLimit = creditCardService.calculateMaxLimit(income);

      creditCardApplication.setCreditLimit(limit);

      lblResult.setText("Límite válido. Monto máximo: " + maxLimit
          + ". Límite asignado: " + limit);
      lblResult.setStyle("-fx-text-fill: green;");

    } catch (NumberFormatException ex) {
      lblResult.setText("Ingrese valores numéricos válidos.");
      lblResult.setStyle("-fx-text-fill: orange;");
    } catch (IllegalArgumentException ex) {
      lblResult.setText("Error! " + ex.getMessage());
      lblResult.setStyle("-fx-text-fill: red;");
    } catch (Exception ex) {
      lblResult.setText("Error inesperado.");
      lblResult.setStyle("-fx-text-fill: red;");
    }
  }

  @FXML
  private void saveCreditCardApplication(ActionEvent event) {
    if (creditCardApplication == null) {
      lblResult.setText("Error: No hay solicitud cargada.");
      lblResult.setStyle("-fx-text-fill: red;");
      return;
    }

    try {
      double limit = Double.parseDouble(txtLimit.getText());
      creditCardApplication.setCreditLimit(limit);

      UUID userId = UUID.randomUUID(); // O sacar de sesión
      creditCardApplicationService.updateApplication(creditCardApplication, userId);

      lblResult.setText("Solicitud actualizada correctamente.");
      lblResult.setStyle("-fx-text-fill: green;");

    } catch (NumberFormatException e) {
      lblResult.setText("Ingrese un valor numérico válido.");
      lblResult.setStyle("-fx-text-fill: orange;");
    } catch (Exception e) {
      lblResult.setText("Error al guardar la solicitud.");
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
        LOGGER.warn("No se pudo guardar el límite antes de volver: {}", e.getMessage());
      }
    }

    Stage stage = (Stage) txtLimit.getScene().getWindow();
    stage.close();
  }

  @FXML
  public void updateCreditCardApplication(ActionEvent actionEvent) {
    if (creditCardApplication == null) {
      lblResult.setText("Error: No hay solicitud cargada.");
      lblResult.setStyle("-fx-text-fill: red;");
      return;
    }

    try {
      double limit = Double.parseDouble(txtLimit.getText());
      creditCardApplication.setCreditLimit(limit);

      creditCardService.updateCreditCardApplication(creditCardApplication);

      lblResult.setText("Solicitud actualizada correctamente!");
      lblResult.setStyle("-fx-text-fill: green;");
    } catch (NumberFormatException e) {
      lblResult.setText("Ingrese un valor numérico válido.");
      lblResult.setStyle("-fx-text-fill: orange;");
    } catch (Exception e) {
      lblResult.setText("Error al actualizar la tarjeta.");
      lblResult.setStyle("-fx-text-fill: red;");
      LOGGER.error("Error al actualizar tarjeta", e);
    }
  }
}
