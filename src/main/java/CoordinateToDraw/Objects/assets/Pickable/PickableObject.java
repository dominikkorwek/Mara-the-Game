package CoordinateToDraw.Objects.assets.Pickable;

import CoordinateToDraw.Entities.Entity;
import CoordinateToDraw.Entities.Player;
import CoordinateToDraw.Objects.DefaultObject;
import enums.MusicPaths;
import org.example.gra.GameScene;

public abstract class PickableObject extends DefaultObject {

    public PickableObject(int TileX, int TileY, GameScene scene) {
        super(TileX, TileY,scene);
    }
    @Override
    public void handleObjectInteraction(Entity entity) {
        if (entity instanceof Player){
            scene.playSound(MusicPaths.PICKUPITEMS.getPath());
            ((Player) entity).getInventory().add(this);
            uponUse();
        }
    }

    public void uponUse(){
        scene.deleteObject(this);

    }
}
