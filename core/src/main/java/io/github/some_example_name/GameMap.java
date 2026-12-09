package io.github.some_example_name;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import com.badlogic.gdx.utils.Json;

public class GameMap {
    public static final int TOTAL_FLOORS = 20;
    private final List<List<MapNode>> floors = new ArrayList<>();
    private final Random random = new Random();
    private MapNode currentNode;
    public GameMap() {
        this(true);
    }
    private GameMap(boolean generate) {
        if (generate) {
            generateMap();
        }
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


    // Convert the current map into JSON for saving.
    public String saveMap() {
        GameMapSaveData data = new GameMapSaveData();
        data.currentFloor = currentNode.getFloor();
        data.currentNodeNumber = currentNode.getNodeNumber();
        // Save every node on every floor.
        for (List<MapNode> floor : floors) {
            for (MapNode node : floor) {
                GameMapSaveData.NodeData nodeData =
                    new GameMapSaveData.NodeData();
                nodeData.floor = node.getFloor();
                nodeData.nodeNumber = node.getNodeNumber();
                nodeData.type = node.getType().name();
                nodeData.x = node.getX();
                nodeData.y = node.getY();
                nodeData.visited = node.isVisited();
                nodeData.completed = node.isCompleted();
                data.nodes.add(nodeData);
                // Save every connection using floor/node numbers.
                for (MapNode connected : node.getConnectedNodes()) {
                    GameMapSaveData.ConnectionData connection =
                        new GameMapSaveData.ConnectionData();

                    connection.fromFloor = node.getFloor();
                    connection.fromNode = node.getNodeNumber();
                    connection.toFloor = connected.getFloor();
                    connection.toNode = connected.getNodeNumber();

                    data.connections.add(connection);
                }
            }
        }
        Json json = new Json();
        return json.toJson(data);
    }

    // Reconstruct a map from previously saved JSON.
    public static GameMap loadMap(String saveData) {
        Json json = new Json();
        GameMapSaveData data =
            json.fromJson(GameMapSaveData.class, saveData);
        if (data == null || data.nodes == null || data.nodes.isEmpty()) {
            throw new IllegalArgumentException("Invalid saved map data.");
        }
        GameMap map = new GameMap(false);
        // Recreate the floors and nodes.
        for (GameMapSaveData.NodeData nodeData : data.nodes) {
            while (map.floors.size() <= nodeData.floor) {
                map.floors.add(new ArrayList<>());
            }
            MapNode node = new MapNode(
                nodeData.floor,
                nodeData.nodeNumber,
                MapNode.NodeType.valueOf(nodeData.type),
                nodeData.x,
                nodeData.y
            );
            node.restoreState(nodeData.visited, nodeData.completed);
            map.floors.get(nodeData.floor).add(node);
        }
        // Recreate all connections.
        for (GameMapSaveData.ConnectionData connection : data.connections) {
            MapNode from = map.findNode(
                connection.fromFloor,
                connection.fromNode
            );
            MapNode to = map.findNode(
                connection.toFloor,
                connection.toNode
            );
            if (from == null || to == null) {
                throw new IllegalArgumentException(
                    "Saved map contains an invalid connection."
                );
            }
            from.connectTo(to);
        }
        // Restore the player's current position.
        map.currentNode = map.findNode(
            data.currentFloor,
            data.currentNodeNumber
        );
        if (map.currentNode == null) {
            throw new IllegalArgumentException(
                "Saved current map node could not be found."
            );
        }
        return map;
    }
    // Find a node using its floor and node number.
    private MapNode findNode(int floor, int nodeNumber) {
        if (floor < 0 || floor >= floors.size()) {
            return null;
        }
        for (MapNode node : floors.get(floor)) {

            if (node.getNodeNumber() == nodeNumber) {
                return node;
            }
        }
        return null;
    }

}
