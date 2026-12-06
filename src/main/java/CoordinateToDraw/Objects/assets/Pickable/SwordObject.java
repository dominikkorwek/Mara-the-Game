package CoordinateToDraw.Objects.assets.Pickable;

import CoordinateToDraw.Entities.Moving.Monsters.Player;
import CoordinateToDraw.Weapons.Sword;
import org.example.gra.GameScene;

public class SwordObject extends PickableObject{
    public SwordObject(int TileX, int TileY, GameScene scene) {
        super(TileX, TileY, scene,"sword","Small blade, big attitude.",setupPNG("objects/SwordInv"));
    }

    @Override
    public void uponUse() {
        Player player = scene.getPlayer();
        player.setWeapon(new Sword(player,scene));
    }
}
