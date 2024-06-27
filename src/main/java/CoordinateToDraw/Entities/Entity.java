package CoordinateToDraw.Entities;

import CoordinateToDraw.Coordinate;
import CoordinateToDraw.Entities.Projectives.Projectives;
import CoordinateToDraw.Weapons.Weapon;
import enums.DirectionEnum;
import enums.Resolutions;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

import java.util.ArrayList;

public abstract class Entity  extends Coordinate {
    protected int speed;
    protected Image up , down , left, right, stay_left , stay_right, stay_down, stay_up;
    protected Image actualImage;
    protected boolean staying = true;
    protected DirectionEnum direction = DirectionEnum.DOWN;
    protected boolean colision = false,collisionWithEntities = true;

    public Entity(GameScene scene,int TileX, int TileY, Rectangle colision, int speed){
        super(TileX,TileY,scene,colision);
        this.speed = speed;
        getImages();
    }

    public abstract void getImages();

    public void draw(GraphicsContext g) {
        int ScreenX = worldX - scene.getScreenX();
        int ScreenY = worldY - scene.getScreenY();

        if (worldX >= scene.getScreenX() - res &&
                worldX <= scene.getScreenX() + Resolutions.Width.getValue() &&
                worldY>= scene.getScreenY() - res&&
                worldY <= scene.getScreenY() + Resolutions.Height.getValue()) {
            toDraw(g, ScreenX, ScreenY);
        }
    }
    protected abstract void toDraw(GraphicsContext g, int ScreenX, int ScreenY);

    protected void setDirection(){
        if(staying ) {
            actualImage = switch (direction) {
                case DirectionEnum.DOWN -> stay_down;
                case DirectionEnum.UP -> stay_up;
                case DirectionEnum.LEFT -> stay_left;
                case DirectionEnum.RIGHT -> stay_right;
            };
        }
        else{
            actualImage = switch (direction) {
                case DirectionEnum.DOWN -> down;
                case DirectionEnum.UP -> up;
                case DirectionEnum.LEFT -> left;
                case DirectionEnum.RIGHT -> right;
            };
        }
    }

    public void setColision(boolean colision) {
        this.colision |= colision;
    }
    public int getSpeed() {
        return speed;
    }
    public void setSpeed(int speed){
        this.speed += speed;
    }
    public DirectionEnum getDirection() {
        return direction;
    }
    public boolean isColisionWithEntities() {
        return collisionWithEntities;
    }
}
