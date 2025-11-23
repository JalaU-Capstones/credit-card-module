package org.jala.university.presentation.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.jala.university.application.dto.UserDto;
import org.jala.university.application.service.SessionService;
import org.jala.university.application.service.UserService;
import org.jala.university.presentation.util.SceneSwitcher;
import org.springframework.stereotype.Controller;

import java.io.IOException;

@Controller
public class LoginController {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button loginButton;

    @FXML
    private Button registerButton;

    @FXML
    private Label errorLabel;

    private final UserService userService;
    private final SessionService sessionService;
    private final SceneSwitcher sceneSwitcher;

    public LoginController(UserService userService, SessionService sessionService, SceneSwitcher sceneSwitcher) {
        this.userService = userService;
        this.sessionService = sessionService;
        this.sceneSwitcher = sceneSwitcher;
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String email = emailField.getText();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Email and password are required.");
            return;
        }

        try {
            UserDto user = userService.getUserByUsername(email);
            if (user != null && user.getPassword().equals(password)) {
                sessionService.setCurrentUserId(user.getId());
                sceneSwitcher.switchScene(event, "/view/MainView.fxml", "Main View");
            } else {
                errorLabel.setText("Invalid credentials. Please try again.");
            }
        } catch (Exception e) {
            errorLabel.setText("An error occurred during login.");
        }
    }

    @FXML
    private void handleGoToRegister(ActionEvent event) {
        try {
            sceneSwitcher.switchScene(event, "/view/RegisterView.fxml", "Register");
        } catch (IOException e) {
            errorLabel.setText("Failed to load registration view.");
        }
    }
}
