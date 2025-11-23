package org.jala.university.presentation;

import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.jala.university.config.CreditCardModuleApplication;
import org.jala.university.commons.presentation.util.SpringFXMLLoader;
import org.jala.university.presentation.controller.MainViewController;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

public final class MainView extends Application {

    private static final String APPLICATION_TITLE = "Credit Card Module Application";
    private ConfigurableApplicationContext context;

    @Override
    public void init() {
        context = SpringApplication.run(CreditCardModuleApplication.class);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        SpringFXMLLoader fxmlLoader = context.getBean(SpringFXMLLoader.class);
        SpringFXMLLoader.LoadResult loadResult = fxmlLoader.load("/main-view.fxml");
        Parent root = loadResult.getRoot();
        primaryStage.setScene(new Scene(root));
        primaryStage.setTitle(APPLICATION_TITLE);
        primaryStage.show();

        MainViewController controller = (MainViewController) loadResult.getController();
        controller.loadIfNotAuthenticated(primaryStage);
    }

    @Override
    public void stop() {
        context.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
