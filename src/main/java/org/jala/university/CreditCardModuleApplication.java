package org.jala.university;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ComponentScan; // Importar ComponentScan

/**
 * Entry point for the Credit Card Module application.
 * <p>
 * This class is not a utility class — it serves as the Spring Boot configuration root.
 * A public constructor is explicitly required for Spring Boot's CGLIB proxy generation.
 */
@SpringBootApplication
@Configuration
@ComponentScan(basePackages = "org.jala.university") // Escanear explícitamente el paquete base
@SuppressWarnings("checkstyle:FinalClass") // Keep existing suppression
public class CreditCardModuleApplication {

    /**
     * Public no-args constructor required by Spring Boot for proxy creation.
     */
    public CreditCardModuleApplication() {
        // Required by Spring Boot
    }

    public static void main(String[] args) {
        SpringApplication.run(CreditCardModuleApplication.class, args);
    }
}
