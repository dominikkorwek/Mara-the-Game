package Pathfind;

import Map.Tiles.Tiles;
import enums.NodeType;

public class Node {
    private Node parent;
    private int X;
    private int Y;
    private int gCost;
    private int hCost;
    private int fCost;
    private NodeType nodeType;

    public Node(int x, int y, boolean collision) {
        X = x;
        Y = y;
        nodeType = collision ? NodeType.solid : NodeType.open;
    }

    public void setCost(int g, int h){
        gCost = g;
        hCost = h;
        fCost = g + h;
    }

    public int getX() {
        return X;
    }

    public int getY() {
        return Y;
    }
}
