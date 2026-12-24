package dao;

import model.City;
import model.Province;
import database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CityDao {
    public List<City> findActive() throws SQLException {
        String sql = """
                SELECT c.id, c.name, p.id AS province_id, p.name AS province_name
                FROM cities c
                JOIN provinces p ON p.id = c.province_id
                WHERE c.active AND p.active
                ORDER BY p.name, c.name
                """;
        List<City> cities = new ArrayList<>();
        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                Province province = new Province();
                province.setId(rows.getInt("province_id"));
                province.setName(rows.getString("province_name"));

                City city = new City();
                city.setId(rows.getInt("id"));
                city.setName(rows.getString("name"));
                city.setProvince(province);
                cities.add(city);
            }
        }
        return cities;
    }

    public boolean insert(String name, int provinceId) throws SQLException {
        String sql = """
                INSERT INTO cities (name, province_id)
                SELECT ?, id FROM provinces WHERE id = ? AND active FOR SHARE
                """;
        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setInt(2, provinceId);
            return statement.executeUpdate() == 1;
        }
    }

    public boolean rename(int id, String name) throws SQLException {
        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE cities SET name = ? WHERE id = ? AND active")) {
            statement.setString(1, name);
            statement.setInt(2, id);
            return statement.executeUpdate() == 1;
        }
    }

    public boolean deactivate(Connection connection, int id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE cities SET active = FALSE WHERE id = ? AND active")) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }

    public boolean hasActiveCities(Connection connection, int provinceId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT 1 FROM cities WHERE province_id = ? AND active LIMIT 1")) {
            statement.setInt(1, provinceId);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next();
            }
        }
    }
}
