package io.github.some_example_name;

import java.util.ArrayList;
import java.util.List;

public class MapNode {
    public enum NodeType {
        START,
        ENEMY,
        ELITE,
        REST,
        RANDOM,
        BOSS
    }
    private final int floor;
    private final int nodeNumber;
    private final NodeType type;
    private final float x;
    private final float y;
    private final List<MapNode> connectedNodes = new ArrayList<>();
    private boolean visited = false;
    private boolean completed = false;

    public MapNode(int floor, int nodeNumber, NodeType type, float x, float y) {
        this.floor = floor;
        this.nodeNumber = nodeNumber;
        this.type = type;
        this.x = x;
        this.y = y;
    }
    public void connectTo(MapNode node) {
        if (!connectedNodes.contains(node)) {
            connectedNodes.add(node);
        }
    }
    public void visit() {
        visited = true;
    }
    public void complete() {
        completed = true;
    }
    public int getFloor() {
        return floor;
    }
    public int getNodeNumber() {
        return nodeNumber;
    }
    public NodeType getType() {
        return type;
    }
    public float getX() {
        return x;
    }
    public float getY() {
        return y;
    }
    public List<MapNode> getConnectedNodes() {
        return connectedNodes;
    }
    public boolean isVisited() {
        return visited;
    }
    public boolean isCompleted() {
        return completed;
    }
    public boolean isAvailable() {
        return !visited;
    }
    public void restoreState(boolean wasVisited, boolean wasCompleted) {
        this.visited = wasVisited;
        this.completed = wasCompleted;
    }
}
