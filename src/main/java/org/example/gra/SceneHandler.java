package org.example.gra;

import enums.Resolutions;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class SceneHandler {
    Stage stage;
    private static volatile SceneHandler instance = null;

    private static final boolean START_AT_BOSS = false;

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

    private void stopCurrentMusic(){
        if (stage.getScene() instanceof GameScene oldGame)
            oldGame.getSoundManager().stopPlaying();
    }

    public void changeToPlay(){
        changeToPlay(false);
    }

    public void changeToPlay(boolean load){
        stopCurrentMusic();
        StackPane root = new StackPane();
        GameScene playScene = new GameScene(root, Resolutions.Height.getValue(),Resolutions.Width.getValue(),this);
        playScene.setUpGame();
        if (load)
            Save.SaveManager.load(playScene);
        else if (START_AT_BOSS)
            playScene.startAtBossEntrance();
        stage.setScene(playScene);
        stage.sizeToScene();
        playScene.startGame();
    }

    public void changeToEnd(){
        stopCurrentMusic();
        EndScene end = new EndScene(new StackPane(), Resolutions.Height.getValue(), Resolutions.Width.getValue(), this);
        stage.setScene(end);
        stage.sizeToScene();
    }

    public void changeToMainMenu(){
        stopCurrentMusic();
        StackPane title = new StackPane();
        TitleScene titleScene = new TitleScene(title, Resolutions.Height.getValue(),Resolutions.Width.getValue(),this);
        stage.setScene(titleScene);
        stage.sizeToScene();
        titleScene.startTitle();
    }
}
