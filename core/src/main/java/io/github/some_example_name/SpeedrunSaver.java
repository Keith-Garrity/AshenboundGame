
package io.github.some_example_name;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SpeedrunSaver {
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
    // Returns true if this run established a new record.
    public boolean submitRun(
        long timeMilliseconds,
        String characterName,
        String characterClass
    ) throws SQLException {
        if (timeMilliseconds <= 0) {
            return false;
        }
        String sql =
            "UPDATE SpeedrunRecord " +
                "SET BestTime = ?, CharacterName = ?, " +
                "CharacterClass = ?, AchievedAt = CURRENT_TIMESTAMP " +
                "WHERE RecordID = 1 " +
                "AND (BestTime IS NULL OR BestTime = 0 OR BestTime > ?)";
        try (Connection connection = connect();
             PreparedStatement statement =
                 connection.prepareStatement(sql)) {
            statement.setLong(1, timeMilliseconds);
            statement.setString(2, characterName);
            statement.setString(3, characterClass);
            statement.setLong(4, timeMilliseconds);
            return statement.executeUpdate() > 0;
        }
    }

    public long getBestTime() throws SQLException {
        String sql =
            "SELECT BestTime FROM SpeedrunRecord WHERE RecordID = 1";
        try (Connection connection = connect();
             PreparedStatement statement =
                 connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            if (results.next()) {
                long time = results.getLong("BestTime");

                return results.wasNull() ? 0 : time;
            }
        }
        return 0;
    }
    public String getRecordHolder() throws SQLException {
        String sql =
            "SELECT CharacterName, CharacterClass " +
                "FROM SpeedrunRecord WHERE RecordID = 1";
        try (Connection connection = connect();
             PreparedStatement statement =
                 connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            if (results.next()) {
                String name = results.getString("CharacterName");
                String characterClass = results.getString("CharacterClass");
                if (name == null) {
                    return "No record yet";
                }
                return name + " - " + characterClass;
            }
        }
        return "No record yet";
    }
}
