package KeyEventHandlers;

import enums.GameStates;
import javafx.event.EventHandler;
import javafx.scene.input.KeyEvent;
import org.example.gra.GameScene;

public class KeyHandler implements EventHandler<KeyEvent> {
    GameScene scene;

    public KeyHandler(GameScene scene) {
        this.scene = scene;
    }

    @Override
    public void handle(KeyEvent e) {
        switch (scene.gameState){
            case PAUSESTATE -> PauseHandle(e);
            case INVENTORYSTATE -> InventoryHandle(e);
            case PLAYSTATE -> PlayHandle(e);
            case DIALOGUESTATE -> DialogueState(e);
            case DEATHSTATE -> DeathHandle(e);
            case MERCHANTSTATE -> MerchantHandle(e);
        }
    }

    private void MerchantHandle(KeyEvent e) {
        switch (e.getCode()){
            case ESCAPE -> scene.gameState = GameStates.PLAYSTATE;
            case E -> scene.getUi().pickOption();
        }
    }

    private void PauseHandle(KeyEvent e){
        switch (e.getCode()){
            case ESCAPE -> scene.getUi().closePause();
            case E -> scene.getUi().pickOption();
        }
    }

    private void InventoryHandle(KeyEvent e){
        switch (e.getCode()){
            case ESCAPE ->  scene.gameState = GameStates.PLAYSTATE;
            case E -> scene.getUi().pickOption();
        }
    }
    private void PlayHandle(KeyEvent e){
        switch (e.getCode()){
            case ESCAPE -> scene.getUi().openPause();
            case E -> scene.gameState = GameStates.INVENTORYSTATE;
            case F -> scene.getUi().startDialogue();
            case SPACE -> scene.getPlayer().setAttacking(true);
            case Q -> scene.getPlayer().shootFireBall();
        }
    }
    private void DialogueState(KeyEvent e){
        switch (e.getCode()){
            case E -> scene.getUi().nextDialogue();
        }
    }

    private void DeathHandle(KeyEvent e){
        switch (e.getCode()){
            case E -> scene.getUi().pickOption();
        }
    }
}
