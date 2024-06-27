package CoordinateToDraw.Entities.Moving.NPC;

import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;



public class NPC_druid extends NPC {


    public NPC_druid(GameScene scene, int TileX, int TileY) {
        super(scene,TileX,TileY, new Rectangle(0,res/2.4, res, res-20),1);
        Rectangle r = getColisionRectange();
        interactionRectangle = new Rectangle(r.getX() - res/4.0,r.getY() - res/4.0,
                r.getWidth() + res/2.0,r.getHeight() + res/2.0);
    }
    @Override
    protected void setDialogue(){
        dialogues.add("Welcome lil creature./nYou remind me of my beloved purring companion");
        dialogues.add("She's dead actually./nShe had some nice popcorn smelling paws");
        dialogues.add("Well, time to commit some war crimes...");
    }

    @Override
    public void update() {
        super.update();
        if (prevClose == Double.MAX_VALUE)
            move();
    }

    protected void inArea() {
        scene.setDialogue(dialogues);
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
