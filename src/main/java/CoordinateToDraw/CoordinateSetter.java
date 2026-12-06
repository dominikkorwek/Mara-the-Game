package CoordinateToDraw;

import CoordinateToDraw.Entities.Entity;
import CoordinateToDraw.Entities.InteractiveTile.ArenaExit;
import CoordinateToDraw.Entities.InteractiveTile.ExitTile;
import CoordinateToDraw.Entities.InteractiveTile.InteractiveTile;
import CoordinateToDraw.Entities.InteractiveTile.HutTile;
import CoordinateToDraw.Entities.InteractiveTile.StairsTile;
import CoordinateToDraw.Entities.InteractiveTile.TreeTile;
import CoordinateToDraw.Entities.Moving.Monsters.CarrierBoss;
import CoordinateToDraw.Entities.Moving.Monsters.RedSlime;
import CoordinateToDraw.Entities.Moving.Monsters.Slime;
import CoordinateToDraw.Entities.Moving.NPC.Merchant_NPC;
import CoordinateToDraw.Entities.Moving.NPC.NPC_druid;
import CoordinateToDraw.Entities.Updatealbe;
import CoordinateToDraw.Events.EventTile;
import CoordinateToDraw.Events.HealingTile;
import CoordinateToDraw.Events.TrapTile;
import CoordinateToDraw.Objects.assets.Openable.ChestObject;
import CoordinateToDraw.Objects.assets.TorchObject;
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
            case DUNGEON -> setCoordinatesDungeon();
            case DUNGEON2 -> setCoordinatesDungeon2();
            case DUNGEON3 -> setCoordinatesDungeon3();
        }
        for (Coordinate c : coordinates)
            if (c != scene.getPlayer())
                c.markSpawn();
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

        coordinates.add(new StairsTile(scene,23,42,MapEnum.DUNGEON,-1));
        coordinates.add(new DoorObject(10,12,scene));
        coordinates.add(new ChestObject(10,8,scene));
        coordinates.add(new SocksObject(37,22,scene));
        coordinates.add(new SwordObject(37,10,scene));

        coordinates.add(new HealingTile(23,7,scene));
        coordinates.add(new LaserObject(25,7,scene));
    }

    public void setCoordinatessShop(){
        coordinates.add(scene.getPlayer());
        scene.getPlayer().worldX = 12 * Resolutions.TileSize.getValue();
        scene.getPlayer().worldY = 12 * Resolutions.TileSize.getValue();

        coordinates.add(new ExitTile(scene,12,13));
        coordinates.add(new Merchant_NPC(scene,12,7));
    }

    public void setCoordinatesDungeon(){
        coordinates.add(scene.getPlayer());
        scene.getPlayer().worldX = 24 * Resolutions.TileSize.getValue();
        scene.getPlayer().worldY = 4 * Resolutions.TileSize.getValue();

        coordinates.add(new StairsTile(scene,24,3,MapEnum.MAP01,1));

        coordinates.add(new TrapTile(24,12,scene));
        coordinates.add(new Slime(scene,21,18));
        coordinates.add(new Slime(scene,28,21));
        coordinates.add(new HealingTile(20,16,scene));

        coordinates.add(new TrapTile(15,18,scene));
        coordinates.add(new Slime(scene,7,16));
        coordinates.add(new Slime(scene,9,22));
        coordinates.add(new TrapTile(10,20,scene));
        coordinates.add(new TrapTile(7,29,scene));

        coordinates.add(new TrapTile(34,19,scene));
        coordinates.add(new Slime(scene,40,16));
        coordinates.add(new Slime(scene,43,22));
        coordinates.add(new Slime(scene,40,22));
        coordinates.add(new ManaObject(43,14,scene));
        coordinates.add(new TrapTile(42,29,scene));

        coordinates.add(new TrapTile(25,26,scene));
        coordinates.add(new Slime(scene,19,32));
        coordinates.add(new Slime(scene,30,32));
        coordinates.add(new Slime(scene,19,38));
        coordinates.add(new Slime(scene,30,38));
        coordinates.add(new TrapTile(20,34,scene));
        coordinates.add(new TrapTile(29,35,scene));
        coordinates.add(new HeartObject(24.5,36.5,scene));

        coordinates.add(new TrapTile(34,36,scene));
        coordinates.add(new TrapTile(38,36,scene));
        coordinates.add(new TrapTile(43,41,scene));
        coordinates.add(new Slime(scene,38,40));
        coordinates.add(new Slime(scene,43,37));
        coordinates.add(new Slime(scene,43,40));
        coordinates.add(new StairsTile(scene,45,42,MapEnum.DUNGEON2,-1));
        coordinates.add(new HeartObject(44.5,35.5,scene));

        coordinates.add(new TrapTile(14,37,scene));
        coordinates.add(new TrapTile(5,36,scene));
        coordinates.add(new TrapTile(10,41,scene));
        coordinates.add(new Slime(scene,5,40));
        coordinates.add(new Slime(scene,10,37));
        coordinates.add(new KeyObject(4,42,scene));
    }

    public void setCoordinatesDungeon2(){
        coordinates.add(scene.getPlayer());
        scene.getPlayer().worldX = 7 * Resolutions.TileSize.getValue();
        scene.getPlayer().worldY = 4 * Resolutions.TileSize.getValue();

        coordinates.add(new StairsTile(scene,7,3,MapEnum.DUNGEON,1));

        coordinates.add(new RedSlime(scene,9,7));
        coordinates.add(new TrapTile(14,5,scene));
        coordinates.add(new TrapTile(19,6,scene));

        coordinates.add(new RedSlime(scene,26,5));
        coordinates.add(new RedSlime(scene,32,8));
        coordinates.add(new HeartObject(29.5,6.5,scene));

        coordinates.add(new TrapTile(8,12,scene));
        coordinates.add(new RedSlime(scene,5,19));
        coordinates.add(new RedSlime(scene,12,22));
        coordinates.add(new TrapTile(9,21,scene));

        coordinates.add(new TrapTile(17,20,scene));
        coordinates.add(new RedSlime(scene,25,16));
        coordinates.add(new RedSlime(scene,32,25));
        coordinates.add(new RedSlime(scene,25,25));
        coordinates.add(new HealingTile(33,15,scene));

        coordinates.add(new TrapTile(37,20,scene));
        coordinates.add(new RedSlime(scene,43,17));
        coordinates.add(new RedSlime(scene,44,24));
        coordinates.add(new HeartObject(45.5,15.5,scene));

        coordinates.add(new TrapTile(28,31,scene));
        coordinates.add(new RedSlime(scene,22,37));
        coordinates.add(new RedSlime(scene,34,37));
        coordinates.add(new RedSlime(scene,22,42));
        coordinates.add(new RedSlime(scene,34,42));
        coordinates.add(new TrapTile(26,38,scene));
        coordinates.add(new TrapTile(30,41,scene));
        coordinates.add(new ManaObject(28,40,scene));

        coordinates.add(new StairsTile(scene,42,36,MapEnum.DUNGEON3,-1));
        coordinates.add(new StairsTile(scene,43,36,MapEnum.DUNGEON3,-1));
        coordinates.add(new StairsTile(scene,42,37,MapEnum.DUNGEON3,2));
        coordinates.add(new StairsTile(scene,43,37,MapEnum.DUNGEON3,2));

        coordinates.add(new TrapTile(9,30,scene));
        coordinates.add(new RedSlime(scene,5,39));
        coordinates.add(new RedSlime(scene,12,42));
        coordinates.add(new HeartObject(8.5,40.5,scene));
        coordinates.add(new TrapTile(17,40,scene));
    }

    private boolean loading = false;

    public void setLoading(boolean loading) {
        this.loading = loading;
    }

    public void setCoordinatesDungeon3(){
        coordinates.add(scene.getPlayer());
        scene.getPlayer().worldX = 25 * Resolutions.TileSize.getValue();
        scene.getPlayer().worldY = 29 * Resolutions.TileSize.getValue();

        CarrierBoss boss = new CarrierBoss(scene,24,22);
        coordinates.add(boss);
        coordinates.add(new ArenaExit(scene,25,18,MapEnum.DUNGEON2,1));

        for (int x : new int[]{17,21,25,29,33})
            coordinates.add(new TorchObject(x,17,scene));
        for (int[] p : new int[][]{{20,22},{29,22},{20,27},{29,27},{15,24},{34,24}})
            coordinates.add(new TorchObject(p[0],p[1],scene));

        if (loading) {
            boss.activate();
            return;
        }
        ArrayList<String> lines = new ArrayList<>();
        lines.add("MARA::Meow! It cannot be!");
        lines.add("MARA::No! No! No!");
        lines.add("BOSS::Welcome, little kitty! Do you want to see the other kittens?\nThey are all inside me... HA HA HA!");
        scene.playCutscene(lines, boss::activate, boss);
    }

    public void draw(GraphicsContext g){
        coordinates.sort(Comparator.comparingInt(Coordinate::getWorldY));

        for (Coordinate c : coordinates) {
            c.draw(g);

            if (c instanceof Entity && !(c instanceof InteractiveTile))
                scene.getTileManager().drawTreesInFront(g, c.getWorldX(), c.getWorldY());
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
