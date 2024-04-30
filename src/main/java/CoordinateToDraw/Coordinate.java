package CoordinateToDraw;

import enums.Resolutions;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import org.example.gra.GameScene;

import java.util.Objects;
import java.util.Random;

public abstract class Coordinate {
    protected int worldX, worldY;
    protected final GameScene scene;
    protected final Random random = new Random();


    public Coordinate(int TileX, int TileY,GameScene scene) {
        this.worldX = TileX * Resolutions.TileSize.getValue() + Resolutions.TileSize.getValue();
        this.worldY = TileY * Resolutions.TileSize.getValue() + Resolutions.TileSize.getValue();
        this.scene = scene;
    }

    public Image setupPNG(String path){
        return new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/" + path + ".png")));
    }
    public Image setupGIF(String path){
        return new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/" + path + ".gif")));
    }
    public abstract void draw(GraphicsContext g) ;

    public int getWorldX() {
        return worldX;
    }

    public int getWorldY() {
        return worldY;
    }
}
