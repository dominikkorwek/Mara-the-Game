package CoordinateToDraw.Objects.assets.Openable;

import CoordinateToDraw.Entities.Entity;
import CoordinateToDraw.Entities.Player;
import CoordinateToDraw.Objects.DefaultObject;
import CoordinateToDraw.Objects.assets.Pickable.KeyObject;
import org.example.gra.GameScene;

public abstract class OpenableObject extends DefaultObject {

    public OpenableObject(int TileX, int TileY, GameScene scene) {
        super(TileX, TileY,scene);
    }

    @Override
    public void handleObjectInteraction(Entity entity) {
        if (entity instanceof Player){
            for(DefaultObject object : ((Player) entity).getInventory()){
                if (object instanceof KeyObject){
                    ((Player) entity).getInventory().remove(object);
                    open();
                    return;
                }
            }
        }
    }

    public abstract void open();
}
