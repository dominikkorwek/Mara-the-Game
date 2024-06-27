package CoordinateToDraw.Objects.assets.Pickable;

import javafx.scene.image.Image;
import org.example.gra.GameScene;

public class HeartObject extends PickableObject {
    private final Image fullHP, HalfHP;
    public HeartObject(double TileX, double TileY, GameScene scene) {
        super(TileX, TileY, scene,"heart","heal 1 HP",setupPNG("objects/health"));
        fullHP = setupPNG("objects/health");
        HalfHP = setupPNG("objects/half_health");
    }

    @Override
    public void uponUse() {
        super.uponUse();
        scene.getPlayer().heal(1);
    }

    public Image getFullHP() {
        return fullHP;
    }

    public Image getHalfHP() {
        return HalfHP;
    }
}
