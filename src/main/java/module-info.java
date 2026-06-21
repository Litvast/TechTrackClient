module user.litvast.techtrackclient {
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
    requires java.net.http;
    requires static lombok;
    requires com.fasterxml.jackson.databind;
    requires org.kordamp.ikonli.bytedance;
    requires java.sql;
    requires com.fasterxml.jackson.core;
    requires com.fasterxml.jackson.datatype.jsr310;
    requires org.mapstruct;

    opens user.litvast.techtrackclient to javafx.fxml;
    exports user.litvast.techtrackclient;
    exports user.litvast.techtrackclient.controller;
    opens user.litvast.techtrackclient.controller to javafx.fxml;
    opens user.litvast.techtrackclient.model to javafx.base;
    opens user.litvast.techtrackclient.model.equipment to javafx.base;
    opens user.litvast.techtrackclient.model.dto to javafx.base;
    opens user.litvast.techtrackclient.model.equipment.computer to javafx.base;

    exports user.litvast.techtrackclient.model to
            com.fasterxml.jackson.databind,
            com.fasterxml.jackson.core;
    exports user.litvast.techtrackclient.model.error to
            com.fasterxml.jackson.databind,
            com.fasterxml.jackson.core;
    exports user.litvast.techtrackclient.model.equipment to
            com.fasterxml.jackson.databind,
            com.fasterxml.jackson.core;
    exports user.litvast.techtrackclient.model.equipment.computer to
            com.fasterxml.jackson.databind,
            com.fasterxml.jackson.core;
    exports user.litvast.techtrackclient.model.dto to
            com.fasterxml.jackson.core,
            com.fasterxml.jackson.databind;
    exports user.litvast.techtrackclient.model.dto.mapping to org.mapstruct;
}