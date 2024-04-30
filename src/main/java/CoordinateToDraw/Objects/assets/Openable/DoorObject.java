package CoordinateToDraw.Objects.assets.Openable;

import enums.MusicPaths;
import org.example.gra.GameScene;

public class DoorObject extends OpenableObject {
    public DoorObject(int TileX, int TileY, GameScene scene) {
        super(TileX, TileY,scene);
        name = "door";
        collision = true;
        image = setupPNG("objects/door");
    }

    public void open(){
        scene.playSound(MusicPaths.DOOROPEN.getPath());
        scene.deleteObject(this);
    }
}
