package CoordinateToDraw.Objects.assets.Pickable;

import org.example.gra.GameScene;

public class ManaObject extends PickableObject{

    public ManaObject(int TileX, int TileY, GameScene scene) {
        super(TileX, TileY, scene, "Mana Crystal",
                "yep, this cat\nis a gay wizard\nadd 1 mana",setupPNG("objects/mana"));
    }

    @Override
    public void uponUse() {
        super.uponUse();
        scene.getPlayer().addMana(1);
    }
}
