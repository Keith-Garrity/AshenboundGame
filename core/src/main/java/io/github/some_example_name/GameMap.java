package io.github.some_example_name;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameMap {
    public static final int TOTAL_FLOORS = 20;
    private final List<List<MapNode>> floors = new ArrayList<>();
    private final Random random = new Random();
    private MapNode currentNode;
    public GameMap() {
        generateMap();
    }

    private void generateMap() {
        floors.clear();
        // Floor 0: Starting location
        List<MapNode> startFloor = new ArrayList<>();
        MapNode start = new MapNode(
            0, 0,
            MapNode.NodeType.START,
            960, 110
        );
        start.visit();
        start.complete();
        startFloor.add(start);
        floors.add(startFloor);
        // Floors 1-18: Random encounters and branching paths
        for (int floor = 1; floor < TOTAL_FLOORS - 1; floor++) {
            List<MapNode> floorNodes = new ArrayList<>();
            int nodeCount = 2 + random.nextInt(3);
            for (int i = 0; i < nodeCount; i++) {
                MapNode.NodeType type = generateNodeType();
                float x = 600 + (i * (720f / Math.max(1, nodeCount - 1)));
                x += random.nextInt(81) - 40;
                float y = 110 + floor * 43;
                MapNode node = new MapNode(
                    floor, i, type, x, y
                );
                floorNodes.add(node);
            }
            floors.add(floorNodes);
        }
        // Floor 19: Final boss
        List<MapNode> bossFloor = new ArrayList<>();
        MapNode boss = new MapNode(
            TOTAL_FLOORS - 1,
            0,
            MapNode.NodeType.BOSS,
            960, 927
        );
        bossFloor.add(boss);
        floors.add(bossFloor);
        // Connect each floor to the next floor
        generateConnections();
        currentNode = start;
    }
    private MapNode.NodeType generateNodeType() {
        int choice = random.nextInt(100);
        if (choice < 55) {
            return MapNode.NodeType.ENEMY;
        } else if (choice < 70) {
            return MapNode.NodeType.ELITE;
        } else if (choice < 85) {
            return MapNode.NodeType.REST;
        } else {
            return MapNode.NodeType.RANDOM;
        }
    }
    private void generateConnections() {
        for (int floor = 0; floor < TOTAL_FLOORS - 1; floor++) {
            List<MapNode> currentFloor = floors.get(floor);
            List<MapNode> nextFloor = floors.get(floor + 1);
            // Give every current node at least one connection forward
            for (MapNode node : currentFloor) {
                MapNode next = nextFloor.get(
                    random.nextInt(nextFloor.size())
                );
                node.connectTo(next);
            }
            // Make sure every next-floor node can be reached
            for (MapNode node : nextFloor) {
                MapNode previous = currentFloor.get(
                    random.nextInt(currentFloor.size())
                );
                previous.connectTo(node);
            }
            // Add some extra branching connections
            for (MapNode node : currentFloor) {
                if (random.nextBoolean()) {
                    MapNode extra = nextFloor.get(
                        random.nextInt(nextFloor.size())
                    );
                    node.connectTo(extra);
                }
            }
        }
    }
    public List<MapNode> getAvailableNodes() {
        List<MapNode> available = new ArrayList<>();
        if (currentNode == null || !currentNode.isCompleted()) {
            return available;
        }
        for (MapNode node : currentNode.getConnectedNodes()) {
            if (node.isAvailable()) {
                available.add(node);
            }
        }
        return available;
    }
    public boolean selectNode(MapNode node) {
        if (node == null || !currentNode.isCompleted()) {
            return false;
        }
        if (!currentNode.getConnectedNodes().contains(node)) {
            return false;
        }
        if (!node.isAvailable()) {
            return false;
        }
        currentNode = node;
        currentNode.visit();
        return true;
    }
    public void completeCurrentNode() {
        if (currentNode != null) {
            currentNode.complete();
        }
    }
    public MapNode getCurrentNode() {
        return currentNode;
    }
    public List<List<MapNode>> getFloors() {
        return floors;
    }
    public int getCurrentFloor() {
        return currentNode.getFloor();
    }
    public boolean isBossFloor() {
        return currentNode.getType() == MapNode.NodeType.BOSS;
    }
}
