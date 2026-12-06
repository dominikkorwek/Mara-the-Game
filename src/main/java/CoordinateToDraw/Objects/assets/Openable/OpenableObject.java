package CoordinateToDraw.Objects.assets.Openable;

import CoordinateToDraw.Entities.Entity;
import CoordinateToDraw.Entities.Moving.Monsters.Player;
import CoordinateToDraw.Objects.DefaultObject;
import CoordinateToDraw.Objects.assets.Pickable.KeyObject;
import javafx.scene.image.Image;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

public abstract class OpenableObject extends DefaultObject {
    protected boolean collision = true;
    private boolean opened = false;
    public OpenableObject(int TileX, int TileY, GameScene scene, Image image) {
        super(TileX, TileY,scene,image,new Rectangle(0,0,res,res));
    }

    @Override
    public void handleObjectInteraction(Entity entity) {
        if (collision){
            entity.setColision(true);
        }

        if (entity instanceof Player && !opened){
            for(DefaultObject object : ((Player) entity).getInventory()){
                if (object instanceof KeyObject){
                    ((Player) entity).getInventory().remove(object);
                    opened = true;
                    open();
                    return;
                }
            }
        }
    }

    public boolean isOpened() {
        return opened;
    }

    public void restoreOpened() {
        opened = true;
        showOpened();
    }

    protected void showOpened() {
    }

    public abstract void open();
}
