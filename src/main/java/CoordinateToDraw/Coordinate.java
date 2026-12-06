package CoordinateToDraw;

import enums.Resolutions;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

public abstract class Coordinate {
    protected static final int res = Resolutions.TileSize.getValue();
    protected int worldX, worldY;
    protected final GameScene scene;
    protected final Random random = new Random();
    protected Rectangle colisionRectange;
    private String spawnId;

    public void markSpawn() {
        spawnId = getClass().getSimpleName() + "@" + worldX + "," + worldY;
    }

    public String getSpawnId() {
        return spawnId;
    }

    public Coordinate(int worldX, int worldY,GameScene scene,Rectangle colisionRectange) {
        this.worldX = worldX;
        this.worldY = worldY;
        this.scene = scene;
        this.colisionRectange = colisionRectange;
    }

    private static final Map<String, Image> IMAGES = new HashMap<>();

    public static Image setupPNG(String path){
        return load(STR."/images/\{path}.png");
    }
    public static Image setupGIF(String path){
        return load(STR."/images/\{path}.gif");
    }
    private static Image load(String file){
        return IMAGES.computeIfAbsent(file,
                f -> new Image(Objects.requireNonNull(Coordinate.class.getResourceAsStream(f))));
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
