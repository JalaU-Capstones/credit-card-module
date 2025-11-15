package org.jala.university.presentation.controller;
//CAMBIO MINIMO
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import org.jala.university.application.service.CreditCardService;
import org.jala.university.application.service.CreditCardServiceImpl;
import org.jala.university.domain.entity.CreditCard;

import java.util.UUID;

/**
 * Controlador para la activación de tarjetas de crédito.
 * <p>
 * Esta clase no está diseñada para ser extendida.
 * Contiene la lógica para emitir y activar tarjetas desde la interfaz de usuario.
 */
public final class CreditCardActivateController {

  @FXML
  private Label lblCardNumber;

  @FXML
  private Label lblExpirationDate;

  @FXML
  private Label lblSecurityCode;

  @FXML
  private Label lblStatus;

  @FXML
  private Button btnActivateCard;

  /**
   * Servicio para manejar operaciones de tarjeta de crédito.
   */
  private final CreditCardService creditCardService = new CreditCardServiceImpl(null, null);

  /**
   * Tarjeta actualmente generada y/o activa.
   */
  private CreditCard currentCard;

  /**
   * Inicializa el controlador y simula la emisión de la tarjeta.
   * <p>
   * Este método es llamado automáticamente por el framework de JavaFX.
   */
  @FXML
  public void initialize() {
    try {
      UUID solicitudId = UUID.randomUUID();
      currentCard = creditCardService.emitirTarjeta(solicitudId);

      lblCardNumber.setText(currentCard.getCardNumber());
      lblExpirationDate.setText(currentCard.getExpirationDate().toString());
      lblSecurityCode.setText(currentCard.getSecurityCode());
      lblStatus.setText("Tarjeta generada, pendiente de activación.");
    } catch (Exception e) {
      lblStatus.setText("Error al generar la tarjeta: " + e.getMessage());
      System.err.println("Error en la emisión de la tarjeta: " + e.getMessage());
    }
  }

  /**
   * Maneja la acción de activación de la tarjeta cuando el usuario presiona el botón correspondiente.
   */
  @FXML
  private void onActivateCard() {
    try {
      long startTime = System.currentTimeMillis();
      currentCard = creditCardService.activarTarjeta(currentCard.getId());
      long duration = System.currentTimeMillis() - startTime;

      lblStatus.setText("✅ Tarjeta activada correctamente en " + duration + " ms");
      btnActivateCard.setDisable(true);
    } catch (Exception e) {
      lblStatus.setText("❌ Error al activar la tarjeta: " + e.getMessage());
      System.err.println("Error al activar la tarjeta: " + e.getMessage());
    }
  }

  /**
   * Maneja la acción de retorno al formulario anterior.
   */
  @FXML
  private void onReturnToForm() {
    System.out.println("Volviendo al formulario...");
    // Lógica para volver a la interfaz anterior.
  }
}
