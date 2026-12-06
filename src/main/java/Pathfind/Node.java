package Pathfind;

import enums.NodeType;

public class Node {
    private final int X;
    private final int Y;
    private Node parent;
    private int gCost;
    private int hCost;
    private int fCost;
    private int penalty;
    private NodeType nodeType = NodeType.free;

    public Node(int x, int y) {
        X = x;
        Y = y;
    }

    void reset(boolean solid) {
        parent = null;
        gCost = hCost = fCost = 0;
        penalty = 0;
        nodeType = solid ? NodeType.solid : NodeType.free;
    }

    void setCost(int g, int h) {
        gCost = g;
        hCost = h;
        fCost = g + h;
    }

    int getPenalty() {
        return penalty;
    }
    void setPenalty(int penalty) {
        this.penalty = penalty;
    }
    public int getX() {
        return X;
    }
    public int getY() {
        return Y;
    }
    int getGCost() {
        return gCost;
    }
    int getHCost() {
        return hCost;
    }
    int getFCost() {
        return fCost;
    }
    Node getParent() {
        return parent;
    }
    void setParent(Node parent) {
        this.parent = parent;
    }
    NodeType getNodeType() {
        return nodeType;
    }
    void setNodeType(NodeType nodeType) {
        this.nodeType = nodeType;
    }
}
