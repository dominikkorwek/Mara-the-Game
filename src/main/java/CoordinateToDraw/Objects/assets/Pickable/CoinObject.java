package CoordinateToDraw.Objects.assets.Pickable;

import CoordinateToDraw.Entities.Entity;
import CoordinateToDraw.Entities.Moving.Monsters.Player;
import enums.MusicPaths;
import org.example.gra.GameScene;

public class CoinObject extends PickableObject {
    public CoinObject(double TileX, double TileY, GameScene scene) {
        super(TileX, TileY, scene, "coin", "The merchant loves these.",setupPNG("objects/coin"));
    }

    @Override
    public void handleObjectInteraction(Entity entity) {
        if (entity instanceof Player) {
            scene.playSound(MusicPaths.PICKUPITEMS.getPath());
            ((Player) entity).addCoin(1);
            scene.delete(this);
        }
    }
}
