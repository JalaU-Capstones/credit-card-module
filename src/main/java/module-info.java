module org.example.hu5defult {
    requires javafx.controls;
    requires javafx.fxml;

    opens solicitudtarjeta.ui to javafx.fxml;
    opens solicitudtarjeta.ui.controller to javafx.fxml;

    exports solicitudtarjeta.ui;
}
