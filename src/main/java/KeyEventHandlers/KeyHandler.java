package KeyEventHandlers;

import enums.GameStates;
import javafx.event.EventHandler;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import org.example.gra.GameScene;

import java.util.Map;

public class KeyHandler implements EventHandler<KeyEvent> {
    GameScene scene;
    GameStates prevState;


    public KeyHandler(GameScene scene) {
        this.scene = scene;
        prevState = GameStates.PLAYSTATE;
    }

    @Override
    public void handle(KeyEvent e) {
        if (scene.gameState == GameStates.DIALOGUESTATE){
            if(e.getCode() == KeyCode.ESCAPE){
                prevState = GameStates.DIALOGUESTATE;
                scene.gameState = GameStates.PAUSESTATE;
            }
            if(e.getCode() == KeyCode.E){
                scene.gameState = GameStates.PLAYSTATE;
            }
        }
        else if (scene.gameState == GameStates.PLAYSTATE) {
            if(e.getCode() == KeyCode.ESCAPE) {
                prevState = GameStates.PLAYSTATE;
                scene.gameState = GameStates.PAUSESTATE;
            }

        }
        else if (scene.gameState == GameStates.PAUSESTATE) {
            if(e.getCode() == KeyCode.ESCAPE){
                scene.gameState = prevState;
        }
    }
    }
}
