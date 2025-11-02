package org.jala.university.presentation;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.jala.university.commons.presentation.ViewSwitcher;

import java.io.IOException;

/**
 * The main view class for the Credit Card Module JavaFX application.
 * This class extends {@link Application} and is responsible for setting up the primary stage
 * and loading the initial scene of the application.
 */
public final class MainView extends Application {

    /**
     * The title of the application window.
     */
    private static final String APPLICATION_TITLE = "Credit Card Module Application";

    /**
     * The entry point for the JavaFX application.
     * This method is called after the system is ready for the application to begin running.
     *
     * @param primaryStage The primary stage for this application, onto which the application scene can be set.
     * @throws IOException If the FXML file for the main view cannot be loaded.
     */
    @Override
    public void start(Stage primaryStage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/main-view.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root);
        ViewSwitcher.setup(primaryStage, scene);
        primaryStage.setScene(scene);
        primaryStage.setTitle(APPLICATION_TITLE);
        primaryStage.show();
    }

    /**
     * The main method that launches the JavaFX application.
     *
     * @param args Command line arguments passed to the application.
     */
    public static void main(String[] args) {
        launch(args);
    }
}
