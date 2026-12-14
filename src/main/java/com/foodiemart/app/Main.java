package com.foodiemart.app;

import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage stage) {
        Navigator.mulai(stage);
        Navigator.buka("login");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
