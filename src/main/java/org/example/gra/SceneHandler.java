package org.example.gra;

import enums.Resolutions;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class SceneHandler {
    Stage stage;
    private static volatile SceneHandler instance = null;


    private SceneHandler()
    {
        stage = new GameStage(Resolutions.Height.getValue(), Resolutions.Width.getValue());

        changeToMainMenu();
        stage.show();
    }

    public static SceneHandler getInstance(){
        if (instance == null)
            instance = new SceneHandler();
        return instance;
    }


    public void changeToPlay(){
        StackPane root = new StackPane();
        GameScene playScene = new GameScene(root, Resolutions.Height.getValue(),Resolutions.Width.getValue(),this);
        playScene.setUpGame();
        stage.setScene(playScene);
        playScene.startGame();
    }
    public void changeToMainMenu(){
        StackPane title = new StackPane();
        TitleScene titleScene = new TitleScene(title, Resolutions.Height.getValue(),Resolutions.Width.getValue(),this);
        stage.setScene(titleScene);
        titleScene.startTitle();
    }
}
