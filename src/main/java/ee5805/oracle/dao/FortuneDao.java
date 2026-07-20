package ee5805.oracle.dao;

import ee5805.oracle.config.Database;
import ee5805.oracle.model.Fortune;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class FortuneDao {
    public Optional<Fortune> findByIndex(int index) throws SQLException {
        String sql = "SELECT `index`, fortune, poem FROM fortune WHERE `index` = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, index);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Fortune(result.getInt("index"),
                        result.getString("fortune"), result.getString("poem")));
            }
        }
    }
}
