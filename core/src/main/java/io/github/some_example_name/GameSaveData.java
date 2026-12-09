package io.github.some_example_name;

import com.badlogic.gdx.utils.Json;

public class GameSaveData {
    // Character information
    public String characterName;
    public int characterClassId;
    public String gender;
    public int level;
    public int health;
    public int maxHealth;
    public int statPoints;
    public int totalHealing;
    // Inventory and map information
    public String inventoryData;
    public String mapData;
    public GameSaveData() {
    }
    // Collect everything from the current game
    public static GameSaveData create(Character player, GameMap gameMap) {
        GameSaveData data = new GameSaveData();
        data.characterName = player.getName();
        data.characterClassId = player.getCharacterClass().getId();
        data.gender = player.getGender().name();
        data.level = player.getLevel();
        data.health = player.getHealth();
        data.maxHealth = player.getMaxHealth();
        data.statPoints = player.statPoints;
        data.totalHealing = player.getTotalHealing();
        data.inventoryData = player.getInventory().saveInventory();
        data.mapData = gameMap.saveMap();
        return data;
    }
    // Convert save information into JSON
    public String toJson() {
        Json json = new Json();
        return json.toJson(this);
    }
    // Convert JSON back into save information
    public static GameSaveData fromJson(String saveData) {
        Json json = new Json();
        return json.fromJson(GameSaveData.class, saveData);
    }
    // Restore inventory
    public Inventory restoreInventory() {
        Inventory inventory = new Inventory();
        inventory.loadInventory(inventoryData);
        return inventory;
    }
    // Restore map
    public GameMap restoreMap() {
        return GameMap.loadMap(mapData);
    }
    //restore character

    public Character restoreCharacter() {
        // Recreate the correct character class using its database ID
        CharacterClass restoredClass =
            CharacterClass.fromId(characterClassId);
        // Restore gender
        Gender restoredGender = Gender.valueOf(gender);
        // Restore inventory
        Inventory restoredInventory = restoreInventory();
        // Recreate the character with saved stats
        return new Character(
            characterName,
            restoredClass,
            restoredGender,
            level,
            maxHealth,
            health,
            statPoints,
            totalHealing,
            restoredInventory
        );
    }


}
