package CoordinateToDraw.Events;

import CoordinateToDraw.Entities.Entity;
import enums.GameStates;
import org.example.gra.GameScene;

public class TrapTile extends EventTile{

    public TrapTile(int worldX, int worldY, GameScene scene) {
        super(worldX, worldY, scene,"trap","trap");
    }

    @Override
    public void hit(Entity entity) {
        super.hit(entity);
        scene.gameState = GameStates.DIALOGUESTATE;
        scene.setDialogue("You fall into a big black hole./nYou lose 1HP!");
        entity.loseHP(1);
    }
}
