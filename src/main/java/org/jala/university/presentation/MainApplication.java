package org.jala.university.presentation;

import javafx.application.Application;
import javafx.stage.Stage;
import org.jala.university.infrastructure.persistence.dao.CreditCardApplicationDAO;
import org.jala.university.presentation.util.SceneSwitcher;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.autoconfigure.domain.EntityScan;

/**
 * Main entry point for the JavaFX + Spring Boot application.
 * <p>
 * This class must not be declared as final because Spring Boot uses dynamic
 * subclassing (CGLIB) to create configuration proxies. It is not intended
 * for inheritance by developers.
 */
@Configuration
@SpringBootApplication(scanBasePackages = {
    "org.jala.university.application",
    "org.jala.university.domain",
    "org.jala.university.infrastructure",
    "org.jala.university.presentation"
})
@EntityScan(basePackages = "org.jala.university.domain.entity") // AGREGADO
public class MainApplication extends Application {

    private ConfigurableApplicationContext applicationContext;
    private SceneSwitcher sceneSwitcher;
    private CreditCardApplicationDAO creditCardApplicationDAO;

    public MainApplication() {
        // Default constructor for Spring Boot
    }

    // Spring will use this constructor for dependency injection
    public MainApplication(SceneSwitcher sceneSwitcher,
                           CreditCardApplicationDAO creditCardApplicationDAO) {
        this.sceneSwitcher = sceneSwitcher;
        this.creditCardApplicationDAO = creditCardApplicationDAO;
    }

    /**
     * Initializes the Spring context before launching the JavaFX application.
     * <p>
     * This method is part of the JavaFX lifecycle and should not be overridden.
     * It is kept non-final to maintain compatibility with Spring Boot's proxy mechanism.
     */
    @Override
    public void init() {
        String[] args = getParameters().getRaw().toArray(new String[0]);
        this.applicationContext = SpringApplication.run(MainApplication.class, args);
        // Retrieve SceneSwitcher and CreditCardApplicationDAO from the context if not injected
        if (this.sceneSwitcher == null) {
            this.sceneSwitcher = applicationContext.getBean(SceneSwitcher.class);
        }
        if (this.creditCardApplicationDAO == null) {
            this.creditCardApplicationDAO = applicationContext.getBean(CreditCardApplicationDAO.class);
        }
    }

    /**
     * The main entry point for all JavaFX applications.
     * The start method is called after the init method has returned,
     * and after the system is ready for the application to begin running.
     * <p>
     * This method is part of the JavaFX lifecycle and should not be overridden.
     * It is kept non-final to maintain compatibility with Spring Boot's proxy mechanism.
     *
     * @param primaryStage the primary stage for this application, onto which
     *                     the application scene can be set.
     *                     Applications may create other stages, if needed, but they will not be
     *                     the primary stage.
     * @throws Exception if something goes wrong
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        primaryStage.setTitle("Bank System - Credit Card Module");
        // Initial scene switch to the login view
        sceneSwitcher.switchScene(primaryStage, "/login-view.fxml", "Login");
        primaryStage.show();
    }

    /**
     * This method is called when the application should stop, and provides a
     * convenient place to prepare for application exit and destroy any
     * resources that were allocated.
     * <p>
     * This method is part of the JavaFX lifecycle and should not be overridden.
     * It is kept non-final to maintain compatibility with Spring Boot's proxy mechanism.
     */
    @Override
    public void stop() {
        this.applicationContext.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
