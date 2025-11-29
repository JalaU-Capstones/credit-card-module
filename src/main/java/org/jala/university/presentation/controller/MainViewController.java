package org.jala.university.presentation.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import org.jala.university.ServiceFactory;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.commons.presentation.BaseController;
import org.jala.university.presentation.CreditCardView;
import org.jala.university.presentation.state.FormularioState;
import org.jala.university.presentation.util.SceneSwitcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.jala.university.application.service.CardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.jala.university.presentation.util.CurrentUser;
import javafx.scene.Node;

import java.io.IOException;

@Controller
public final class MainViewController extends BaseController {

    private static final Logger LOGGER = LoggerFactory.getLogger(MainViewController.class);

    @FXML
    private Button seeCardButton;

    @FXML
    private Button transactionHistoryButton;
    private final SceneSwitcher sceneSwitcher;
    private final FormularioState formularioState;
    private final CardService cardService;
    private final CurrentUser currentUser;

    @Autowired
    public MainViewController(
            SceneSwitcher sceneSwitcher,
            FormularioState formularioState,
            CardService cardService,
            CurrentUser currentUser) {
        this.sceneSwitcher = sceneSwitcher;
        this.formularioState = formularioState;
        this.cardService = cardService;
        this.currentUser = currentUser;
    }

    public void refreshForm() {
        LOGGER.info("Refreshing MainViewController UI...");
        // Modificado para verificar si existe CUALQUIER tarjeta en el sistema
        boolean cardExists = cardService.existsAnyCard();
        seeCardButton.setVisible(cardExists);
        transactionHistoryButton.setVisible(cardExists);
        LOGGER.info("See Card Button visibility set to: {}", cardExists);
    }

    @FXML
    public void initialize() {
        refreshForm(); // Call refreshForm to set initial state
    }

    @FXML
    private void onCardApplication(ActionEvent event) throws IOException {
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

    @FXML
    private void onShowInbox(ActionEvent event) throws IOException {
        sceneSwitcher.switchScene(event, CreditCardView.INBOX.getView().getFileName(), "Bandeja de Entrada");
    }

    @FXML
    private void handleMisSolicitudes(ActionEvent event) throws IOException {
        sceneSwitcher.switchScene((Node) event.getSource(),
                "/user_applications.fxml", "Mis Solicitudes");
    }

    @FXML
    private void onSeeCard(ActionEvent event) throws IOException {
        sceneSwitcher.switchSceneToSeeCard(event, "/see-card.fxml", "Detalles de la Tarjeta", currentUser.getUserId());
    }

    @FXML
    private void onGoToTransactionHistory(ActionEvent event) throws IOException {
        sceneSwitcher.switchScene(event,
                CreditCardView.TRANSACTION_HISTORY.getView().getFileName(), "Historial de Transacciones");
    }

    @FXML
    private void onSeeReceipt(ActionEvent event) throws IOException {
        sceneSwitcher.openModalAndRunCallback(
                event,
                "/receipt-view.fxml",
                "Comprobante Digital",
                (controller) -> {
                    if (controller instanceof ReceiptViewController) {
                        ((ReceiptViewController) controller).loadNullReceipt();
                    } else {
                        System.err.println("Controller no es ReceiptViewController: " + controller.getClass());
                    }
                },
                null
        );
    }

    @FXML
    public void onUpdateCard(ActionEvent event) {
      try {
        // Obtener la solicitud de tarjeta actual del usuario
        CreditCardApplication currentApplication =
            cardService.getCreditCardApplicationByUserId(
                currentUser.getUserId()
            );
        if (currentApplication == null) {
          LOGGER.warn("No se encontró una solicitud de tarjeta para el usuario: {}", currentUser.getUserId());
          return;
        }

        // Abrir el modal de actualización usando SceneSwitcher
        sceneSwitcher.openModalAndRunCallback(
            event,
            "/credit-card-update.fxml", // Este es tu FXML de actualizar tarjeta
            "Actualizar Tarjeta",
            (controller) -> {
              if (controller instanceof org.jala.university.presentation.controller.CreditCardViewController) {
                CreditCardViewController ccController =
                    (CreditCardViewController) controller;
                ccController.setCreditCardApplication(currentApplication); // Pasamos la aplicación actual
              } else {
                LOGGER.error("Controller no es CreditCardViewController: {}", controller.getClass());
              }
            },
            null // Callback adicional si quieres ejecutar algo después de cerrar
        );

      } catch (Exception ex) {
        LOGGER.error("Error al abrir el modal de actualización de tarjeta: {}", ex.getMessage(), ex);
      }
    }

}
