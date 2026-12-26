package dao;

import model.City;
import model.Client;
import model.Property;
import model.PropertyStatus;
import model.PropertyType;
import database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PropertyDao {
    private static final String SELECT = """
            SELECT p.*, EXISTS (
                SELECT 1 FROM rentals r WHERE r.property_id = p.id AND r.active
                AND CURRENT_DATE BETWEEN r.start_date AND r.end_date
            ) AS occupied, c.name AS city_name, o.first_name, o.last_name
            FROM properties p
            JOIN cities c ON p.city_id = c.id
            JOIN clients o ON p.owner_id = o.id
            WHERE p.active
            """;

    public List<Property> findActive() throws SQLException {
        List<Property> properties = new ArrayList<>();
        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement = connection.prepareStatement(SELECT + " ORDER BY p.id DESC");
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                properties.add(readProperty(rows));
            }
        }
        return properties;
    }

    public Property findById(int id) throws SQLException {
        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement = connection.prepareStatement(SELECT + " AND p.id = ?")) {
            statement.setInt(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? readProperty(rows) : null;
            }
        }
    }

    public boolean hasActiveProperties(Connection connection, int cityId) throws SQLException {
        return hasActiveReference(connection, "SELECT 1 FROM properties WHERE city_id = ? AND active LIMIT 1", cityId);
    }

    public boolean hasActivePropertiesForOwner(Connection connection, int ownerId) throws SQLException {
        return hasActiveReference(connection, "SELECT 1 FROM properties WHERE owner_id = ? AND active LIMIT 1", ownerId);
    }

    private boolean hasActiveReference(Connection connection, String sql, int id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next();
            }
        }
    }

    public void insert(Property property) throws SQLException {
        String sql = """
                INSERT INTO properties (title, description, address, city_id, floor, unit, price, maintenance_fee,
                                        rooms, bedrooms, bathrooms, parking, property_type, owner_id)
                SELECT ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?
                WHERE EXISTS (SELECT 1 FROM cities c CROSS JOIN clients o
                              WHERE c.id = ? AND c.active AND o.id = ? AND o.active FOR SHARE)
                """;
        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindFields(statement, property);
            statement.setInt(15, property.getCity().getId());
            statement.setInt(16, property.getOwner().getId());
            if (statement.executeUpdate() != 1) {
                throw new IllegalArgumentException("Seleccioná una ciudad y un propietario activos.");
            }
        }
    }

    public boolean update(Property property) throws SQLException {
        String sql = """
                UPDATE properties SET title = ?, description = ?, address = ?, city_id = ?, floor = ?, unit = ?,
                    price = ?, maintenance_fee = ?, rooms = ?, bedrooms = ?, bathrooms = ?, parking = ?,
                    property_type = ?, owner_id = ?
                WHERE id = ? AND active
                  AND EXISTS (SELECT 1 FROM cities c CROSS JOIN clients o
                              WHERE c.id = ? AND c.active AND o.id = ? AND o.active FOR SHARE)
                """;
        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindFields(statement, property);
            statement.setInt(15, property.getId());
            statement.setInt(16, property.getCity().getId());
            statement.setInt(17, property.getOwner().getId());
            return statement.executeUpdate() == 1;
        }
    }

    private void bindFields(PreparedStatement statement, Property property) throws SQLException {
        statement.setString(1, property.getTitle());
        statement.setString(2, property.getDescription());
        statement.setString(3, property.getAddress());
        statement.setInt(4, property.getCity().getId());
        statement.setString(5, property.getFloor());
        statement.setString(6, property.getUnit());
        statement.setBigDecimal(7, property.getPrice());
        statement.setBigDecimal(8, property.getMaintenanceFee());
        statement.setInt(9, property.getRooms());
        statement.setInt(10, property.getBedrooms());
        statement.setInt(11, property.getBathrooms());
        statement.setBoolean(12, property.isParking());
        statement.setString(13, property.getPropertyType().name());
        statement.setInt(14, property.getOwner().getId());
    }

    private Property readProperty(ResultSet row) throws SQLException {
        City city = new City();
        city.setId(row.getInt("city_id"));
        city.setName(row.getString("city_name"));

        Client owner = new Client();
        owner.setId(row.getInt("owner_id"));
        owner.setFirstName(row.getString("first_name"));
        owner.setLastName(row.getString("last_name"));

        Property property = new Property();
        property.setId(row.getInt("id"));
        property.setTitle(row.getString("title"));
        property.setDescription(row.getString("description"));
        property.setAddress(row.getString("address"));
        property.setCity(city);
        property.setFloor(row.getString("floor"));
        property.setUnit(row.getString("unit"));
        property.setPrice(row.getBigDecimal("price"));
        property.setMaintenanceFee(row.getBigDecimal("maintenance_fee"));
        property.setRooms(row.getInt("rooms"));
        property.setBedrooms(row.getInt("bedrooms"));
        property.setBathrooms(row.getInt("bathrooms"));
        property.setParking(row.getBoolean("parking"));
        property.setPropertyType(PropertyType.valueOf(row.getString("property_type")));
        property.setStatus(row.getBoolean("occupied") ? PropertyStatus.RENTED
                : PropertyStatus.valueOf(row.getString("status")));
        property.setOwner(owner);
        property.setCreatedAt(row.getObject("created_at", LocalDateTime.class));
        return property;
    }
}
