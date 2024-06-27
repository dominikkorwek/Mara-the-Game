package CoordinateToDraw;

import CoordinateToDraw.Entities.InteractiveTile.ExitTile;
import CoordinateToDraw.Entities.InteractiveTile.HutTile;
import CoordinateToDraw.Entities.InteractiveTile.TreeTile;
import CoordinateToDraw.Entities.Moving.Monsters.Slime;
import CoordinateToDraw.Entities.Moving.NPC.Merchant_NPC;
import CoordinateToDraw.Entities.Moving.NPC.NPC_druid;
import CoordinateToDraw.Entities.Updatealbe;
import CoordinateToDraw.Events.EventTile;
import CoordinateToDraw.Events.HealingTile;
import CoordinateToDraw.Events.TrapTile;
import CoordinateToDraw.Objects.assets.Openable.ChestObject;
import CoordinateToDraw.Objects.assets.Openable.DoorObject;
import CoordinateToDraw.Objects.assets.Pickable.*;
import enums.MapEnum;
import enums.Resolutions;
import javafx.scene.canvas.GraphicsContext;
import org.example.gra.GameScene;

import java.util.ArrayList;
import java.util.Comparator;

public class CoordinateSetter {
    private final GameScene scene;
    private final ArrayList<Coordinate> coordinates = new ArrayList<>();

    public CoordinateSetter(GameScene scene) {
        this.scene = scene;
    }

    public void setCoordinates(MapEnum choice){
        switch (choice){
            case MAP01 -> setCoolrinatesMain();
            case SHOP -> setCoordinatessShop();
        }
    }

    public void setCoolrinatesMain(){
        coordinates.add(scene.getPlayer());
        coordinates.add(new NPC_druid(scene,20,20));

        coordinates.add(new Slime(scene,20,40));
        coordinates.add(new Slime(scene,21,40));
        coordinates.add(new Slime(scene,22,40));
        coordinates.add(new Slime(scene,20,41));
        coordinates.add(new Slime(scene,21,41));

        coordinates.add(new TreeTile(scene,25,12));
        coordinates.add(new TreeTile(scene,27,12));
        coordinates.add(new TreeTile(scene,29,12));
        coordinates.add(new TreeTile(scene,31,12));
        coordinates.add(new HutTile(scene,10,33));

        coordinates.add(new KeyObject(9,22,scene));
        coordinates.add(new KeyObject(9,23,scene));
        coordinates.add(new DoorObject(10,12,scene));
        coordinates.add(new ChestObject(10,8,scene));
        coordinates.add(new SocksObject(37,22,scene));
        coordinates.add(new SwordObject(37,10,scene));
        coordinates.add(new AxeObject(35,8,scene));

        coordinates.add(new TrapTile(23,16,scene));
        coordinates.add(new TrapTile(23,30,scene));
        coordinates.add(new HealingTile(23,34,scene));
    }

    public void setCoordinatessShop(){
        coordinates.add(scene.getPlayer());
        scene.getPlayer().worldX = 12 * Resolutions.TileSize.getValue();
        scene.getPlayer().worldY = 12 * Resolutions.TileSize.getValue();

        coordinates.add(new ExitTile(scene,12,13));
        coordinates.add(new Merchant_NPC(scene,12,7));
    }

    public void draw(GraphicsContext g){
        coordinates.sort(Comparator.comparingInt(Coordinate::getWorldY));

        for (Coordinate c : coordinates) {
            c.draw(g);
        }
    }

    public void updateEntity(){
        for (int i = 0; i< coordinates.size();i++) {
            Coordinate e = coordinates.get(i);
            if (e instanceof Updatealbe)
                ((Updatealbe) e).update();
        }
        scene.checkEvent();

        for (Coordinate e : scene.getTrash())
            coordinates.remove(e);

        scene.getTrash().clear();
    }

    public ArrayList<Coordinate> getCoordinates() {
        return coordinates;
    }
}
