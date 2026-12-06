package CoordinateToDraw.Events;

import CoordinateToDraw.Entities.Moving.Monsters.Monster;
import enums.GameStates;
import org.example.gra.GameScene;

import java.util.ArrayList;

public class TrapTile extends EventTile{
    public TrapTile(int worldX, int worldY, GameScene scene) {
        super(worldX, worldY, scene,"trap","trap");
    }

    @Override
    public void hit(Monster entity) {
        super.hit(entity);
        scene.gameState = GameStates.DIALOGUESTATE;
        ArrayList<String> a = new ArrayList<>();
        a.add("Spikes shoot out of the floor!\nYou lose 1 HP.");
        scene.setDialogue(a, "TRAP", setupPNG("Tiles/trap"));
        entity.loseHP(1);
    }
}
