package CoordinateToDraw;

import CoordinateToDraw.Entities.Entity;
import CoordinateToDraw.Entities.Monsters.Slime;
import CoordinateToDraw.Entities.NPC_druid;
import CoordinateToDraw.Objects.assets.Openable.ChestObject;
import CoordinateToDraw.Objects.assets.Openable.DoorObject;
import CoordinateToDraw.Objects.assets.Pickable.KeyObject;
import CoordinateToDraw.Objects.assets.Pickable.SocksObject;
import javafx.scene.Scene;
import javafx.scene.canvas.GraphicsContext;
import org.example.gra.GameScene;

import java.util.Comparator;

public class CoordinateSetter {
    private final GameScene scene;

    public CoordinateSetter(GameScene scene) {
        this.scene = scene;
    }

    public void setNPCs(){
        scene.getEntities().add(new NPC_druid(scene,20,20));
        scene.getEntities().add(new Slime(scene,30,20));
        scene.getEntities().add(new Slime(scene,31,20));
        scene.getEntities().add(new Slime(scene,32,20));
        scene.getEntities().add(new Slime(scene,30,21));
        scene.getEntities().add(new Slime(scene,31,21));




        scene.getAllThingsToDraw().addAll(scene.getEntities());
    }
    public void setObjects(){
        scene.getObjects().add(new KeyObject(8,22,scene));
        scene.getObjects().add(new KeyObject(8,23,scene));
        scene.getObjects().add(new DoorObject(9,11,scene));
        scene.getObjects().add(new ChestObject(9,7,scene));
        scene.getObjects().add(new SocksObject(37,22,scene));

        scene.getAllThingsToDraw().addAll(scene.getObjects());
    }

    public void draw(GraphicsContext g){
        scene.getAllThingsToDraw().sort(Comparator.comparingInt(Coordinate::getWorldY));
        for (Coordinate c : scene.getAllThingsToDraw())
            c.draw(g);
    }

    public void updateEntity(){
        for (Entity npc : scene.getEntities()){
            npc.update();
        }
    }
}
