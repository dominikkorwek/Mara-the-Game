package CoordinateToDraw.Objects.assets.Openable;

import CoordinateToDraw.Objects.assets.Pickable.AxeObject;
import enums.MusicPaths;
import org.example.gra.GameScene;

public class ChestObject extends OpenableObject {
    public ChestObject(int TileX, int TileY, GameScene scene) {
        super(TileX,TileY,scene, setupPNG("objects/chest"));
    }

    @Override
    protected void showOpened() {
        image = setupPNG("objects/chest_opened");
    }

    public void open(){
        scene.playSound(MusicPaths.CHESTOPEN.getPath());
        image = setupPNG("objects/chest_opened");

        scene.getCoordinates().add(new AxeObject(worldX / res, worldY / res + 1, scene));
        scene.getCoordinates().add(new CoordinateToDraw.Objects.assets.Pickable.TreatObject(worldX / res + 1, worldY / res + 1, scene));
    }
}
