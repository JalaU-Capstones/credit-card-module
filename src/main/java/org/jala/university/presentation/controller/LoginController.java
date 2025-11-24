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
import org.jala.university.application.service.UserServiceImpl;
import org.jala.university.presentation.util.CurrentUser;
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
    private final UserServiceImpl userServiceImpl;
    private final SessionService sessionService;
    private final CurrentUser currentUser;
    private final SceneSwitcher sceneSwitcher;

    public LoginController(UserService userService, UserServiceImpl userServiceImpl, SessionService sessionService,
                          CurrentUser currentUser, SceneSwitcher sceneSwitcher) {
        this.userService = userService;
        this.userServiceImpl = userServiceImpl;
        this.sessionService = sessionService;
        this.currentUser = currentUser;
        this.sceneSwitcher = sceneSwitcher;
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String username = emailField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Username and password are required.");
            return;
        }

        try {
            UserDto userDto = userService.getUserByUsername(username);

            if (userDto != null && userServiceImpl.validatePassword(password, userDto.getPassword())) {
                sessionService.setCurrentUserId(userDto.getId());
                currentUser.setUserId(userDto.getId());
                errorLabel.setText("");
                emailField.clear();
                passwordField.clear();
                sceneSwitcher.switchScene(event, "/main-view.fxml", "Main View");
            } else {
                errorLabel.setText("Invalid username or password.");
                passwordField.clear();
            }
        } catch (IOException e) {
            errorLabel.setText("Failed to load main view.");
        } catch (Exception e) {
            errorLabel.setText("Login failed. Please try again.");
        }
    }

    @FXML
    private void handleGoToRegister(ActionEvent event) {
        try {
            sceneSwitcher.switchScene(event, "/register-view.fxml", "Register");
        } catch (IOException e) {
            errorLabel.setText("Failed to load registration view.");
        }
    }
}
