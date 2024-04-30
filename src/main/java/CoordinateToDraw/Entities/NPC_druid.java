package CoordinateToDraw.Entities;

import enums.GameStates;
import enums.Resolutions;
import javafx.scene.image.Image;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

import java.util.Objects;

public class NPC_druid extends Entity{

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
        up = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/NPC/oldman_up.gif")));
        down = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/NPC/oldman_down.gif")));
        left = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/NPC/oldman_left.gif")));
        right = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/NPC/oldman_right.gif")));
        stay_down = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/NPC/oldman_down.png")));
        stay_up = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/NPC/oldman_up.png")));
        stay_left = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/NPC/oldman_left.png")));
        stay_right = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/NPC/oldman_right.png")));

    }


}
