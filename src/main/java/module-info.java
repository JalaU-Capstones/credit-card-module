module org.example.hu5default {
    requires javafx.controls;
    requires javafx.fxml;
    requires jakarta.persistence;
    requires jakarta.transaction;
    requires jakarta.cdi;
    requires static lombok;
    requires spring.data.commons;
    requires spring.context;
    requires commons.module;
    requires org.hibernate.orm.core;
    requires org.slf4j;

    opens org.jala.university.presentation to javafx.fxml;
    opens org.jala.university.presentation.controller to javafx.fxml;
    opens org.jala.university.domain.entity to org.hibernate.orm.core;

    exports org.jala.university.presentation;
    exports org.jala.university.application.dto;
    exports org.jala.university.domain.entity;
    exports org.jala.university.application.service;
    exports org.jala.university.domain.repository;
}
