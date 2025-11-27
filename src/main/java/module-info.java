module com.jam {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.mockito;
    // requires org.junit.jupiter.api;
    requires com.fasterxml.jackson.databind;
    requires javafx.graphics;

    opens com.jam to javafx.fxml;
    exports com.jam;
}
