package CoordinateToDraw.Objects.assets.Openable;

import enums.MusicPaths;
import org.example.gra.GameScene;

public class DoorObject extends OpenableObject {
    public DoorObject(int TileX, int TileY, GameScene scene) {
        super(TileX, TileY,scene,setupPNG("objects/door"));
    }

    public void open(){
        scene.playSound(MusicPaths.DOOROPEN.getPath());
        scene.delete(this);
        collision = false;
    }
}
