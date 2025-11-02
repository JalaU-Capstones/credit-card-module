package org.jala.university.presentation.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import org.jala.university.application.service.CreditCardServiceImpl;

public class CreditCardViewController {

  @FXML
  private TextField txtIncome;

  @FXML
  private TextField txtLimit;

  @FXML
  private Label lblResult;

  @FXML
  private Button btnValidate;

  private final CreditCardServiceImpl creditCardService = new CreditCardServiceImpl(null, null, null);

  @FXML
  private void initialize() {
    btnValidate.setOnAction(e -> validateCreditLimit());
  }

  private void validateCreditLimit() {
    try {
      double income = Double.parseDouble(txtIncome.getText());
      double limit = Double.parseDouble(txtLimit.getText());

      creditCardService.validateCreditLimit(limit, income);
      double maxLimit = creditCardService.calculateMaxLimit(income);

      lblResult.setText("Límite válido. Monto máximo: " + maxLimit);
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
}
