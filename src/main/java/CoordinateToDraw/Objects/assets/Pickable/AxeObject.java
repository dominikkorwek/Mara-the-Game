package CoordinateToDraw.Objects.assets.Pickable;

import CoordinateToDraw.Entities.Moving.Monsters.Player;
import CoordinateToDraw.Objects.assets.Pickable.Buyable.BuyableObject;
import CoordinateToDraw.Weapons.Axe;
import org.example.gra.GameScene;

public class AxeObject extends BuyableObject {
    public AxeObject(int TileX, int TileY, GameScene scene) {
        super(TileX, TileY, scene, "AXE",
                "Chops dry trees. Works on slimes too.", setupPNG("objects/axe"),10);
    }

    @Override
    public void uponUse() {
        Player player = scene.getPlayer();
        player.setWeapon(new Axe(player,scene));
    }
}
