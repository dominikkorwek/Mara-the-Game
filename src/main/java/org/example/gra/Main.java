package org.example.gra;

import enums.Resolutions;
import javafx.application.Application;

import javafx.scene.layout.StackPane;
import javafx.stage.Stage;



public class Main extends Application {

    @Override
    public void start(Stage s)
    {
        SceneHandler sc = SceneHandler.getInstance();
    }

    public static void main(String[] args) {
        launch();
    }

}