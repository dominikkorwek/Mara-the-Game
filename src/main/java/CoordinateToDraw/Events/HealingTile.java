package CoordinateToDraw.Events;

import CoordinateToDraw.Entities.Moving.Monsters.Monster;
import org.example.gra.GameScene;

import java.util.ArrayList;

public class HealingTile extends EventTile{
    private static final int HEAL = 3;

    public HealingTile(int worldX, int worldY, GameScene scene) {
        super(worldX, worldY, scene, "healingCenter", "healingCenter");
    }

    @Override
    public void hit(Monster entity){
        super.hit(entity);
        ArrayList<String> a = new ArrayList<>();
        a.add("You found a fish. Delicious!\nYou heal 3 HP.");
        scene.setDialogue(a, "FISH", setupPNG("Tiles/healingCenter"));
        entity.heal(HEAL);
        scene.delete(this);
    }
}
