package CoordinateToDraw.Entities.InteractiveTile;

import CoordinateToDraw.Entities.Entity;
import enums.MapEnum;
import javafx.scene.canvas.GraphicsContext;
import org.example.gra.GameScene;

public class ArenaExit extends StairsTile {
    private boolean enabled = false;

    public ArenaExit(GameScene scene, int TileX, int TileY, MapEnum target, int returnOffsetY) {
        super(scene, TileX, TileY, target, returnOffsetY);
    }

    public void enable() {
        enabled = true;
    }

    @Override
    public void handleEntityInteraction(Entity entity) {
        if (enabled)
            super.handleEntityInteraction(entity);
    }

    @Override
    protected void toDraw(GraphicsContext g, int ScreenX, int ScreenY) {
        if (enabled)
            g.drawImage(setupPNG("Tiles/stairs_up"), ScreenX, ScreenY, res, res);
    }
}
