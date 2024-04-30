package CoordinateToDraw.Events;

import CoordinateToDraw.Entities.Entity;
import enums.GameStates;
import org.example.gra.GameScene;

public class HealingTile extends EventTile{
    public HealingTile(int worldX, int worldY, GameScene scene) {
        super(worldX, worldY, scene, "healingCenter", "healingCenter");
    }

    @Override
    public void hit(Entity entity){
        super.hit(entity);
        scene.gameState = GameStates.DIALOGUESTATE;
        scene.setDialogue("You found a fish./nYou heal 1HP!");
        entity.heal(1);
        scene.getEventTiles().remove(this);
    }
}
