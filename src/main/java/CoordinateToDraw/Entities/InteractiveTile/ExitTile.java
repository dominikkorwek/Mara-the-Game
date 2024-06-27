package CoordinateToDraw.Entities.InteractiveTile;

import CoordinateToDraw.Entities.Entity;
import CoordinateToDraw.Entities.Moving.Monsters.Player;
import enums.DirectionEnum;
import enums.MapEnum;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

public class ExitTile extends InteractiveTile{

    public ExitTile(GameScene scene, int TileX, int TileY) {
        super(scene, TileX, TileY, new Rectangle(0 ,0 ,res ,res/2.0));
    }

    @Override
    public void handleEntityInteraction(Entity entity) {
        if (entity instanceof Player && entity.getDirection() == DirectionEnum.DOWN)
            handle();
    }

    @Override
    protected void handle() {
        scene.changeMap(MapEnum.MAP01);
    }


    @Override
    public void getImages() {
        actualImage = setupPNG("Blank");
    }
}
