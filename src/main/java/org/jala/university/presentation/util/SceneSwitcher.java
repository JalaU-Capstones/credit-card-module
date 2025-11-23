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
import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

@Component
public final class SceneSwitcher {

    private final SpringFXMLLoader springFXMLLoader;
    private final Map<String, Scene> sceneCache = new HashMap<>();
    private final Map<String, Object> controllerCache = new HashMap<>();

    public SceneSwitcher(SpringFXMLLoader springFXMLLoader) {
        this.springFXMLLoader = springFXMLLoader;
    }

    public static void switchScene(Scene scene, String fxmlFile) throws IOException {
        if (scene != null) {
            Parent root = (Parent) new SpringFXMLLoader(null).load(fxmlFile).getRoot();
            scene.setRoot(root);
        }
    }

    @SuppressWarnings("unchecked")
    public <T> void switchScene(ActionEvent event, String fxmlPath, String title,
                                Consumer<T> controllerConfigurator) throws IOException {
        switchScene((Node) event.getSource(), fxmlPath, title, controllerConfigurator);
    }

    @SuppressWarnings("unchecked")
    public <T> void switchScene(Node eventSource, String fxmlPath, String title,
                                Consumer<T> controllerConfigurator) throws IOException {
        Scene currentScene = eventSource.getScene();
        if (currentScene == null) {
            throw new IllegalStateException("Node is not attached to a scene. Use switchScene(Stage, ...) instead.");
        }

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

        if (controllerConfigurator != null) {
            controllerConfigurator.accept(controller);
        }

        Stage stage = (Stage) currentScene.getWindow();
        stage.setScene(scene);
        stage.setTitle(title);
        stage.show();
    }

    public void switchScene(ActionEvent event, String fxmlPath, String title) throws IOException {
        switchScene(event, fxmlPath, title, null);
    }

    public void switchScene(Node eventSource, String fxmlPath, String title) throws IOException {
        switchScene(eventSource, fxmlPath, title, null);
    }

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
