package dao;

import database.DatabaseConnection;
import model.Province;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProvinceDao {
    public List<Province> findActive() throws SQLException {
        List<Province> provinces = new ArrayList<>();
        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT id, name FROM provinces WHERE active ORDER BY name");
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                Province province = new Province();
                province.setId(rows.getInt("id"));
                province.setName(rows.getString("name"));
                provinces.add(province);
            }
        }
        return provinces;
    }

    public void insert(String name) throws SQLException {
        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement = connection.prepareStatement("INSERT INTO provinces (name) VALUES (?)")) {
            statement.setString(1, name);
            statement.executeUpdate();
        }
    }

    public boolean rename(int id, String name) throws SQLException {
        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE provinces SET name = ? WHERE id = ? AND active")) {
            statement.setString(1, name);
            statement.setInt(2, id);
            return statement.executeUpdate() == 1;
        }
    }

    public boolean deactivate(Connection connection, int id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE provinces SET active = FALSE WHERE id = ? AND active")) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }
}
