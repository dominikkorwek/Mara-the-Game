package CoordinateToDraw.Weapons;

import CoordinateToDraw.Entities.Moving.Monsters.Monster;
import enums.Resolutions;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

public class Sword extends Weapon {
    public Sword(Monster entity, GameScene scene) {
        super(entity, scene,1,"Sword",20);
    }

    public void getImages() {
        up = setupPNG("Weapons/SwordUp");
        down = setupPNG("Weapons/SwordDown");
        left = setupPNG("Weapons/SwordLeft");
        right = setupPNG("Weapons/SwordRight");
        imageInInventory = setupPNG("objects/SwordInv");
    }

    @Override
    protected void setDirection() {
        int tileSize = Resolutions.TileSize.getValue();

        switch (entity.getDirection()){
            case LEFT -> {
                colisionRectange = new Rectangle(0, (double) tileSize / 4,
                        tileSize, (double) tileSize / 2);
                worldX = (int) (entity.getWorldX() - tileSize/1.12);
                worldY = (int) (entity.getWorldY() + tileSize/4.8);
                actImage = left;
            }
            case RIGHT -> {
                colisionRectange = new Rectangle(0, (double) tileSize / 4,
                        tileSize, (double) tileSize / 2);
                worldX = (int) (entity.getWorldX() + tileSize/1.12);
                worldY = (int) (entity.getWorldY() + tileSize/4.8);
                actImage = right;
            }
            case UP -> {
                colisionRectange = new Rectangle((double) tileSize / 4, 0,
                        (double)  tileSize / 2, tileSize);
                worldX = entity.getWorldX();
                worldY = (int) (entity.getWorldY() - tileSize/1.71);
                actImage = up;
            }
            case DOWN -> {
                colisionRectange = new Rectangle((double) tileSize / 4,  0,
                        (double)  tileSize / 2, tileSize);
                worldX = entity.getWorldX();
                worldY = entity.getWorldY() + tileSize;
                actImage = down;
            }
        }
    }
}
