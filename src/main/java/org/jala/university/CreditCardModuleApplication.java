package org.jala.university;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Clase principal de la aplicación JavaFX.
 * Punto de entrada para el módulo de compra con tarjeta de débito.
 */
public class CreditCardModuleApplication extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Cargar el archivo FXML
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/purchase-debit-view.fxml")
        );

        Parent root = loader.load();

        // Configurar la escena
        Scene scene = new Scene(root, 900, 700);

        // Configurar el stage
        primaryStage.setTitle("Compra con Tarjeta de Débito - Sistema Bancario");
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);

        // Mostrar la ventana
        primaryStage.show();
    }

    @Override
    public void stop() throws Exception {
        super.stop();

        System.out.println("Aplicación cerrada correctamente");
    }

    public static void main(String[] args) {
        launch(args);
    }
}