package io.github.some_example_name;

import java.util.ArrayList;
import java.util.List;
public class GameMapSaveData {
    public int currentFloor;
    public int currentNodeNumber;
    public List<NodeData> nodes = new ArrayList<>();
    public List<ConnectionData> connections = new ArrayList<>();
    public static class NodeData {
        public int floor;
        public int nodeNumber;
        public String type;
        public float x;
        public float y;
        public boolean visited;
        public boolean completed;
    }
    public static class ConnectionData {
        public int fromFloor;
        public int fromNode;
        public int toFloor;
        public int toNode;
    }
}
