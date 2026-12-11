
package io.github.some_example_name;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SaveManager {
    private static final String URL =
        "jdbc:mysql://localhost:3306/rpg_game";
    private static final String USER =
        System.getenv("ASHENBOUND_DB_USER");
    private static final String PASSWORD =
        System.getenv("ASHENBOUND_DB_PASSWORD");
    private Connection connect() throws SQLException {
        if (USER == null || PASSWORD == null) {
            throw new SQLException("Database credentials are missing.");
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Create a default settings record and return its generated ID.
    public int createDefaultSettings() throws SQLException {

        String sql = "INSERT INTO GameSettings () VALUES ()";

        try (Connection connection = connect();
             PreparedStatement statement =
                 connection.prepareStatement(
                     sql,
                     java.sql.Statement.RETURN_GENERATED_KEYS
                 )) {

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        throw new SQLException("Could not create settings record.");
    }
    // Create a player profile and return its generated PlayerID.
    public int createPlayer() throws SQLException {
        int settingsID = createDefaultSettings();
        String sql =
            "INSERT INTO PlayerData (SettingsID) VALUES (?)";
        try (Connection connection = connect();
             PreparedStatement statement =
                 connection.prepareStatement(
                     sql,
                     java.sql.Statement.RETURN_GENERATED_KEYS
                 )) {
            statement.setInt(1, settingsID);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Could not create player record.");
    }
    public int getOrCreatePlayer() throws SQLException {
        int existingPlayerID = getMostRecentPlayerID();
        if (existingPlayerID != -1) {
            return existingPlayerID;
        }
        return createPlayer();
    }
    public int createCharacter(int classType) throws SQLException {
        String sql =
            "INSERT INTO `Character` (ClassType) VALUES (?)";
        try (Connection connection = connect();
             PreparedStatement statement =
                 connection.prepareStatement(
                     sql,
                     java.sql.Statement.RETURN_GENERATED_KEYS
                 )) {
            statement.setInt(1, classType);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Could not create character record.");
    }
    public int createRun(int playerID, int characterID) throws SQLException {
        String sql =
            "INSERT INTO Run (PlayerID, CharacterID, StartTime) " +
                "VALUES (?, ?, CURRENT_TIMESTAMP)";
        try (Connection connection = connect();
             PreparedStatement statement =
                 connection.prepareStatement(
                     sql,
                     java.sql.Statement.RETURN_GENERATED_KEYS
                 )) {
            statement.setInt(1, playerID);
            statement.setInt(2, characterID);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Could not create run record.");
    }
    // Find the first available save slot.
    // Returns 1, 2, or 3. Returns -1 if all slots are occupied.
    public int getNextAvailableSlot(int playerID) throws SQLException {
        for (int slot = 1; slot <= 3; slot++) {
            if (!slotExists(playerID, slot)) {
                return slot;
            }
        }
        return -1;
    }
    // Automatically save in the next available slot.
    public int saveToNextAvailableSlot(
        int playerID,
        int runID,
        int currentFloor,
        int currentMap,
        String saveData) throws SQLException {
        int slotNumber = getNextAvailableSlot(playerID);
        // All three slots are occupied.
        if (slotNumber == -1) {
            return -1;
        }
        saveGame(
            playerID,
            runID,
            slotNumber,
            currentFloor,
            currentMap,
            saveData
        );
        return slotNumber;
    }
    // Save or overwrite one of the player's three slots.
    public void saveGame(
        int playerID,
        int runID,
        int slotNumber,
        int currentFloor,
        int currentMap,
        String saveData
    ) throws SQLException {
        if (slotNumber < 1 || slotNumber > 3) {
            throw new IllegalArgumentException(
                "Slot number must be 1, 2, or 3."
            );
        }
        String sql =
            "INSERT INTO SaveGame " +
                "(PlayerID, RunID, SlotNumber, CurrentFloor, CurrentMap, SaveData) " +
                "VALUES (?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE " +
                "RunID = VALUES(RunID), " +
                "CurrentFloor = VALUES(CurrentFloor), " +
                "CurrentMap = VALUES(CurrentMap), " +
                "SaveData = VALUES(SaveData), " +
                "SaveTime = CURRENT_TIMESTAMP";
        try (Connection connection = connect();
             PreparedStatement statement =
                 connection.prepareStatement(sql)) {
            statement.setInt(1, playerID);
            statement.setInt(2, runID);
            statement.setInt(3, slotNumber);
            statement.setInt(4, currentFloor);
            if (currentMap <= 0) {
                statement.setNull(5, java.sql.Types.INTEGER);
            } else {
                statement.setInt(5, currentMap);
            }
            statement.setString(6, saveData);
            statement.executeUpdate();
        }
    }
    private void validateSlot(int slotNumber) {
        if (slotNumber < 1 || slotNumber > 3) {
            throw new IllegalArgumentException(
                "Slot number must be 1, 2, or 3."
            );
        }
    }
    // Load the JSON data from a selected slot.
    public String loadGame(int playerID, int slotNumber)
        throws SQLException {
        validateSlot(slotNumber);
        String sql =
            "SELECT SaveData FROM SaveGame " +
                "WHERE PlayerID = ? AND SlotNumber = ?";
        try (Connection connection = connect();
             PreparedStatement statement =
                 connection.prepareStatement(sql)) {
            statement.setInt(1, playerID);
            statement.setInt(2, slotNumber);
            try (ResultSet results = statement.executeQuery()) {
                if (results.next()) {
                    return results.getString("SaveData");
                }
            }
        }

        return null;
    }
    public int getRunID(int playerID, int slotNumber)
        throws SQLException {
        validateSlot(slotNumber);
        String sql =
            "SELECT RunID FROM SaveGame " +
                "WHERE PlayerID = ? AND SlotNumber = ?";
        try (Connection connection = connect();
             PreparedStatement statement =
                 connection.prepareStatement(sql)) {
            statement.setInt(1, playerID);
            statement.setInt(2, slotNumber);
            try (ResultSet results = statement.executeQuery()) {
                if (results.next()) {
                    return results.getInt("RunID");
                }
            }
        }

        return -1;
    }
    public int getMostRecentPlayerID() throws SQLException {
        String sql = "SELECT MAX(PlayerID) AS PlayerID FROM PlayerData";
        try (Connection connection = connect();
             PreparedStatement statement =
                 connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            if (results.next()) {
                int id = results.getInt("PlayerID");
                if (results.wasNull()) {
                    return -1;
                }
                return id;
            }
            return -1;
        }
    }
    // Check whether a slot contains a save.
    public boolean slotExists(int playerID, int slotNumber)
        throws SQLException {
        validateSlot(slotNumber);
        String sql =
            "SELECT SaveID FROM SaveGame " +
                "WHERE PlayerID = ? AND SlotNumber = ?";
        try (Connection connection = connect();
             PreparedStatement statement =
                 connection.prepareStatement(sql)) {
            statement.setInt(1, playerID);
            statement.setInt(2, slotNumber);
            try (ResultSet results = statement.executeQuery()) {
                return results.next();
            }
        }
    }

    // Delete a selected save slot.
    public void deleteSave(int playerID, int slotNumber)
        throws SQLException {
        validateSlot(slotNumber);
        String sql =
            "DELETE FROM SaveGame " +
                "WHERE PlayerID = ? AND SlotNumber = ?";
        try (Connection connection = connect();
             PreparedStatement statement =
                 connection.prepareStatement(sql)) {
            statement.setInt(1, playerID);
            statement.setInt(2, slotNumber);
            statement.executeUpdate();
        }
    }
    // Get a readable description for the load screen.
    public String getSlotDescription(int playerID, int slotNumber)
        throws SQLException {
        validateSlot(slotNumber);
        String sql =
            "SELECT c.Level, s.CurrentFloor, s.SaveTime " +
                "FROM SaveGame s " +
                "JOIN Run r ON s.RunID = r.RunID " +
                "JOIN `Character` c ON r.CharacterID = c.CharacterID " +
                "WHERE s.PlayerID = ? AND s.SlotNumber = ?";
        try (Connection connection = connect();
             PreparedStatement statement =
                 connection.prepareStatement(sql)) {
            statement.setInt(1, playerID);
            statement.setInt(2, slotNumber);
            try (ResultSet results = statement.executeQuery()) {
                if (results.next()) {
                    return "Level " + results.getInt("Level")
                        + " | Floor " + (results.getInt("CurrentFloor") + 1)
                        + " | Saved " + results.getTimestamp("SaveTime");
                }
            }
        }
        return "Empty Slot";
    }
    public void completeRun(int runID, int playerID, long completionTime) {
        String updateRun =
            "UPDATE Run SET EndTime = NOW(), Result = ?, SpeedRunTime = ? WHERE RunID = ?";
        String updateBestTime =
            "UPDATE PlayerData SET BestTime = ? " +
                "WHERE PlayerID = ? AND (BestTime IS NULL OR BestTime = 0 OR BestTime > ?)";
        try (Connection conn = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/rpg_game",
            System.getenv("ASHENBOUND_DB_USER"),
            System.getenv("ASHENBOUND_DB_PASSWORD"))) {
            // Update the completed run
            try (PreparedStatement stmt = conn.prepareStatement(updateRun)) {
                stmt.setString(1, "Victory");
                stmt.setLong(2, completionTime);
                stmt.setInt(3, runID);
                stmt.executeUpdate();
            }
            // Update the player's best time if this run is faster
            try (PreparedStatement stmt = conn.prepareStatement(updateBestTime)) {
                stmt.setLong(1, completionTime);
                stmt.setInt(2, playerID);
                stmt.setLong(3, completionTime);
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
