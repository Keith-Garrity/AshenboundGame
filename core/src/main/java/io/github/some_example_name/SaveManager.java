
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
    // Load the JSON data from a selected slot.
    public String loadGame(int playerID, int slotNumber)
        throws SQLException {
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

    // Check whether a slot contains a save.
    public boolean slotExists(int playerID, int slotNumber)
        throws SQLException {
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
}
