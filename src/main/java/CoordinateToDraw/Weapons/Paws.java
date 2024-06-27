package CoordinateToDraw.Weapons;

import CoordinateToDraw.Entities.Moving.Monsters.Monster;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

public class Paws extends Weapon{
    public Paws(Monster entity, GameScene scene) {
        super(entity, scene,0,"paws",2);
    }

    @Override
    protected void getImages() {
        imageInInventory = setupPNG("Weapons/PawInv");
        actImage = setupPNG("Blank");
    }

    @Override
    protected void setDirection() {
        colisionRectange = new Rectangle(0, 0,
               0, 0);
    }
}
