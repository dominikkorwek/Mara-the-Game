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
        dialogues.add("Mara! There you are, little one.\nThe forest has been restless lately.");
        dialogues.add("Slimes are crawling out between the trees.\nSwing with SPACE, or cast a fireball with Q.");
        dialogues.add("Fire drinks your mana, so use it wisely.\nIt comes back if you give it a moment.");
        dialogues.add("A merchant keeps shop around here.\nBring coins. Off you go, brave paws!");
        dialogues.add("And that dark stairway on the southern shore...\nSomething down there holds a key.");
    }

    @Override
    public void update() {
        super.update();
        if (prevClose == Double.MAX_VALUE)
            move();
    }

    protected void inArea() {
        scene.setDialogue(dialogues, "DRUID", stay_down);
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
