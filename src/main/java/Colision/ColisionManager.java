package Colision;

import CoordinateToDraw.Entities.Entity;
import CoordinateToDraw.Objects.DefaultObject;
import Tiles.TileManager;
import enums.DirectionEnum;
import enums.Resolutions;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

public class ColisionManager {
    GameScene scene;
    TileManager tileManager;
    public ColisionManager(GameScene scene, TileManager tileManager) {
        this.scene = scene;
        this.tileManager = tileManager;
    }

    public void checkTile(Entity entity){
        int entityLeftWorldX = (int) (entity.getWorldX() + entity.getEntityColision().getX());
        int entityRightWorldX = (int) (entityLeftWorldX + entity.getEntityColision().getWidth());
        int entityTopWorldY = (int) (entity.getWorldY() + entity.getEntityColision().getY());
        int entityDownWorldY = (int) (entityTopWorldY + entity.getEntityColision().getHeight());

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
    public int checkObject(Entity entity,boolean player){

        double entityX =  (entity.getWorldX() + entity.getEntityColision().getX());
        double entityWidth = (entity.getEntityColision().getWidth());
        double entityY =  (entity.getWorldY() + entity.getEntityColision().getY());
        double entityHeight =  (entity.getEntityColision().getHeight());

        Rectangle entityArea = new Rectangle(entityX,entityY,entityWidth,entityHeight);

        for(int i =0;i<scene.getObjects().size();i++){
            DefaultObject object = scene.getObjects().get(i);

            double objectX =object.getWorldX() + object.getObjectColision().getX();
            double objectY =object.getWorldY() + object.getObjectColision().getY();
            double objectWidth = object.getObjectColision().getWidth();
            double objectHeight = object.getObjectColision().getHeight();

           if(entityArea.intersects(objectX,objectY,objectWidth,objectHeight)){
               if (object.getCollision())
                   entity.setColision(true);
               if (player)
                   return i;
           }
        }

        return 999;
    }

    public int checkEntity(Entity entity){
        int entityX = (int) (entity.getWorldX() + entity.getEntityColision().getX());
        int entityWidth = (int) (entity.getEntityColision().getWidth());
        int entityY = (int) (entity.getWorldY() + entity.getEntityColision().getY());
        int entityHeight = (int) (entity.getEntityColision().getHeight());

        Rectangle entityArea = new Rectangle(entityX,entityY,entityWidth,entityHeight);

        for(int i = 0; i<scene.getEntities().size(); i++){
            Entity otherEntity = scene.getEntities().get(i);
            if (otherEntity == entity )
                continue;

            double otherEntityX =otherEntity.getWorldX() + otherEntity.getEntityColision().getX();
            double otherEntityY =otherEntity.getWorldY() + otherEntity.getEntityColision().getY();
            double otherEntityWidth = otherEntity.getEntityColision().getWidth();
            double otherEntityHeight = otherEntity.getEntityColision().getHeight();

            if(entityArea.intersects(otherEntityX,otherEntityY,otherEntityWidth,otherEntityHeight)){
                if (otherEntity.ColisionWithOtherEntities())
                    entity.setColision(true);

                return i;
            }
        }

        return 999;
    }
}
