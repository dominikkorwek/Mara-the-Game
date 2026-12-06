package CoordinateToDraw.Weapons;

import CoordinateToDraw.Entities.Moving.Monsters.Monster;
import enums.Resolutions;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

public class Axe extends Weapon{
    public Axe(Monster entity, GameScene scene) {
        super(entity, scene, 3, "AXE", 26);
    }

    @Override
    protected void getImages() {
        up = setupPNG("Weapons/AxeUp");
        down = setupPNG("Weapons/AxeDown");
        left = setupPNG("Weapons/AxeLeft");
        right = setupPNG("Weapons/AxeRight");
        imageInInventory = setupPNG("objects/axe");
    }

    @Override
    protected void setDirection() {
        int tileSize = Resolutions.TileSize.getValue();

        switch (entity.getDirection()){
            case LEFT -> {
                colisionRectange = new Rectangle(res * 0.0625, 0,
                        tileSize * 0.475, (double) tileSize * 0.875);
                worldX = (int) (entity.getWorldX() - tileSize/1.12);
                worldY = (int) (entity.getWorldY() + tileSize/4.8);
                actImage = left;
            }
            case RIGHT -> {
                colisionRectange = new Rectangle(res * 0.5625, 0,
                        tileSize * 0.475, (double) tileSize * 0.875);
                worldX = (int) (entity.getWorldX() + tileSize/1.12);
                worldY = (int) (entity.getWorldY() + tileSize/4.8);
                actImage = right;
            }
            case UP -> {
                colisionRectange = new Rectangle((double) res/8,0,
                        (double)  res*0.81, res*0.81);
                worldX = entity.getWorldX();
                worldY = (int) (entity.getWorldY() - res/2);
                actImage = up;
            }
            case DOWN -> {
                colisionRectange = new Rectangle((double) res * 0/9375,  res * 0.1875,
                        (double)  res*0.81, res*0.81);
                worldX = entity.getWorldX();
                worldY = (int) (entity.getWorldY() + res*0.9);
                actImage = down;
            }
        }
    }
}
