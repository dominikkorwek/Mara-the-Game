package CoordinateToDraw.Entities.NPC;

import CoordinateToDraw.Entities.Entity;
import CoordinateToDraw.Entities.Player;
import enums.GameStates;
import enums.Resolutions;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;


public class NPC_druid extends Entity {

    public NPC_druid(GameScene scene, int TileX, int TileY) {
        super(true,scene,TileX,TileY);

        setDialogue();
    }
    private void setDialogue(){
        dialogues.add("Welcome lil creature./nYou remind me of my beloved purring companion");
        dialogues.add("She's dead actually./nShe had some nice popcorn smelling paws");
        dialogues.add("Well, time to commit some war crimes...");
    }
    @Override
    protected void speak(){
        super.speak();
        if(dialogueIndex == dialogues.size())
            dialogueIndex = 0;

        scene.setDialogue(dialogues.get(dialogueIndex++));

        assert actualImage != null;
    }

    @Override
    public void setValues(){
        this.speed = 2;
        entityColision = new Rectangle(0,20, Resolutions.TileSize.getValue(), Resolutions.TileSize.getValue()-20);
    }

    @Override
    public void handleEntityInteraction(Entity entity) {
        if(entity instanceof Player){

            scene.gameState = GameStates.DIALOGUESTATE;
            speak();
        }
    }

    @Override
    public void getImages() {
        up = setupGIF("NPC/oldman_up");
        down = setupGIF("NPC/oldman_down");
        left = setupGIF("NPC/oldman_left");
        right = setupGIF("NPC/oldman_right");
        stay_down = setupPNG("NPC/oldman_down");
        stay_up = setupPNG("NPC/oldman_up");
        stay_left = setupPNG("NPC/oldman_left");
        stay_right = setupPNG("NPC/oldman_right");
    }


}
