
package io.github.some_example_name;
import com.badlogic.gdx.utils.Json;

public class GameSaveData {
    // Character information
    public String characterName;
    public String characterClass;
    public String gender;
    public int level;
    public int health;
    public int maxHealth;
    public int statPoints;
    // Inventory and map JSON
    public String inventoryData;
    public String mapData;
    // Required empty constructor for JSON loading
    public GameSaveData() {
    }
    // Build a complete save object
    public static GameSaveData create(
        String characterName,
        String characterClass,
        String gender,
        int level,
        int health,
        int maxHealth,
        int statPoints,
        Inventory inventory,
        GameMap gameMap) {
        GameSaveData data = new GameSaveData();

        data.characterName = characterName;
        data.characterClass = characterClass;
        data.gender = gender;
        data.level = level;
        data.health = health;
        data.maxHealth = maxHealth;
        data.statPoints = statPoints;
        data.inventoryData = inventory.saveInventory();
        data.mapData = gameMap.saveMap();
        return data;
    }
    // Convert the complete save object into JSON
    public String toJson() {
        Json json = new Json();
        return json.toJson(this);
    }
    // Rebuild a save object from JSON
    public static GameSaveData fromJson(String saveData) {
        Json json = new Json();
        return json.fromJson(GameSaveData.class, saveData);
    }
    // Restore inventory and map from this save
    public Inventory restoreInventory() {
        Inventory inventory = new Inventory();
        inventory.loadInventory(inventoryData);
        return inventory;
    }
    public GameMap restoreMap() {
        return GameMap.loadMap(mapData);
    }
}
