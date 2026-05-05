module com.mycompany.aapolo {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.base;
    requires java.sql;
    opens com.mycompany.farma to javafx.fxml;
    exports com.mycompany.farma;
    opens Clases to javax.fxml, javafx.base;
    exports Clases;
}