package Colision;

import CoordinateToDraw.Coordinate;
import CoordinateToDraw.Entities.Entity;
import CoordinateToDraw.Entities.Moving.NPC.NPC;
import CoordinateToDraw.Events.EventTile;
import Map.Tiles.TileManager;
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

    private static final int TREE_TILE = 41;
    private static final int TREE_SIDE = 8, TREE_TOP = 16, TREE_BOTTOM = 4;

    public void checkTile(Entity entity){
        int res = Resolutions.TileSize.getValue();
        int left = (int) (entity.getWorldX() + entity.getColisionRectange().getX());
        int right = (int) (left + entity.getColisionRectange().getWidth());
        int top = (int) (entity.getWorldY() + entity.getColisionRectange().getY());
        int bottom = (int) (top + entity.getColisionRectange().getHeight());

        for (int col = Math.floorDiv(left, res); col <= Math.floorDiv(right, res); col++)
            for (int row = Math.floorDiv(top, res); row <= Math.floorDiv(bottom, res); row++)
                if (blocks(col, row, left, top, right, bottom)) {
                    entity.setColision(true);
                    return;
                }
    }

    private boolean blocks(int col, int row, int left, int top, int right, int bottom){
        int res = Resolutions.TileSize.getValue();
        int[][] map = tileManager.getMapNumber();
        if (col < 0 || row < 0 || col >= map.length || row >= map[col].length)
            return true;

        int number = map[col][row];
        if (!tileManager.getTiles()[number].Colision())
            return false;

        int x = col * res, y = row * res;
        int side = 0, head = 0, foot = 0;
        int rightSide = 0;
        if (number == TREE_TILE) {
            if (!treeInColumn(col - 1, row)) side = TREE_SIDE;
            if (!treeInColumn(col + 1, row)) rightSide = TREE_SIDE;
            if (!treeInRow(col, row - 1)) head = TREE_TOP;
            if (!treeInRow(col, row + 1)) foot = TREE_BOTTOM;
        }
        return left < x + res - rightSide && right > x + side
                && top < y + res - foot && bottom > y + head;
    }

    private boolean treeInColumn(int col, int row){
        return isTree(col, row - 1) || isTree(col, row) || isTree(col, row + 1);
    }
    private boolean treeInRow(int col, int row){
        return isTree(col - 1, row) || isTree(col, row) || isTree(col + 1, row);
    }
    private boolean isTree(int col, int row){
        int[][] map = tileManager.getMapNumber();
        return col >= 0 && row >= 0 && col < map.length && row < map[col].length && map[col][row] == TREE_TILE;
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
