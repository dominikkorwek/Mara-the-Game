package CoordinateToDraw.Objects.assets.Pickable;

import CoordinateToDraw.Entities.Entity;
import CoordinateToDraw.Entities.Moving.Monsters.Player;
import enums.MusicPaths;
import org.example.gra.GameScene;

public class LaserObject extends PickableObject {
    public LaserObject(double TileX, double TileY, GameScene scene) {
        super(TileX, TileY, scene, "Laser Pointer",
                "Lights up the night in the direction you walk.", setupPNG("objects/laser"));
    }

    @Override
    public void handleObjectInteraction(Entity entity) {
        if (!(entity instanceof Player player))
            return;

        player.setHasLaser(true);
        scene.playSound(MusicPaths.PICKUPITEMS.getPath());
        scene.delete(this);
    }
}
