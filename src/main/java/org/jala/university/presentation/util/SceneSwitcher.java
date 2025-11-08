package org.jala.university.presentation.util;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Utility class for switching between different scenes (views) in a JavaFX application.
 * This class provides a static method to load an FXML file and display it as a new scene.
 */
public final class SceneSwitcher {

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private SceneSwitcher() {
        // Utility class
    }

    /**
     * Switches the current scene of the application to a new scene loaded from an FXML file.
     *
     * @param event The {@link ActionEvent} that triggered the scene switch. Used to get the current stage.
     * @param fxmlPath The path to the FXML file for the new scene (e.g., "/path/to/view.fxml").
     * @param title The title to set for the new stage.
     * @throws IOException If the FXML file cannot be found or loaded.
     */
    public static void switchScene(ActionEvent event, String fxmlPath, String title) throws IOException {
        URL resource = SceneSwitcher.class.getResource(fxmlPath);
        if (resource == null) {
            throw new IOException("Cannot find FXML file: " + fxmlPath);
        }

        FXMLLoader loader = new FXMLLoader(resource);
        Parent root = loader.load();

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setTitle(title);
        stage.show();
    }
}
