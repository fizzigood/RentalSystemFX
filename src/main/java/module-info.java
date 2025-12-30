module com.baummann.rentalsystemfx {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires com.almasb.fxgl.all;
    requires javafx.graphics;

    opens com.baummann.rentalsystemfx to javafx.fxml;
    exports com.baummann.rentalsystemfx;
    exports com.baummann.rentalsystemfx.service;
    opens com.baummann.rentalsystemfx.service to javafx.fxml;
    exports com.baummann.rentalsystemfx.service.pricing;
    opens com.baummann.rentalsystemfx.service.pricing to javafx.fxml;
    exports com.baummann.rentalsystemfx.controller;
    opens com.baummann.rentalsystemfx.controller to javafx.fxml;
    exports com.baummann.rentalsystemfx.model;
    opens com.baummann.rentalsystemfx.model to javafx.fxml;
}