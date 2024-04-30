package CoordinateToDraw.Entities;

import enums.DirectionEnum;
import enums.Resolutions;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

public class Weapon{
    protected Entity entity;
    protected int x,y, width, height;
    protected Rectangle weaponColision;

    public Weapon(Entity entity) {
        this.entity = entity;
    }

    @Override
    public void getImages() {
        up;
        down;
        left;
        right;
    }

    @Override
    public void setValues() {

    }

    @Override
    public void handleEntityInteraction(Entity entity) {

    }

     @Override
     public void setDirection(){

     }
}
