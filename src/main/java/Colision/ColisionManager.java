package Colision;

import CoordinateToDraw.Coordinate;
import CoordinateToDraw.Entities.Entity;
import CoordinateToDraw.Entities.Moving.NPC.NPC;
import CoordinateToDraw.Events.EventTile;
import Map.Tiles.TileManager;
import enums.DirectionEnum;
import enums.Resolutions;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

public class ColisionManager {
    GameScene scene;
    TileManager tileManager;
    public ColisionManager(GameScene scene, TileManager tileManager) {
        this.scene = scene;
        this.tileManager = tileManager;
    }

    public void checkTile(Entity entity){
        int entityLeftWorldX = (int) (entity.getWorldX() + entity.getColisionRectange().getX());
        int entityRightWorldX = (int) (entityLeftWorldX + entity.getColisionRectange().getWidth());
        int entityTopWorldY = (int) (entity.getWorldY() + entity.getColisionRectange().getY());
        int entityDownWorldY = (int) (entityTopWorldY + entity.getColisionRectange().getHeight());

        int entityLeftCol = entityLeftWorldX / Resolutions.TileSize.getValue();
        int entityRightCol = entityRightWorldX / Resolutions.TileSize.getValue();
        int entityTopRow = entityTopWorldY / Resolutions.TileSize.getValue();
        int entityDownRow = entityDownWorldY / Resolutions.TileSize.getValue();

        int narrowTile1 , narrowTile2 ;

        narrowTile2 = switch (entity.getDirection()) {
            case DirectionEnum.UP -> {
                narrowTile1 = tileManager.getMapNumber()[entityLeftCol][entityTopRow];
                yield tileManager.getMapNumber()[entityRightCol][entityTopRow];
            }
            case DirectionEnum.DOWN -> {
                narrowTile1 = tileManager.getMapNumber()[entityLeftCol][entityDownRow];
                yield tileManager.getMapNumber()[entityRightCol][entityDownRow];
            }
            case DirectionEnum.LEFT -> {
                narrowTile1 = tileManager.getMapNumber()[entityLeftCol][entityTopRow];
                yield tileManager.getMapNumber()[entityLeftCol][entityDownRow];
            }
            case DirectionEnum.RIGHT -> {
                narrowTile1 = tileManager.getMapNumber()[entityRightCol][entityTopRow];
                yield tileManager.getMapNumber()[entityRightCol][entityDownRow];
            }
        };
        entity.setColision((tileManager.getTiles()[narrowTile1].Colision() || tileManager.getTiles()[narrowTile2].Colision()));
    }


    public ArrayList<Coordinate> checkAnyHit(Coordinate entity){
        ArrayList<Coordinate> cor = new ArrayList<>();

        int entityX = (int) (entity.getWorldX() + entity.getColisionRectange().getX());
        int entityWidth = (int) (entity.getColisionRectange().getWidth());
        int entityY = (int) (entity.getWorldY() + entity.getColisionRectange().getY());
        int entityHeight = (int) (entity.getColisionRectange().getHeight());

        Rectangle entityArea = new Rectangle(entityX,entityY,entityWidth,entityHeight);

        return checkHit(entityArea,entity);
    }

    private ArrayList<Coordinate> checkHit(Rectangle entityArea, Coordinate entity){
        ArrayList<Coordinate> cor = new ArrayList<>();

        for(int i = 0; i<scene.getCoordinates().size(); i++){
            Coordinate otherEntity = scene.getCoordinates().get(i);
            if (otherEntity == entity)
                continue;

            double otherEntityX =otherEntity.getWorldX() + otherEntity.getColisionRectange().getX();
            double otherEntityY =otherEntity.getWorldY() + otherEntity.getColisionRectange().getY();
            double otherEntityWidth = otherEntity.getColisionRectange().getWidth();
            double otherEntityHeight = otherEntity.getColisionRectange().getHeight();

            if(entityArea.intersects(otherEntityX,otherEntityY,otherEntityWidth,otherEntityHeight)){
                cor.add(otherEntity);
            }
        }

        return cor;
    }

    public ArrayList<Coordinate> checkAreaHit(NPC npc){
        int npcX = (int) (npc.getWorldX() + npc.getInteract().getX());
        int npcWidth = (int) (npc.getInteract().getWidth());
        int npcY = (int) (npc.getWorldY() + npc.getInteract().getY());
        int npcHeight = (int) (npc.getInteract().getHeight());

        Rectangle npcArea = new Rectangle(npcX,npcY,npcWidth,npcHeight);

        return checkHit(npcArea, npc);
    }

    public boolean hit(@NotNull EventTile tile, Entity entity){
        boolean hit = false;

        if (!tile.used) {
            double entityX = (entity.getWorldX() + entity.getColisionRectange().getX());
            double entityWidth = (entity.getColisionRectange().getWidth());
            double entityY = (entity.getWorldY() + entity.getColisionRectange().getY());
            double entityHeight = (entity.getColisionRectange().getHeight());
            double tileSize = Resolutions.TileSize.getValue();


            double eventX = tile.getWorldX() + tile.getColisionRectange().getX();
            double eventY = tile.getWorldY() + tile.getColisionRectange().getY();

            Bounds bounds = new BoundingBox(eventX, eventY,
                    tile.getColisionRectange().getWidth(), tile.getColisionRectange().getHeight());

            Rectangle entityArea = new Rectangle(entityX, entityY, entityWidth, entityHeight);
            Rectangle tileActivateArea = new Rectangle(entityX - 2*tileSize,entityY - 2*tileSize,
                    entityWidth + 4*tileSize, entityHeight+4*tileSize);

            if(tile.latelyHit && !tileActivateArea.intersects(bounds)) {
                tile.latelyHit = false;
            }

            else if (entityArea.intersects(bounds) && !tile.latelyHit) {
                hit = true;
                tile.latelyHit = true;
            }

        }

        return hit;
    }
}
