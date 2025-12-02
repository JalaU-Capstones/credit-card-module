package org.jala.university.presentation.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.jala.university.application.service.SessionService;
import org.jala.university.application.service.UserService;
import org.jala.university.application.service.exception.AccesoDenegadoException;
import org.jala.university.presentation.util.CurrentUser;
import org.jala.university.presentation.util.SceneSwitcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;

import java.io.IOException;

@Controller
public class LoginController {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoginController.class);

    @FXML
    private TextField emailField; // Asumimos que este es el campo para el username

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
    private final CurrentUser currentUser;
    private final SceneSwitcher sceneSwitcher;

    public LoginController(UserService userService, SessionService sessionService,
                          CurrentUser currentUser, SceneSwitcher sceneSwitcher) {
        this.userService = userService;
        this.sessionService = sessionService;
        this.currentUser = currentUser;
        this.sceneSwitcher = sceneSwitcher;
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String username = emailField.getText().trim();
        String password = passwordField.getText();
        // TEMPORAL: LOGUEAR CONTRASEÑA EN TEXTO PLANO PARA DEPURACIÓN
        LOGGER.info("DEBUG_LOGIN: Contraseña en texto plano antes de autenticar: '{}'", password);

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Username and password are required.");
            showAlert("Error de inicio de sesión", "Usuario y contraseña son obligatorios.");
            LOGGER.warn("Intento de login con campos vacíos.");
            return;
        }

        try {
            userService.authenticate(username, password);
            LOGGER.info("Login exitoso para el usuario: {}", username);
            errorLabel.setText("");
            emailField.clear();
            passwordField.clear();
            sceneSwitcher.switchScene(event, "/main-view.fxml", "Main View");
        } catch (AccesoDenegadoException e) {
            LOGGER.warn("Fallo de login para el usuario {}: {}", username, e.getMessage());
            showAlert("Error de inicio de sesión", "Credenciales inválidas. Por favor, inténtelo de nuevo.");
            passwordField.clear();
        } catch (IOException e) {
            LOGGER.error("Error al cargar la vista principal después del login exitoso para {}: {}",
                    username, e.getMessage());
            showAlert("Error de navegación", "No se pudo cargar la vista principal.");
        } catch (Exception e) {
            LOGGER.error("Error inesperado durante el login para {}: {}", username, e.getMessage(), e);
            showAlert("Error interno", "Ocurrió un error inesperado. Por favor, contacte al soporte.");
            passwordField.clear();
        }
    }

    @FXML
    private void handleGoToRegister(ActionEvent event) {
        try {
            sceneSwitcher.switchScene(event, "/register-view.fxml", "Register");
        } catch (IOException e) {
            LOGGER.error("Error al cargar la vista de registro: {}", e.getMessage(), e);
            showAlert("Error de navegación", "No se pudo cargar la vista de registro.");
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
