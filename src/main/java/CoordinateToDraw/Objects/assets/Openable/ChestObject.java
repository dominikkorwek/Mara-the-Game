package CoordinateToDraw.Objects.assets.Openable;

import enums.MusicPaths;
import org.example.gra.GameScene;


public class ChestObject extends OpenableObject {
    public ChestObject(int TileX, int TileY, GameScene scene) {
        super(TileX,TileY,scene);
        name = "chest";
        collision = true;
        image = setupPNG("objects/chest");
    }

    public void open(){
        scene.playSound(MusicPaths.CHESTOPEN.getPath());
        image = setupPNG("objects/chest_opened");
    }
}
