package KeyEventHandlers;

import enums.GameStates;
import javafx.event.EventHandler;

import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import org.example.gra.GameScene;

public class MouseHandler implements EventHandler<MouseEvent> {

    GameScene scene;
    GameStates prevState;


    public MouseHandler(GameScene scene) {
        this.scene = scene;
        prevState = GameStates.PLAYSTATE;
    }

    @Override
    public void handle(MouseEvent e) {
        if (scene.gameState == GameStates.DIALOGUESTATE){

        }
        else if (scene.gameState == GameStates.PLAYSTATE) {
            if (e.getButton() == MouseButton.PRIMARY) {
                scene.getPlayer().setAttacking(true);
            }
        }
        else if (scene.gameState == GameStates.PAUSESTATE) {

        }
    }
}
