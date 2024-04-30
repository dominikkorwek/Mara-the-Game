package CoordinateToDraw.Objects.assets.Pickable;

import org.example.gra.GameScene;

public class KeyObject extends PickableObject {
    public KeyObject(int TileX, int TileY, GameScene scene) {
        super(TileX,TileY,scene);
        name = "key";
        collision = false;
        image = setupPNG("objects/key");
    }

    @Override
    public void uponUse() {
        super.uponUse();
    }
}
