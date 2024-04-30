package CoordinateToDraw.Objects.assets.Openable;

import enums.MusicPaths;
import javafx.scene.image.Image;
import org.example.gra.GameScene;

import java.util.Objects;


public class ChestObject extends OpenableObject {
    public ChestObject(int TileX, int TileY, GameScene scene) {
        super(TileX,TileY,scene);
        name = "chest";
        collision = true;
        image = setupPNG(name);
    }

    public void open(){
        scene.playSound(MusicPaths.CHESTOPEN.getPath());
        image = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/objects/chest_opened.png")));
    }
}
