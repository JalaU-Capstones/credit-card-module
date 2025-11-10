module org.jala.university {
    requires javafx.controls;
    requires javafx.fxml;

    opens org.jala.university.presentation to javafx.fxml;
    opens org.jala.university.presentation.controllers to javafx.fxml;
    opens org.jala.university.presentation.viewmodels to javafx.base;

    exports org.jala.university.presentation;
    exports org.jala.university.presentation.controllers;
}