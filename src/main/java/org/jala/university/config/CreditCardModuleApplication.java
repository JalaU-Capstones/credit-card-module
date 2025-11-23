package org.jala.university.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {"org.jala.university", "org.jala.university.application"})
public class CreditCardModuleApplication {
    public static void main(String[] args) {
        SpringApplication.run(CreditCardModuleApplication.class, args);
    }
}
