package org.jala.university.presentation.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import org.jala.university.ServiceFactory;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.commons.presentation.BaseController;
import org.jala.university.commons.presentation.ViewSwitcher;
import org.jala.university.presentation.CreditCardView;

import java.io.IOException;

public final class MainViewController extends BaseController {

    private CreditCardApplication currentApplication;

    @FXML
    public void initialize() {
        currentApplication = ServiceFactory.getCreditCardApplication();
        // To test the read-only mode, you could set the status here:
        // currentApplication.setStatus("EN_REVISION");
    }

    @FXML
    private void onCardApplication(ActionEvent event) throws IOException {
        ViewSwitcher.switchTo(CreditCardView.FORMULARIO.getView());
    }

    @FXML
    private void onCreditLimitControl(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/credit-card-view.fxml"));
        Parent newRoot = loader.load();

        Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        currentStage.setScene(new Scene(newRoot));
        currentStage.setTitle("Control de Límite de Crédito");
        currentStage.show();
    }

}
