package org.jala.university.presentation;

import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.jala.university.ServiceFactory; // Importar ServiceFactory
import org.jala.university.application.service.SessionService;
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
        ServiceFactory.setApplicationContext(context); // Establecer el contexto de Spring en ServiceFactory
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        SpringFXMLLoader fxmlLoader = context.getBean(SpringFXMLLoader.class);
        SessionService sessionService = context.getBean(SessionService.class);

        String initialView = "/main-view.fxml";
        String title = APPLICATION_TITLE;

        if (sessionService.getCurrentUserId() == null) {
            initialView = "/login-view.fxml";
            title = "Login";
        }

        SpringFXMLLoader.LoadResult loadResult = fxmlLoader.load(initialView);
        Parent root = loadResult.getRoot();

        Scene scene = new Scene(root);
        primaryStage.setScene(scene);
        primaryStage.setTitle(title);
        primaryStage.show();

        if (!initialView.equals("/login-view.fxml")) {
            MainViewController controller = (MainViewController) loadResult.getController();
            controller.refreshForm();
        }
    }

    @Override
    public void stop() {
        context.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
