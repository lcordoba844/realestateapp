package dao;

import model.User;
import model.UserRole;
import database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDao {
    public User findByEmail(String email) throws SQLException {
        String sql = "SELECT id, email, password_hash, role, active FROM users WHERE email = ?";
        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return new User(result.getInt("id"), result.getString("email"),
                            result.getString("password_hash"), UserRole.valueOf(result.getString("role")),
                            result.getBoolean("active"));
                }
                return null;
            }
        }
    }
}
