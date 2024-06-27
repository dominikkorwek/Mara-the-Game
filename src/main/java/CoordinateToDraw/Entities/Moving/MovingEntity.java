package CoordinateToDraw.Entities.Moving;

import CoordinateToDraw.Entities.Entity;
import enums.DirectionEnum;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

public abstract class MovingEntity extends Entity {
    private int interval = 0;

    public MovingEntity(GameScene scene, int TileX, int TileY, Rectangle colision, int speed) {
        super(scene, TileX, TileY, colision, speed);
    }

    protected void action() {
        if (random.nextInt(100) < 40) {
            return;
        }
        if (random.nextInt(100) < 50) {
            staying = true;
            return;
        }
        staying = false;
        direction = DirectionEnum.values()[random.nextInt(DirectionEnum.values().length)];
    }

    protected void move() {
        int MAXinterval = 40;
        if (interval++ > MAXinterval) {
            action();
            interval = 0;
        }

        if (staying)
            return;

        int prefWorldX = worldX, prefWorldY = worldY;

        switch (direction) {
            case DirectionEnum.DOWN -> worldY += speed;
            case DirectionEnum.UP -> worldY -= speed;
            case DirectionEnum.LEFT -> worldX -= speed;
            case DirectionEnum.RIGHT -> worldX += speed;
        }

        scene.checkTileCollision(this);
        scene.checkEntityCollision(this);

        if (colision) {
            staying = true;
            worldX = prefWorldX;
            worldY = prefWorldY;
            colision = false;
        }
    }
}