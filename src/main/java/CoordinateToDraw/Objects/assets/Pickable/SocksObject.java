package CoordinateToDraw.Objects.assets.Pickable;

import org.example.gra.GameScene;

public class SocksObject extends PickableObject {
    public SocksObject(int TileX, int TileY, GameScene scene) {
        super(TileX,TileY,scene);
        name = "socks";
        collision = false;
        image = setupPNG("objects/socks");
    }

    @Override
    public void uponUse() {
        super.uponUse();
        scene.getPlayer().setSpeed(2);
    }
}
