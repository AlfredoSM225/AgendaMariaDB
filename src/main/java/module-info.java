module com.agenda {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.agenda to javafx.fxml;
    opens com.agenda.model to javafx.base;

    exports com.agenda;
    exports com.agenda.model;
    exports com.agenda.dao;
}