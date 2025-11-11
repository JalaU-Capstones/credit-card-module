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

    public SceneSwitcher(SpringFXMLLoader springFXMLLoader) {
        this.springFXMLLoader = springFXMLLoader;
    }

    public <T> void switchScene(ActionEvent event, String fxmlPath, String title,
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

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(scene);
        stage.setTitle(title);
        stage.show();
    }

    public void switchScene(ActionEvent event, String fxmlPath, String title) throws IOException {
        switchScene(event, fxmlPath, title, null);
    }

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
