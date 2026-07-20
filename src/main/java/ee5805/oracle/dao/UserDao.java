package ee5805.oracle.dao;

import ee5805.oracle.config.Database;
import ee5805.oracle.model.BaziProfile;
import ee5805.oracle.model.User;
import ee5805.oracle.util.PasswordService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Optional;

public class UserDao {
    public User create(String username, String password, String birthPlace,
                       LocalDateTime birthDateTime, BaziProfile profile) throws SQLException {
        String sql = """
                INSERT INTO users
                    (username, password_hash, birth_place, birth_datetime, beijing_datetime, bazi)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, username);
            statement.setString(2, PasswordService.hash(password));
            statement.setString(3, birthPlace);
            statement.setTimestamp(4, Timestamp.valueOf(birthDateTime));
            statement.setTimestamp(5, Timestamp.valueOf(profile.beijingDateTime().toLocalDateTime()));
            statement.setString(6, profile.bazi());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("User was created without an id");
                }
                return new User(keys.getLong(1), username, birthPlace, birthDateTime,
                        profile.beijingDateTime(), profile.bazi());
            }
        }
    }

    public Optional<User> authenticate(String username, String password) throws SQLException {
        String sql = """
                SELECT id, username, password_hash, birth_place, birth_datetime, beijing_datetime, bazi
                FROM users WHERE username = ?
                """;
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next() || !PasswordService.matches(password, result.getString("password_hash"))) {
                    return Optional.empty();
                }
                return Optional.of(map(result));
            }
        }
    }

    private User map(ResultSet result) throws SQLException {
        Object beijingValue = result.getObject("beijing_datetime");
        OffsetDateTime beijingDateTime = beijingValue instanceof OffsetDateTime offset
                ? offset
                : result.getTimestamp("beijing_datetime").toLocalDateTime().atOffset(java.time.ZoneOffset.ofHours(8));
        return new User(
                result.getLong("id"),
                result.getString("username"),
                result.getString("birth_place"),
                result.getTimestamp("birth_datetime").toLocalDateTime(),
                beijingDateTime,
                result.getString("bazi"));
    }
}
