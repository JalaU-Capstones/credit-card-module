package org.jala.university.presentation.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.jala.university.ServiceFactory;
import org.jala.university.application.dto.UserDto;
import org.jala.university.application.service.UserService;
import org.jala.university.domain.entity.Role;
import org.jala.university.presentation.util.SceneSwitcher;

import java.io.IOException;
import java.util.Collections;

public class RegisterController {

    @FXML
    private TextField nameField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button registerButton;

    @FXML
    private Button backToLoginButton;

    @FXML
    private Label errorLabel;

    private final UserService userService;
    private final SceneSwitcher sceneSwitcher;

    public RegisterController() {
        this.userService = ServiceFactory.getInstance().createUserService();
        this.sceneSwitcher = new SceneSwitcher();
    }

    @FXML
    private void handleRegister() {
        String name = nameField.getText();
        String email = emailField.getText();
        String password = passwordField.getText();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("All fields are required.");
            return;
        }

        try {
            UserDto userDto = UserDto.builder()
                    .username(name)
                    .email(email)
                    .password(password)
                    .role(Role.CLIENT)
                    .accounts(Collections.emptyList())
                    .build();
            userService.createUser(userDto);
            sceneSwitcher.switchScene(registerButton.getScene(), "/view/LoginView.fxml");
        } catch (Exception e) {
            errorLabel.setText("Failed to register user. Please try again.");
        }
    }

    @FXML
    private void handleBackToLogin() {
        try {
            sceneSwitcher.switchScene(backToLoginButton.getScene(), "/view/LoginView.fxml");
        } catch (IOException e) {
            errorLabel.setText("Failed to load login view.");
        }
    }
}
