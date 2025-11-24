package org.jala.university.presentation.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.jala.university.application.dto.UserDto;
import org.jala.university.application.service.UserService;
import org.jala.university.application.service.UserServiceImpl;
import org.jala.university.domain.entity.Role;
import org.jala.university.presentation.util.SceneSwitcher;
import org.springframework.stereotype.Controller;

import java.io.IOException;
import java.util.Collections;

@Controller
public class RegisterController {

    private static final int MIN_USERNAME_LENGTH = 3;
    private static final int MIN_PASSWORD_LENGTH = 6;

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
    private final UserServiceImpl userServiceImpl;
    private final SceneSwitcher sceneSwitcher;

    public RegisterController(UserService userService, UserServiceImpl userServiceImpl, SceneSwitcher sceneSwitcher) {
        this.userService = userService;
        this.userServiceImpl = userServiceImpl;
        this.sceneSwitcher = sceneSwitcher;
    }

    @FXML
    private void handleRegister(ActionEvent event) {
        String username = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("All fields are required.");
            return;
        }

        if (username.length() < MIN_USERNAME_LENGTH) {
            errorLabel.setText("Username must be at least 3 characters long.");
            return;
        }

        if (password.length() < MIN_PASSWORD_LENGTH) {
            errorLabel.setText("Password must be at least 6 characters long.");
            return;
        }

        if (!email.contains("@")) {
            errorLabel.setText("Please enter a valid email address.");
            return;
        }

        try {
            if (userServiceImpl.findUserByUsernameForAuth(username) != null) {
                errorLabel.setText("Username already exists. Please choose another.");
                return;
            }

            UserDto userDto = UserDto.builder()
                    .username(username)
                    .email(email)
                    .password(password)
                    .role(Role.CLIENT)
                    .accounts(Collections.emptyList())
                    .build();

            userService.createUser(userDto);
            errorLabel.setText("");
            nameField.clear();
            emailField.clear();
            passwordField.clear();
            sceneSwitcher.switchScene(event, "/login-view.fxml", "Login");
        } catch (IllegalArgumentException e) {
            errorLabel.setText(e.getMessage());
        } catch (IOException e) {
            errorLabel.setText("Failed to load login view.");
        } catch (Exception e) {
            errorLabel.setText("Registration failed. Please try again.");
        }
    }

    @FXML
    private void handleBackToLogin(ActionEvent event) {
        try {
            sceneSwitcher.switchScene(event, "/login-view.fxml", "Login");
        } catch (IOException e) {
            errorLabel.setText("Failed to load login view.");
        }
    }
}
