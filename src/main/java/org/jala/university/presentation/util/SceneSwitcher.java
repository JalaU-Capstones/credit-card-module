package org.jala.university.presentation.util;

import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.jala.university.commons.presentation.util.SpringFXMLLoader;
import org.jala.university.presentation.controller.SeeCardController;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Utility class for switching scenes in a JavaFX application, integrated with Spring for controller management.
 * This class ensures that all FXML controllers are instantiated and managed by the Spring ApplicationContext.
 */
@Component
public final class SceneSwitcher {

    private final SpringFXMLLoader springFXMLLoader;

    /**
     * Constructs a SceneSwitcher with a SpringFXMLLoader.
     *
     * @param springFXMLLoader The SpringFXMLLoader instance used to load FXML files and their controllers.
     */
    public SceneSwitcher(SpringFXMLLoader springFXMLLoader) {
        this.springFXMLLoader = springFXMLLoader;
    }

    /**
     * Switches the scene based on an ActionEvent, loading the specified FXML file.
     * The controller for the FXML file will be retrieved from the Spring context.
     *
     * @param <T>                      The type of the controller.
     * @param event                    The ActionEvent that triggered the scene switch.
     * @param fxmlPath                 The path to the FXML file.
     * @param title                    The title for the new stage.
     * @param controllerConfigurator   A consumer to configure the controller after it's loaded.
     * @throws IOException             If the FXML file cannot be loaded.
     */
    @SuppressWarnings("unchecked")
    public <T> void switchScene(ActionEvent event, String fxmlPath, String title,
                                Consumer<T> controllerConfigurator) throws IOException {
        switchScene((Node) event.getSource(), fxmlPath, title, controllerConfigurator);
    }

    /**
     * Switches the scene based on a Node, loading the specified FXML file.
     * The controller for the FXML file will be retrieved from the Spring context.
     *
     * @param <T>                      The type of the controller.
     * @param eventSource              The Node that triggered the scene switch.
     * @param fxmlPath                 The path to the FXML file.
     * @param title                    The title for the new stage.
     * @param controllerConfigurator   A consumer to configure the controller after it's loaded.
     * @throws IOException             If the FXML file cannot be loaded.
     */
    @SuppressWarnings("unchecked")
    public <T> void switchScene(Node eventSource, String fxmlPath, String title,
                                Consumer<T> controllerConfigurator) throws IOException {
        Scene currentScene = eventSource.getScene();
        if (currentScene == null) {
            throw new IllegalStateException("Node is not attached to a scene. Use switchScene(Stage, ...) instead.");
        }

        SpringFXMLLoader.LoadResult loadResult = springFXMLLoader.load(fxmlPath);
        Parent root = loadResult.getRoot();
        T controller = (T) loadResult.getController();
        Scene scene = new Scene(root);

        if (controllerConfigurator != null) {
            controllerConfigurator.accept(controller);
        }

        Stage stage = (Stage) currentScene.getWindow();
        stage.setScene(scene);
        stage.setTitle(title);
        stage.show();
    }

    /**
     * Switches the scene based on an ActionEvent, loading the specified FXML file without controller configuration.
     *
     * @param event        The ActionEvent that triggered the scene switch.
     * @param fxmlPath     The path to the FXML file.
     * @param title        The title for the new stage.
     * @throws IOException If the FXML file cannot be loaded.
     */
    public void switchScene(ActionEvent event, String fxmlPath, String title) throws IOException {
        switchScene(event, fxmlPath, title, null);
    }

    /**
     * Switches the scene based on a Node, loading the specified FXML file without controller configuration.
     *
     * @param eventSource  The Node that triggered the scene switch.
     * @param fxmlPath     The path to the FXML file.
     * @param title        The title for the new stage.
     * @throws IOException If the FXML file cannot be loaded.
     */
    public void switchScene(Node eventSource, String fxmlPath, String title) throws IOException {
        switchScene(eventSource, fxmlPath, title, null);
    }

    /**
     * Switches the scene for a given stage, loading the specified FXML file.
     *
     * @param <T>          The type of the controller.
     * @param stage        The stage to switch the scene on.
     * @param fxmlPath     The path to the FXML file.
     * @param title        The title for the new stage.
     * @throws IOException If the FXML file cannot be loaded.
     */
    @SuppressWarnings("unchecked")
    public <T> void switchScene(Stage stage, String fxmlPath, String title) throws IOException {
        SpringFXMLLoader.LoadResult loadResult = springFXMLLoader.load(fxmlPath);
        Parent root = loadResult.getRoot();
        Scene scene = new Scene(root);

        stage.setScene(scene);
        stage.setTitle(title);
        stage.show();
    }

    /**
     * Opens a modal dialog, loading the specified FXML file and configuring its controller.
     *
     * @param <T>                      The type of the controller.
     * @param event                    The ActionEvent that triggered the modal opening.
     * @param fxmlPath                 The path to the FXML file for the modal.
     * @param title                    The title for the modal window.
     * @param controllerConfigurator   A consumer to configure the controller after it's loaded.
     * @param onCloseCallback          A Runnable to execute when the modal is closed.
     * @throws IOException             If the FXML file cannot be loaded.
     */
    @SuppressWarnings("unchecked")
    public <T> void openModalAndRunCallback(ActionEvent event, String fxmlPath, String title,
                                            Consumer<T> controllerConfigurator,
                                            Runnable onCloseCallback) throws IOException {
        SpringFXMLLoader.LoadResult loadResult = springFXMLLoader.load(fxmlPath);
        Parent root = loadResult.getRoot();
        T controller = (T) loadResult.getController();

        if (controllerConfigurator != null) {
            controllerConfigurator.accept(controller);
        }

        Stage parentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Stage modalStage = new Stage();
        modalStage.initOwner(parentStage);
        modalStage.initModality(Modality.APPLICATION_MODAL);
        modalStage.setTitle(title);
        modalStage.setScene(new Scene(root));

        modalStage.setOnHidden(e -> {
            if (onCloseCallback != null) {
                onCloseCallback.run();
            }
        });

        modalStage.showAndWait();
    }

    /**
     * Opens a modal dialog, loading the specified FXML file and configuring its controller.
     * This overload accepts a Node as the event source, useful for non-ActionEvent triggers like MouseEvent.
     *
     * @param <T>                      The type of the controller.
     * @param eventSource              The Node that triggered the modal opening.
     * @param fxmlPath                 The path to the FXML file for the modal.
     * @param title                    The title for the modal window.
     * @param controllerConfigurator   A consumer to configure the controller after it's loaded.
     * @param onCloseCallback          A Runnable to execute when the modal is closed.
     * @throws IOException             If the FXML file cannot be loaded.
     */
    @SuppressWarnings("unchecked")
    public <T> void openModalAndRunCallback(Node eventSource, String fxmlPath, String title,
                                            Consumer<T> controllerConfigurator,
                                            Runnable onCloseCallback) throws IOException {
        SpringFXMLLoader.LoadResult loadResult = springFXMLLoader.load(fxmlPath);
        Parent root = loadResult.getRoot();
        T controller = (T) loadResult.getController();

        if (controllerConfigurator != null) {
            controllerConfigurator.accept(controller);
        }

        Stage parentStage = (Stage) eventSource.getScene().getWindow();
        Stage modalStage = new Stage();
        modalStage.initOwner(parentStage);
        modalStage.initModality(Modality.APPLICATION_MODAL);
        modalStage.setTitle(title);
        modalStage.setScene(new Scene(root));

        modalStage.setOnHidden(e -> {
            if (onCloseCallback != null) {
                onCloseCallback.run();
            }
        });

        modalStage.showAndWait();
    }

    /**
     * Switches the scene to display card details for a specific user.
     *
     * @param event        The ActionEvent that triggered the scene switch.
     * @param fxmlPath     The path to the FXML file for the card details view.
     * @param title        The title for the new stage.
     * @param userId       The UUID of the user whose card details are to be displayed.
     * @throws IOException If the FXML file cannot be loaded.
     */
    public void switchSceneToSeeCard(ActionEvent event, String fxmlPath, String title, UUID userId) throws IOException {
        SpringFXMLLoader.LoadResult loadResult = springFXMLLoader.load(fxmlPath);
        Parent root = loadResult.getRoot();
        SeeCardController controller = (SeeCardController) loadResult.getController();
        controller.loadCardDetails(userId);

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setTitle(title);
        stage.show();
    }
}
