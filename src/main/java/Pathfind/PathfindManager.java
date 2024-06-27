package Pathfind;

import CoordinateToDraw.Coordinate;
import CoordinateToDraw.Entities.InteractiveTile.InteractiveTile;
import CoordinateToDraw.Events.EventTile;
import Map.Tiles.Tiles;
import enums.Resolutions;
import org.example.gra.GameScene;

import java.util.PriorityQueue;
import java.util.Queue;

public class PathfindManager {
    private final int res = Resolutions.TileSize.getValue();
    private final GameScene scene;
    private Node[][] map;
    private Node start, end, current;
    private int step ;
    private final Queue<Node> queue = new PriorityQueue<>();

    public PathfindManager(GameScene scene) {
        this.scene = scene;
        map = new Node[scene.getWorldRow()][scene.getWorldCol()];
    }

    private void clear(){
        for (int i = 0; i < scene.getWorldRow(); i++)
            for (int j = 0; j <scene.getWorldCol();j++)
                map[i][j] = new Node(i,j,checkTileColision(i,j));

        queue.clear();
        step = 0;
    }

    private boolean checkTileColision(int X,int Y){
        boolean collision = false;
        Tiles tile = scene.getTileManager().getTiles()[scene.getTileManager().getMapNumber()[X][Y]];
        collision |= tile.Colision();

        for (Coordinate c : scene.getCoordinates()){
            if (c instanceof InteractiveTile || c instanceof EventTile)
                collision |= c.getWorldX()/res == X && c.getWorldY()/res == Y;
        }

        return collision;
    }

    public void setNodes(int startX,int startY,int endX,int endY){
        clear();
        start = current = map[startX][startY];
        end = map[endX][endY];
        queue.add(start);

        
    }

    private void setCost(Node node){
        int GdistX = Math.abs(node.getX() - start.getX());
        int GdistY = Math.abs(node.getY() - start.getY());
        int HdistX = Math.abs(node.getX() - end.getX());
        int HdistY = Math.abs(node.getY() - end.getY());

        node.setCost(GdistX + GdistY,HdistY + HdistX);
    }
}
