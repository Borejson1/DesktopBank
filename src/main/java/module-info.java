module com.desktopbankapp.desktopbank {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.desktopbankapp.desktopbank to javafx.fxml;
    exports com.desktopbankapp.desktopbank;
}