package ee5805.oracle.dao;

import ee5805.oracle.config.Database;
import ee5805.oracle.model.FortuneResult;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ReadingDao {
    public void save(long userId, FortuneResult result) throws SQLException {
        String sql = """
                INSERT INTO readings
                    (user_id, fortune_index, interests, language, interpretation)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            statement.setInt(2, result.fortune().index());
            statement.setString(3, result.interests());
            statement.setString(4, result.language());
            statement.setString(5, result.interpretation());
            statement.executeUpdate();
        }
    }
}
