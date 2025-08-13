package com.example.githubinspectorbackend.client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {
    @Override public void start(Stage stage) throws Exception {
        stage.setTitle("GitHub Inspector");
        stage.setScene(new Scene(FXMLLoader.load(getClass().getResource("/main.fxml")), 760, 460));
        stage.show();
    }
    public static void main(String[] args) { launch(args); }
}