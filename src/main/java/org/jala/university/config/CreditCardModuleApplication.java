package org.jala.university.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories; // Importar

@SpringBootApplication
@ComponentScan(basePackages = {
    "org.jala.university",
    "org.jala.university.application",
    "org.jala.university.application.service",
    "org.jala.university.domain",
    "org.jala.university.infrastructure.persistance" // Asegurarse de escanear también la capa de infraestructura
})
@EnableJpaRepositories(basePackages = "org.jala.university.infrastructure.persistance") // Habilitar repositorios JPA
public class CreditCardModuleApplication {
    public static void main(String[] args) {
        SpringApplication.run(CreditCardModuleApplication.class, args);
    }
}
