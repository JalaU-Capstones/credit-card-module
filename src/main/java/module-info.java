module org.eia.university {
    // Dependencias requeridas de JavaFX
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    // Dependencias requeridas de Java
    requires java.sql;
    requires java.logging;

    // Abrir paquetes de presentación a JavaFX para reflection (FXML)
    opens org.eia.university.presentation.controller to javafx.fxml;

    // Exportar paquetes que necesiten ser accesibles desde otros módulos
    exports org.eia.university;
    exports org.eia.university.presentation.controller;
    exports org.eia.university.domain.model;
    exports org.eia.university.domain.repository;
    exports org.eia.university.domain.service;
    exports org.eia.university.application.dto;
    exports org.eia.university.application.service;
    exports org.eia.university.infrastructure.config;
    exports org.eia.university.infrastructure.repository;
}