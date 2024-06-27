package CoordinateToDraw.Entities.InteractiveTile;


import CoordinateToDraw.Entities.Entity;

import CoordinateToDraw.Entities.EntityInteract;
import CoordinateToDraw.Entities.WeaponInteract;
import CoordinateToDraw.Weapons.Weapon;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

public abstract class InteractiveTile extends Entity implements WeaponInteract, EntityInteract {
    protected Weapon required;
    public InteractiveTile(GameScene scene, int TileX, int TileY, Rectangle colision) {
        super(scene, TileX*res, TileY*res,colision,0);
    }

    @Override
    protected void toDraw(GraphicsContext g, int ScreenX, int ScreenY) {
        g.drawImage(actualImage,ScreenX,ScreenY,res,res);
    }

    public void handleWeaponInteraction(Weapon weapon) {
        if (scene.getPlayer().getWeapon().required(required))
            if (scene.getPlayer().isAttacking())
                handle();
    }

    public void handleEntityInteraction(Entity entity){
        if (entity.isColisionWithEntities() && isColisionWithEntities()){
            entity.setColision(true);
            setColision(true);
        }
    }

    protected abstract void handle();
}
