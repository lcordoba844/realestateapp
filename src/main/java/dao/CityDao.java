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
}
