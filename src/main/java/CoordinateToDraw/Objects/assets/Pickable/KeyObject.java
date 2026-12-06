package CoordinateToDraw.Objects.assets.Pickable;

import CoordinateToDraw.Objects.assets.Pickable.Buyable.BuyableObject;
import org.example.gra.GameScene;

public class KeyObject extends BuyableObject {
    public KeyObject(int TileX, int TileY, GameScene scene) {
        super(TileX,TileY,scene,"key",
                "Won't open a can of food, but it opens doors.",setupPNG("objects/key"),10);
    }

    @Override
    public void uponUse() {
    }
}
