module com.tarjetacredito {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.tarjetacredito.presentation to javafx.fxml;
    opens com.tarjetacredito.presentation.controllers to javafx.fxml;
    opens com.tarjetacredito.presentation.viewmodels to javafx.base;

    exports com.tarjetacredito.presentation;
    exports com.tarjetacredito.presentation.controllers;
}