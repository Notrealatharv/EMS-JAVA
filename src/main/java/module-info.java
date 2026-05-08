module com.ems {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires com.google.gson;
    requires itextpdf;
    requires org.apache.poi.poi;
    requires org.apache.poi.ooxml;

    opens com.ems to javafx.graphics;
    opens com.ems.model to com.google.gson;
    opens com.ems.view to javafx.fxml;

    exports com.ems;
    exports com.ems.model;
    exports com.ems.view;
    exports com.ems.service;
    exports com.ems.utils;
}
