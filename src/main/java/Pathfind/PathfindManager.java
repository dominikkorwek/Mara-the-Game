package Pathfind;

import CoordinateToDraw.Coordinate;
import CoordinateToDraw.Entities.InteractiveTile.InteractiveTile;
import CoordinateToDraw.Entities.Moving.Monsters.Monster;
import CoordinateToDraw.Entities.Moving.Monsters.Player;
import CoordinateToDraw.Events.EventTile;
import Map.Tiles.TileManager;
import enums.NodeType;
import enums.Resolutions;
import org.example.gra.GameScene;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public class PathfindManager {
    private static final int[][] NEIGHBOURS = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}};

    private static final int OCCUPIED_COST = 6;
    private final int res = Resolutions.TileSize.getValue();
    private final GameScene scene;
    private final int cols, rows;
    private final Node[][] map;

    private final PriorityQueue<Node> openList = new PriorityQueue<>(
            Comparator.comparingInt(Node::getFCost).thenComparingInt(Node::getHCost));

    public PathfindManager(GameScene scene) {
        this.scene = scene;
        cols = scene.getMaxTilesWorldCol();
        rows = scene.getMaxTilesWorldCol();
        map = new Node[cols][rows];

        for (int x = 0; x < cols; x++)
            for (int y = 0; y < rows; y++)
                map[x][y] = new Node(x, y);
    }

    public List<Node> findPath(int startCol, int startRow, int goalCol, int goalRow, Coordinate self) {
        if (!inBounds(startCol, startRow) || !inBounds(goalCol, goalRow))
            return Collections.emptyList();

        prepareMap(self);
        Node start = map[startCol][startRow];
        Node goal = map[goalCol][goalRow];

        start.setNodeType(NodeType.free);
        goal.setNodeType(NodeType.free);

        start.setCost(0, heuristic(start, goal));
        start.setNodeType(NodeType.open);
        openList.add(start);

        while (!openList.isEmpty()) {
            Node current = openList.poll();

            if (current.getNodeType() == NodeType.checked)
                continue;
            current.setNodeType(NodeType.checked);

            if (current == goal)
                return buildPath(start, goal);

            for (int[] d : NEIGHBOURS) {
                int nx = current.getX() + d[0];
                int ny = current.getY() + d[1];
                if (!inBounds(nx, ny))
                    continue;

                Node neighbour = map[nx][ny];
                NodeType type = neighbour.getNodeType();
                if (type == NodeType.solid || type == NodeType.checked)
                    continue;

                int newG = current.getGCost() + 1 + neighbour.getPenalty();
                if (type == NodeType.free || newG < neighbour.getGCost()) {
                    neighbour.setParent(current);
                    neighbour.setCost(newG, heuristic(neighbour, goal));
                    neighbour.setNodeType(NodeType.open);
                    openList.add(neighbour);
                }
            }
        }
        return Collections.emptyList();
    }

    private int heuristic(Node a, Node b) {
        return Math.abs(a.getX() - b.getX()) + Math.abs(a.getY() - b.getY());
    }

    private List<Node> buildPath(Node start, Node goal) {
        List<Node> path = new ArrayList<>();
        for (Node n = goal; n != start; n = n.getParent())
            path.add(n);
        Collections.reverse(path);
        return path;
    }

    private void prepareMap(Coordinate self) {
        openList.clear();
        TileManager tm = scene.getTileManager();

        for (int x = 0; x < cols; x++)
            for (int y = 0; y < rows; y++)
                map[x][y].reset(tm.getTiles()[tm.getMapNumber()[x][y]].Colision());

        for (Coordinate c : scene.getCoordinates()) {
            boolean blocks = (c instanceof InteractiveTile t && t.isColisionWithEntities())
                    || c instanceof EventTile;
            int x = c.getWorldX() / res;
            int y = c.getWorldY() / res;
            if (blocks && inBounds(x, y))
                map[x][y].setNodeType(NodeType.solid);

            if (c instanceof Monster other && !(c instanceof Player) && c != self) {
                int ox = (int) (other.getWorldX() + other.getColisionRectange().getX()
                        + other.getColisionRectange().getWidth()/2) / res;
                int oy = (int) (other.getWorldY() + other.getColisionRectange().getY()
                        + other.getColisionRectange().getHeight()/2) / res;
                if (inBounds(ox, oy))
                    map[ox][oy].setPenalty(OCCUPIED_COST);
            }
        }
    }

    private boolean inBounds(int x, int y) {
        return x >= 0 && y >= 0 && x < cols && y < rows;
    }
}
