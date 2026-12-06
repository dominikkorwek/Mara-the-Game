package CoordinateToDraw.Objects.assets.Pickable;

import CoordinateToDraw.Entities.Entity;
import CoordinateToDraw.Entities.Moving.Monsters.Player;
import enums.MusicPaths;
import org.example.gra.GameScene;

public class ManaObject extends PickableObject{
    public ManaObject(double TileX, double TileY, GameScene scene) {
        super(TileX, TileY, scene, "Mana Yarn",
                "Soaked in magic. Raises your max mana by 1.", setupPNG("objects/mana"));
    }

    @Override
    public void handleObjectInteraction(Entity entity) {
        if (!(entity instanceof Player player))
            return;

        player.increaseMaxMana(1);
        scene.playSound(MusicPaths.PICKUPITEMS.getPath());
        scene.delete(this);
    }
}
