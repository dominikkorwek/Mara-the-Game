package CoordinateToDraw.Entities.InteractiveTile;

import CoordinateToDraw.Entities.Entity;
import CoordinateToDraw.Entities.Moving.Monsters.Player;
import enums.MapEnum;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

public class StairsTile extends InteractiveTile {
    private final MapEnum target;
    private final int returnOffsetY;

    public StairsTile(GameScene scene, int TileX, int TileY, MapEnum target, int returnOffsetY) {
        super(scene, TileX, TileY, new Rectangle(res/4.0, res/4.0, res/2.0, res/2.0));
        this.target = target;
        this.returnOffsetY = returnOffsetY;
        collisionWithEntities = false;
    }

    @Override
    public void handleEntityInteraction(Entity entity) {
        if (entity instanceof Player)
            handle();
    }

    @Override
    protected void handle() {
        scene.changeMap(target, worldX, worldY + returnOffsetY * res);
    }

    @Override
    public void handleWeaponInteraction(CoordinateToDraw.Weapons.Weapon weapon) {
    }

    @Override
    public void getImages() {
        actualImage = setupPNG("Blank");
    }
}
