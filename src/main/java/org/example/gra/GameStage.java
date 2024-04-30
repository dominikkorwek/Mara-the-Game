package org.example.gra;

import javafx.application.Platform;
import javafx.stage.Stage;

public class GameStage extends Stage {


    public GameStage(double Height, double Width){
        this.setHeight(Height);
        this.setWidth(Width);

        this.setTitle("game");
        this.setResizable(false);
        this.setOnCloseRequest(event -> {
            Platform.exit();
            System.exit(0);
        });
    }


}
