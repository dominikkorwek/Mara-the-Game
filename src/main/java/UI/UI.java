package UI;

import CoordinateToDraw.Entities.InventoryHandling;
import KeyEventHandlers.KeyMovingHandler;
import enums.GameStates;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import org.example.gra.GameScene;

import java.util.ArrayList;

public class UI {
    private final GameScene scene;
    private final GraphicsContext g;
    private final DrawDialogues drawDial;
    private final DrawHUD drawHUD;
    private final DrawPlayerEq drawinv;
    private final DeathState drawDeath;
    private final PauseState pauseState;
    private DrawMerchant merchant;
    private final KeyMovingHandler moving;
    private Draw curUsed;

    public UI(GameScene scene,GraphicsContext g,KeyMovingHandler moving) {
        this.scene = scene;
        this.g = g;
        this.moving = moving;

        drawDial = new DrawDialogues(g);
        drawHUD = new DrawHUD(scene,g);
        drawinv = new DrawPlayerEq(g,scene);
        drawDeath = new DeathState(g);
        pauseState = new PauseState(g, scene);
        merchant = new DrawMerchant(g,scene);
    }

    public void update(){
        curUsed = switch (scene.gameState){
            case DIALOGUESTATE -> drawDial;
            case INVENTORYSTATE -> drawinv;
            case PLAYSTATE -> drawHUD;
            case DEATHSTATE -> drawDeath;
            case PAUSESTATE ->pauseState;
            case MERCHANTSTATE -> merchant;
            case CUTSCENESTATE -> drawHUD;
        };

        if (scene.gameState == GameStates.PLAYSTATE) {
            drawDial.clear();
            merchant.clear();
        }

        if (curUsed instanceof PickOption)
            ((PickOption) curUsed).update(moving.getMoveVector());
    }

    public void draw(){
        g.setFill(Color.WHITE);
        curUsed.draw();
    }

    public void setDialogue(ArrayList<String> dialogue, String speaker, Image portrait) {
        if(drawDial.setDialogues(dialogue, speaker, portrait))
            scene.gameState = GameStates.DIALOGUESTATE;
    }

    public void nextDialogue(){
       if(drawDial.nextDialog())
           return;
       if (merchant.isableToLoad()) {
           scene.gameState = GameStates.MERCHANTSTATE;
           return;
       }

        scene.gameState = GameStates.PLAYSTATE;
        Runnable after = scene.takeAfterDialogue();
        if (after != null)
            after.run();
    }

    public void  startDialogue(){
        drawDial.startDialogue();
    }

    public void openPause(){
        pauseState.reset();
        scene.gameState = GameStates.PAUSESTATE;
    }

    public void closePause(){
        if (!pauseState.back())
            scene.gameState = GameStates.PLAYSTATE;
    }

    public void pickOption(){
        ( (PickOption) curUsed).use();
    }

    public void setBuying(InventoryHandling ent){
        merchant.setEntity(ent);
    }
}