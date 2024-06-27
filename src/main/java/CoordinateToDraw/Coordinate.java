package CoordinateToDraw;

import enums.Resolutions;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

import java.util.Objects;
import java.util.Random;

public abstract class Coordinate {
    protected static final int res = Resolutions.TileSize.getValue();
    protected int worldX, worldY;
    protected final GameScene scene;
    protected final Random random = new Random();
    protected Rectangle colisionRectange;


    public Coordinate(int worldX, int worldY,GameScene scene,Rectangle colisionRectange) {
        this.worldX = worldX;
        this.worldY = worldY;
        this.scene = scene;
        this.colisionRectange = colisionRectange;
    }

    public static Image setupPNG(String path){
        return new Image(Objects.requireNonNull(Coordinate.class.getResourceAsStream(STR."/images/\{path}.png")));
    }
    public static Image setupGIF(String path){
        return new Image(Objects.requireNonNull(Coordinate.class.getResourceAsStream(STR."/images/\{path}.gif")));
    }
    public abstract void draw(GraphicsContext g);

    public int getWorldX() {
        return worldX;
    }
    public int getWorldY() {
        return worldY;
    }


    public Rectangle getColisionRectange() {
        return colisionRectange;
    }
}
