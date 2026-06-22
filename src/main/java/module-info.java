module com.example.gprod {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.base;
    requires de.jensd.fx.glyphs.fontawesome;
    requires java.sql;
    requires mysql.connector.j;

    opens com.example.gprod to javafx.fxml;
    opens com.example.gprod.controllers to javafx.fxml;
    opens com.example.gprod.controllers.admin to javafx.fxml;
    opens com.example.gprod.controllers.Client to javafx.fxml;
    opens com.example.gprod.Models to javafx.fxml, javafx.base;
    opens com.example.gprod.dao to javafx.fxml;
    opens com.example.gprod.database to javafx.fxml;

    exports com.example.gprod;
}