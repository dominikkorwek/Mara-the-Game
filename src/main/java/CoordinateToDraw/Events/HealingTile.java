package CoordinateToDraw.Events;

import CoordinateToDraw.Entities.Moving.Monsters.Monster;
import org.example.gra.GameScene;

import java.util.ArrayList;

public class HealingTile extends EventTile{
    public HealingTile(int worldX, int worldY, GameScene scene) {
        super(worldX, worldY, scene, "healingCenter", "healingCenter");
    }

    @Override
    public void hit(Monster entity){
        super.hit(entity);
        ArrayList<String> a = new ArrayList<>();
        a.add("You found a fish./nYou heal 1HP!");
        scene.setDialogue(a);
        entity.heal(1);
        scene.delete(this);
    }
}
