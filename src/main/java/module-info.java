module org.example.hu5default {
    // JavaFX Modules
    requires javafx.controls;
    requires javafx.fxml;

    // Jakarta EE & Persistence Modules
    requires jakarta.persistence;
    requires jakarta.transaction;
    requires jakarta.cdi;
    requires org.hibernate.orm.core;

    // Spring Framework Modules
    requires spring.boot;
    requires spring.boot.autoconfigure;
    requires spring.context;
    requires spring.beans;
    requires spring.core;
    requires spring.data.commons;
    requires spring.tx;
    requires spring.aop;

    // Utility Modules
    requires static lombok;
    requires org.slf4j;
    requires commons.module;

    // --- Module Configuration for Frameworks ---

    // Open presentation layer to JavaFX and Spring.
    // javafx.fxml needs to reflectively access controllers and their fields (@FXML).
    // spring.beans needs to manage controllers as Spring beans.
    opens org.jala.university.presentation to javafx.fxml, spring.core; // Corrected line
    opens org.jala.university.presentation.controller to javafx.fxml, spring.beans, spring.core;

    // Open application and infrastructure layers to Spring for dependency injection.
    // Spring needs to reflectively access constructors and fields of beans (@Component, @Service, etc.).
    opens org.jala.university to spring.core;
    opens org.jala.university.config to spring.core, spring.context;
    opens org.jala.university.application to spring.core, spring.beans, spring.context; // Added for SessionManager
    opens org.jala.university.application.service to spring.core, spring.beans, spring.context;
    opens org.jala.university.application.mapper to spring.beans;
    opens org.jala.university.infrastructure.persistence.dao to spring.beans, spring.context, spring.core;

    // FIX: The 'storage' sub-package was not opened. 'opens' is not recursive.
    // This grants Spring reflective access to LocalDocumentStorage.
    opens org.jala.university.infrastructure.persistence.storage to spring.beans, spring.context, spring.core;
    // Removed incorrect opens statement: opens org.jala.university.infrastructure.storage to spring.beans, spring.context, spring.core;
    // Removed incorrect opens statement: opens org.jala.university.infrastructure.notification to spring.beans, spring.context, spring.core;


    // Open domain entities to Hibernate for reflection-based persistence mapping.
    opens org.jala.university.domain.entity to org.hibernate.orm.core;


    // --- Public API of this Module ---

    // Export packages to make their public types available for compile-time usage by other modules.
    exports org.jala.university;
    exports org.jala.university.presentation;
    exports org.jala.university.application.dto;
    exports org.jala.university.domain.entity;
    exports org.jala.university.application.service;
    exports org.jala.university.domain.repository;
    exports org.jala.university.config;
    exports org.jala.university.presentation.util;
    exports org.jala.university.presentation.state;
    exports org.jala.university.infrastructure.persistence.dao; // Added this line
    exports org.jala.university.application.mapper;
    exports org.jala.university.application.validation;
    exports org.jala.university.domain.enums;
    opens org.jala.university.domain.enums to org.hibernate.orm.core;
    opens org.jala.university.domain.repository to spring.beans, spring.context, spring.core;
}
