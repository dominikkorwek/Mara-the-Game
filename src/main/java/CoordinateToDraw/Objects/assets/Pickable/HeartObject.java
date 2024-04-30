package CoordinateToDraw.Objects.assets.Pickable;

import javafx.scene.image.Image;
import org.example.gra.GameScene;

public class HeartObject extends PickableObject {
    private final Image fullHP, HalfHP;
    public HeartObject(int TileX, int TileY, GameScene scene) {
        super(TileX, TileY, scene);
        fullHP = setupPNG("objects/health");
        HalfHP = setupPNG("objects/half_health");
    }

    @Override
    public void uponUse() {
        super.uponUse();
    }

    public Image getFullHP() {
        return fullHP;
    }

    public Image getHalfHP() {
        return HalfHP;
    }
}
