module org.jala.university {
    // Dependencias requeridas de JavaFX
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    // Dependencias requeridas de Java
    requires java.sql;
    requires java.logging;

    // Abrir paquetes de presentación a JavaFX para reflection (FXML)
    opens org.jala.university.presentation.controller to javafx.fxml;

    // Exportar paquetes que necesiten ser accesibles desde otros módulos
    exports org.jala.university;
    exports org.jala.university.presentation.controller;
    exports org.jala.university.domain.model;
    exports org.jala.university.domain.repository;
    exports org.jala.university.domain.service;
    exports org.jala.university.application.dto;
    exports org.jala.university.application.service;
    exports org.jala.university.infrastructure.config;
    exports org.jala.university.infrastructure.repository;
}