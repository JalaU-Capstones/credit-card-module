package org.jala.university.presentation;

import javafx.application.Application;
import javafx.stage.Stage;
import org.jala.university.presentation.util.SceneSwitcher;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@SpringBootApplication(scanBasePackages = {
    "org.jala.university.application",
    "org.jala.university.domain",
    "org.jala.university.infrastructure",
    "org.jala.university.presentation"
})
@EntityScan(basePackages = "org.jala.university.domain.entity")
public class MainApplication extends Application {

    private ConfigurableApplicationContext applicationContext;

    /**
     * Initializes the Spring context before the JavaFX application starts.
     * This method is part of the JavaFX lifecycle. Subclasses should call
     * super.init() to ensure the context is created.
     */
    @Override
    public void init() {
        String[] args = getParameters().getRaw().toArray(new String[0]);
        this.applicationContext = SpringApplication.run(MainApplication.class, args);
    }

    /**
     * The main entry point for the JavaFX application.
     * This method is called after init() and is where the primary stage is configured.
     * Subclasses should call super.start() if they override this method.
     *
     * @param primaryStage the primary stage for this application.
     * @throws Exception if an error occurs during startup.
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        SceneSwitcher sceneSwitcher = applicationContext.getBean(SceneSwitcher.class);
        primaryStage.setTitle("Bank System - Credit Card Module");
        sceneSwitcher.switchScene(primaryStage, "/login-view.fxml", "Login");
        primaryStage.show();
    }

    /**
     * Called when the application is stopped.
     * This method is part of the JavaFX lifecycle and is used to close the Spring context.
     * Subclasses should call super.stop() to ensure resources are released.
     */
    @Override
    public void stop() {
        this.applicationContext.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
