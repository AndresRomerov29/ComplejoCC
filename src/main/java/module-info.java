module com.complejocc.complejocc {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.complejocc to javafx.fxml;
    opens com.complejocc.controller to javafx.fxml;
    opens com.complejocc.model to javafx.base, javafx.fxml;

    exports com.complejocc;
    exports com.complejocc.controller;
    exports com.complejocc.model;
}