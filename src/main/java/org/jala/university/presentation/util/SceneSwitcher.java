package org.jala.university.presentation.util;

import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

@Component
public final class SceneSwitcher {

    private final SpringFXMLLoader springFXMLLoader;
    private final Map<String, Scene> sceneCache = new HashMap<>();
    private final Map<String, Object> controllerCache = new HashMap<>();

    /**
     * Constructs a SceneSwitcher.
     *
     * @param springFXMLLoader The loader for FXML files with Spring integration.
     */
    public SceneSwitcher(SpringFXMLLoader springFXMLLoader) {
        this.springFXMLLoader = springFXMLLoader;
    }

    /**
     * Switches the scene using an ActionEvent.
     *
     * @param event                  The ActionEvent that triggered the scene switch.
     * @param fxmlPath               The path to the FXML file.
     * @param title                  The title of the new scene.
     * @param controllerConfigurator A consumer to configure the controller.
     * @param <T>                    The type of the controller.
     * @throws IOException If the FXML file cannot be loaded.
     */
    @SuppressWarnings("unchecked")
    public <T> void switchScene(ActionEvent event, String fxmlPath, String title,
                                Consumer<T> controllerConfigurator) throws IOException {
        switchScene((Node) event.getSource(), fxmlPath, title, controllerConfigurator);
    }

    /**
     * Switches the scene using a Node as the event source.
     * This overload is useful when the event is not an ActionEvent (e.g., MouseEvent).
     *
     * @param eventSource            The Node that triggered the scene switch.
     * @param fxmlPath               The path to the FXML file.
     * @param title                  The title of the new scene.
     * @param controllerConfigurator A consumer to configure the controller.
     * @param <T>                    The type of the controller.
     * @throws IOException If the FXML file cannot be loaded.
     */
    @SuppressWarnings("unchecked")
    public <T> void switchScene(Node eventSource, String fxmlPath, String title,
                                Consumer<T> controllerConfigurator) throws IOException {
        Scene scene = sceneCache.get(fxmlPath);
        Parent root;
        T controller;

        if (scene == null) {
            SpringFXMLLoader.LoadResult loadResult = springFXMLLoader.load(fxmlPath);
            root = loadResult.getRoot();
            controller = (T) loadResult.getController();
            scene = new Scene(root);
            sceneCache.put(fxmlPath, scene);
            controllerCache.put(fxmlPath, controller);
        } else {
            root = scene.getRoot();
            controller = (T) controllerCache.get(fxmlPath);
            // If the scene is reused, call refreshForm() if it exists on the controller
            if (controller != null) {
                try {
                    java.lang.reflect.Method refreshMethod = controller.getClass().getMethod("refreshForm");
                    refreshMethod.invoke(controller);
                } catch (NoSuchMethodException e) {
                    // Method not found, ignore (not all controllers will have it)
                } catch (IllegalAccessException | InvocationTargetException e) {
                    // Log other reflection errors
                    System.err.println("Error invoking refreshForm on controller: " + e.getMessage());
                    e.printStackTrace(); // Print stack trace for debugging
                }
            }
        }

        if (controllerConfigurator != null) {
            controllerConfigurator.accept(controller);
        }

        Stage stage = (Stage) eventSource.getScene().getWindow();
        stage.setScene(scene);
        stage.setTitle(title);
        stage.show();
    }

    /**
     * Switches the scene using an ActionEvent.
     *
     * @param event    The ActionEvent that triggered the scene switch.
     * @param fxmlPath The path to the FXML file.
     * @param title    The title of the new scene.
     * @throws IOException If the FXML file cannot be loaded.
     */
    public void switchScene(ActionEvent event, String fxmlPath, String title) throws IOException {
        switchScene(event, fxmlPath, title, null);
    }

    /**
     * Switches the scene using a Node as the event source.
     *
     * @param eventSource The Node that triggered the scene switch.
     * @param fxmlPath    The path to the FXML file.
     * @param title       The title of the new scene.
     * @throws IOException If the FXML file cannot be loaded.
     */
    public void switchScene(Node eventSource, String fxmlPath, String title) throws IOException {
        switchScene(eventSource, fxmlPath, title, null);
    }

    /**
     * Switches the scene using a Stage directly.
     * This overload is useful for initial scene setup where no event has occurred yet.
     *
     * @param stage    The primary Stage.
     * @param fxmlPath The path to the FXML file.
     * @param title    The title of the new scene.
     * @param <T>      The type of the controller.
     * @throws IOException If the FXML file cannot be loaded.
     */
    @SuppressWarnings("unchecked")
    public <T> void switchScene(Stage stage, String fxmlPath, String title) throws IOException {
        Scene scene = sceneCache.get(fxmlPath);
        Parent root;
        T controller;

        if (scene == null) {
            SpringFXMLLoader.LoadResult loadResult = springFXMLLoader.load(fxmlPath);
            root = loadResult.getRoot();
            controller = (T) loadResult.getController();
            scene = new Scene(root);
            sceneCache.put(fxmlPath, scene);
            controllerCache.put(fxmlPath, controller);
        } else {
            root = scene.getRoot();
            controller = (T) controllerCache.get(fxmlPath);
            if (controller != null) {
                try {
                    java.lang.reflect.Method refreshMethod = controller.getClass().getMethod("refreshForm");
                    refreshMethod.invoke(controller);
                } catch (NoSuchMethodException e) {
                    // Method not found, ignore
                } catch (IllegalAccessException | InvocationTargetException e) {
                    System.err.println("Error invoking refreshForm on controller: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        }

        stage.setScene(scene);
        stage.setTitle(title);
        stage.show();
    }

    /**
     * Opens a modal and runs a callback on close.
     *
     * @param event                  The ActionEvent that triggered the modal opening.
     * @param fxmlPath               The path to the FXML file.
     * @param title                  The title of the modal.
     * @param controllerConfigurator A consumer to configure the controller.
     * @param onCloseCallback        A runnable to execute when the modal is closed.
     * @param <T>                    The type of the controller.
     * @throws IOException If the FXML file cannot be loaded.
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
}
