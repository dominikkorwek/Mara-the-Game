package CoordinateToDraw.Entities.InteractiveTile;

import CoordinateToDraw.Entities.Entity;
import CoordinateToDraw.Entities.Moving.Monsters.Player;
import enums.DirectionEnum;
import enums.MapEnum;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

public class HutTile extends InteractiveTile {
    public HutTile(GameScene scene, int TileX, int TileY) {
        super(scene, TileX, TileY, new Rectangle(0,0,res,res));
    }

    @Override
    public void handleEntityInteraction(Entity entity) {
        super.handleEntityInteraction(entity);
        if (entity instanceof Player && entity.getDirection() == DirectionEnum.UP)
            handle();
    }

    @Override
    protected void handle() {
        scene.changeMap(MapEnum.SHOP);
    }


    @Override
    public void getImages() {
        actualImage = setupPNG("Tiles/hut");
    }
}
