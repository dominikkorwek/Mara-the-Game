package CoordinateToDraw.Events;

import CoordinateToDraw.Coordinate;
import CoordinateToDraw.Entities.Entity;
import enums.Resolutions;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

public abstract class EventTile extends Coordinate {
    private final Rectangle rectangle;
    private final Image afteruse;
    private Image actImage;
    public boolean used = false;
    public boolean latelyHit = false;


    public EventTile(int worldX, int worldY, GameScene scene,String path1, String path2) {
        super(worldX,worldY,scene);
        rectangle = new Rectangle((double) Resolutions.TileSize.getValue()/2,
                (double) Resolutions.TileSize.getValue() /2,2,2);

        actImage = setupPNG("Tiles/" + path1);
        afteruse = setupPNG("Tiles/" + path2);
    }

    public void draw(GraphicsContext g){
        int ScreenX = worldX - scene.getScreenX();
        int ScreenY = worldY - scene.getScreenY();

        if (worldX >= scene.getScreenX() - Resolutions.TileSize.getValue() &&
                worldX <= scene.getScreenX() + Resolutions.Width.getValue() &&
                worldY >= scene.getScreenY() - Resolutions.TileSize.getValue()&&
                worldY <= scene.getScreenY() + Resolutions.Height.getValue())
            g.drawImage(actImage,ScreenX,ScreenY,Resolutions.TileSize.getValue(), Resolutions.TileSize.getValue());
    }

    public void hit(Entity entity){
        actImage = afteruse;
    }

    public Rectangle getRectangle() {
        return rectangle;
    }
    public int getRecX() {
        return worldX;
    }
}
