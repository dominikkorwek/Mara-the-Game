package CoordinateToDraw.Objects.assets.Pickable;

import CoordinateToDraw.Objects.assets.Pickable.Buyable.BuyableObject;
import org.example.gra.GameScene;

public class SocksObject extends BuyableObject {
    public SocksObject(int TileX, int TileY, GameScene scene) {
        super(TileX,TileY,scene,"socks","Every cat's nightmare. Wear them and you walk slower.",setupPNG("objects/socks"),5);
    }

    @Override
    public void uponUse() {
        super.uponUse();
        scene.getPlayer().setSpeed(2);
    }
}
