package org.jala.university;

import javafx.application.Application;
import javafx.stage.Stage;
import org.jala.university.presentation.MainView;

/**
 * Main entry point for the Credit Card Module JavaFX application.
 * This class extends {@link Application} but delegates the actual application launch
 * to {@link MainView}.
 */
public final class MainApp extends Application {

    /**
     * The main method to launch the JavaFX application.
     *
     * @param args Command line arguments.
     */
    public static void main(String[] args) {
        MainView.launch(args);
    }

    /**
     * The start method is called after the init method, and after the system is ready
     * for the application to begin running.
     * Note: In this setup, the start method of MainApp is not directly invoked as
     * MainView.launch(args) takes over.
     *
     * @param stage The primary stage for this application, onto which the application scene can be set.
     * @throws Exception if something goes wrong.
     */
    @Override
    public void start(Stage stage) throws Exception {
        stage.show();
    }
}
