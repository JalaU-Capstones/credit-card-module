package org.jala.university.presentation.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert; // Importar Alert
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.jala.university.application.dto.UserDto;
import org.jala.university.application.service.UserService;
import org.jala.university.domain.entity.Role;
import org.jala.university.presentation.util.SceneSwitcher;
import org.slf4j.Logger; // Importar Logger
import org.slf4j.LoggerFactory; // Importar LoggerFactory
import org.springframework.stereotype.Controller;

import java.io.IOException;
import java.util.Collections;
import java.util.NoSuchElementException; // Importar NoSuchElementException

/**
 * Controller responsable del registro de nuevos usuarios.
 */
@Controller
public class RegisterController {

    private static final Logger LOGGER = LoggerFactory.getLogger(RegisterController.class); // Logger
    private static final int MIN_USERNAME_LENGTH = 3;
    private static final int MIN_PASSWORD_LENGTH = 6;

    @FXML
    private TextField firstNameField;

    @FXML
    private TextField lastNameField;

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

    public RegisterController(UserService userService, SceneSwitcher sceneSwitcher) { // Constructor modificado
        this.userService = userService;
        this.sceneSwitcher = sceneSwitcher;
    }

    /**
     * Maneja el evento de registro; valida campos y crea el usuario.
     *
     * @param event evento de acción generado por el botón de registro
     */
    @FXML
    private void handleRegister(ActionEvent event) {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String username = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        LOGGER.info("DEBUG_REGISTER: Contraseña en texto plano antes de encriptar: '{}'", password);

        if (firstName.isEmpty() || lastName.isEmpty() || username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showAlert("Error de Registro", "Todos los campos son obligatorios.");
            LOGGER.warn("Intento de registro con campos vacíos.");
            return;
        }

        if (username.length() < MIN_USERNAME_LENGTH) {
            showAlert("Error de Registro", "El nombre de usuario debe tener al menos 3 caracteres.");
            return;
        }

        if (password.length() < MIN_PASSWORD_LENGTH) {
            showAlert("Error de Registro", "La contraseña debe tener al menos 6 caracteres.");
            return;
        }

        if (!email.contains("@")) {
            showAlert("Error de Registro", "Por favor, introduce una dirección de correo electrónico válida.");
            return;
        }

        try {
            try {
                userService.getUserByUsername(username);
                showAlert("Error de Registro", "El nombre de usuario ya existe. Por favor, elige otro.");
                LOGGER.warn("Intento de registro con nombre de usuario ya existente: {}", username);
                return;
            } catch (NoSuchElementException e) {
                LOGGER.info("Nombre de usuario disponible: {}", username);
            }

            UserDto userDto = UserDto.builder()
                    .username(username)
                    .email(email)
                    .password(password)
                    .role(Role.CLIENT)
                    .accounts(Collections.emptyList())
                    .build();

            // Set first and last name using setters to avoid Lombok builder mismatch across modules
            userDto.setFirstName(firstName);
            userDto.setLastName(lastName);

            userService.createUser(userDto);
            LOGGER.info("Usuario registrado exitosamente: {}", username);
            showAlert("Registro Exitoso", "¡Tu cuenta ha sido creada! Ahora puedes iniciar sesión.");
            firstNameField.clear();
            lastNameField.clear();
            nameField.clear();
            emailField.clear();
            passwordField.clear();
            sceneSwitcher.switchScene(event, "/login-view.fxml", "Login");
        } catch (IllegalArgumentException e) {
            LOGGER.warn("Error de registro por argumento inválido para {}: {}", username, e.getMessage());
            showAlert("Error de Registro", e.getMessage());
        } catch (IOException e) {
            LOGGER.error("Error al cargar la vista de login después del registro exitoso para {}: {}",
                    username, e.getMessage(), e);
            showAlert("Error de Navegación", "No se pudo cargar la vista de inicio de sesión.");
        } catch (Exception e) {
            LOGGER.error("Error inesperado durante el registro para {}: {}", username, e.getMessage(), e);
            showAlert("Error Interno",
                    "Ocurrió un error inesperado durante el registro. Por favor, contacta al soporte.");
        }
    }

    @FXML
    private void handleBackToLogin(ActionEvent event) {
        try {
            sceneSwitcher.switchScene(event, "/login-view.fxml", "Login");
        } catch (IOException e) {
            LOGGER.error("Error al cargar la vista de login: {}", e.getMessage(), e);
            showAlert("Error de Navegación", "No se pudo cargar la vista de inicio de sesión.");
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION); // Cambiado a INFORMATION para éxito, ERROR para fallos
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
