package CoordinateToDraw.Objects.assets.Pickable;

import CoordinateToDraw.Objects.assets.Pickable.Buyable.BuyableObject;
import org.example.gra.GameScene;

public class TreatObject extends BuyableObject {
    public TreatObject(int TileX, int TileY, GameScene scene) {
        super(TileX, TileY, scene, "Cat Treats",
                "Crunchy and delicious. Raises your max health by 2.", setupPNG("objects/treat"), 8);
    }

    @Override
    public void uponUse() {
        super.uponUse();
        scene.getPlayer().increaseMaxHealth(2);
    }
}
