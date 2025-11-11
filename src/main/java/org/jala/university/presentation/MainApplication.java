package org.jala.university.presentation;

import org.jala.university.infrastructure.config.DependencyInjection;
import org.jala.university.presentation.controllers.EvaluacionSolicitudesController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Clase principal de JavaFX.
 */
public final class MainApplication extends Application {

    private static final double DEFAULT_WIDTH = 1400;
    private static final double DEFAULT_HEIGHT = 800;
    private static final double MIN_WIDTH = 1200;
    private static final double MIN_HEIGHT = 700;

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Obtener dependencias
        DependencyInjection di = DependencyInjection.getInstance();

        // Crear controlador con dependencias
        EvaluacionSolicitudesController controller = new EvaluacionSolicitudesController(
                di.getEvaluarSolicitudUseCase(),
                di.getSecurityService().getOficialActual()
        );

        // Cargar FXML
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/evaluacion-solicitudes.fxml")
        );
        loader.setController(controller);
        Parent root = loader.load();

        // Configurar escena
        Scene scene = new Scene(root, DEFAULT_WIDTH, DEFAULT_HEIGHT);
        scene.getStylesheets().add(
                getClass().getResource("/css/styles.css").toExternalForm()
        );

        // Configurar ventana
        primaryStage.setTitle("HU7: Sistema de Evaluación de Solicitudes - Tarjetas de Crédito");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(MIN_WIDTH);
        primaryStage.setMinHeight(MIN_HEIGHT);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
