package CoordinateToDraw.Events;

import CoordinateToDraw.Entities.Entity;
import enums.Resolutions;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;
import org.jetbrains.annotations.NotNull;

public class EventHandler {
    private final GameScene scene;

    public EventHandler(GameScene scene) {
        this.scene = scene;
    }

    public void setEvents(){
        scene.getEventTiles().add(new TrapTile(23,16,scene));
        scene.getEventTiles().add(new TrapTile(23,30,scene));
        scene.getEventTiles().add(new HealingTile(23,34,scene));

    }

    public void draw(GraphicsContext gc){
        for (EventTile e : scene.getEventTiles())
            e.draw(gc);
    }

    public void checkEvent(){
        for (EventTile tile : scene.getEventTiles()){
            if(hit(tile, scene.getPlayer()))
                tile.hit(scene.getPlayer());
        }
    }
    public boolean hit(@NotNull EventTile tile, Entity entity){
        boolean hit = false;

        if (!tile.used) {
            double entityX = (entity.getWorldX() + entity.getEntityColision().getX());
            double entityWidth = (entity.getEntityColision().getWidth());
            double entityY = (entity.getWorldY() + entity.getEntityColision().getY());
            double entityHeight = (entity.getEntityColision().getHeight());
            double tileSize = Resolutions.TileSize.getValue();


            double eventX = tile.getRecX() + tile.getRectangle().getX();
            double eventY = tile.getWorldY() + tile.getRectangle().getY();

            Bounds bounds = new BoundingBox(eventX, eventY,
                    tile.getRectangle().getWidth(), tile.getRectangle().getHeight());

            Rectangle entityArea = new Rectangle(entityX, entityY, entityWidth, entityHeight);
            Rectangle tileActivateArea = new Rectangle(entityX - 2*tileSize,entityY - 2*tileSize,
                    entityWidth + 4*tileSize, entityHeight+4*tileSize);

            if(tile.latelyHit && !tileActivateArea.intersects(bounds)) {
                tile.latelyHit = false;
            }

            else if (entityArea.intersects(bounds) && !tile.latelyHit) {
                hit = true;
                tile.latelyHit = true;
            }

        }

        return hit;
    }

}
