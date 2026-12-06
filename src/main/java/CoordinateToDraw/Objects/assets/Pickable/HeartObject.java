package CoordinateToDraw.Objects.assets.Pickable;

import CoordinateToDraw.Entities.Entity;
import CoordinateToDraw.Entities.Moving.Monsters.Player;
import enums.MusicPaths;
import javafx.scene.image.Image;
import org.example.gra.GameScene;

public class HeartObject extends PickableObject {
    private final Image fullHP, HalfHP;
    public HeartObject(double TileX, double TileY, GameScene scene) {
        super(TileX, TileY, scene,"heart","Heals 1 HP.",setupPNG("objects/health"));
        fullHP = setupPNG("objects/health");
        HalfHP = setupPNG("objects/half_health");
    }

    @Override
    public void handleObjectInteraction(Entity entity) {
        if (!(entity instanceof Player player) || player.getHealth() >= player.getMaxHealth())
            return;

        player.heal(1);
        scene.playSound(MusicPaths.PICKUPITEMS.getPath());
        scene.delete(this);
    }

    public Image getFullHP() {
        return fullHP;
    }

    public Image getHalfHP() {
        return HalfHP;
    }
}
