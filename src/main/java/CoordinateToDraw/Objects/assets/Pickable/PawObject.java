package CoordinateToDraw.Objects.assets.Pickable;

import CoordinateToDraw.Entities.Moving.Monsters.Player;
import CoordinateToDraw.Weapons.Paws;
import org.example.gra.GameScene;

public class PawObject extends PickableObject{
    public PawObject(GameScene scene){
        super(-1, -1, scene, "paws",
                "A cat's oldest and finest weapon.",setupPNG("Weapons/PawInv"));
    }

    public void uponUse() {
        Player player = scene.getPlayer();
        player.setWeapon(new Paws(player,scene));
    }
}
