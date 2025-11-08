package com.tarjetacredito.presentation;

import com.tarjetacredito.infrastructure.config.DependencyInjection;
import com.tarjetacredito.presentation.controllers.EvaluacionSolicitudesController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Clase principal de JavaFX
 */
public class MainApplication extends Application {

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
                getClass().getResource("/fxml/evaluacion-solicitudes.fxml")
        );
        loader.setController(controller);
        Parent root = loader.load();

        // Configurar escena
        Scene scene = new Scene(root, 1400, 800);
        scene.getStylesheets().add(
                getClass().getResource("/css/styles.css").toExternalForm()
        );

        // Configurar ventana
        primaryStage.setTitle("HU7: Sistema de Evaluación de Solicitudes - Tarjetas de Crédito");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1200);
        primaryStage.setMinHeight(700);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}