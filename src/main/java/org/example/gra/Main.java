package org.example.gra;

import enums.Resolutions;
import javafx.application.Application;

import javafx.scene.layout.StackPane;
import javafx.stage.Stage;



public class Main extends Application {
    Stage stage;
    StackPane root;
    StackPane title;
    TitleScene titleScene;
    GameScene playScene;

    @Override
    public void start(Stage s)
    {
        root = new StackPane();
        title = new StackPane();

        stage = new GameStage(Resolutions.Height.getValue(), Resolutions.Width.getValue());
        playScene = new GameScene(root, Resolutions.Height.getValue(),Resolutions.Width.getValue(),this);
        titleScene = new TitleScene(title, Resolutions.Height.getValue(),Resolutions.Width.getValue(),this);

        changeToPlay();
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }

    public void changeToPlay(){
        stage.setScene(playScene);
        playScene.setUpGame();
        playScene.startGame();
    }
    public void changeToMainMenu(){
        stage.setScene(titleScene);
        titleScene.startTitle();
    }
}