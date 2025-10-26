package org.jala.university.presentation.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import org.jala.university.commons.presentation.BaseController;

public class MainViewController extends BaseController {

    @FXML
    private Label messageLabel;

    @FXML
    private void onCardApplication() {
        messageLabel.setText("Abriendo formulario");
    }
}
