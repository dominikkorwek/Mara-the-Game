package Tiles.Events;

import CoordinateToDraw.Entities.Entity;
import enums.Resolutions;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

import java.util.Objects;

public abstract class EventTile {
    private final Rectangle rectangle;
    protected final GameScene scene;
    protected final int worldX;
    protected final int worldY;
    private final Image afteruse;
    private Image actImage;
    public boolean used = false;
    public boolean latelyHit = false;


    public EventTile(int worldX, int worldY, GameScene scene,String path1, String path2) {
        rectangle = new Rectangle();
        rectangle.setX((double) Resolutions.TileSize.getValue() /2);
        rectangle.setY((double) Resolutions.TileSize.getValue() /2);
        rectangle.setWidth(2);
        rectangle.setHeight(2);
        this.worldX = worldX * Resolutions.TileSize.getValue() + Resolutions.TileSize.getValue();
        this.worldY = worldY * Resolutions.TileSize.getValue() + Resolutions.TileSize.getValue();
        this.scene = scene;
        actImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/Tiles/" + path1 + ".png")));
        afteruse = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/Tiles/" + path2 + ".png")));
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
    public int getWorldY() {
        return worldY;
    }
}
