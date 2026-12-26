package dao;

import database.DatabaseConnection;
import model.Client;
import model.Property;
import model.Rental;
import model.RentalRate;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class RentalDao {
    public List<Rental> findAll() throws SQLException {
        String sql = """
                SELECT r.*, p.title, p.address, c.first_name, c.last_name
                FROM rentals r JOIN properties p ON p.id = r.property_id
                JOIN clients c ON c.id = r.tenant_id
                WHERE r.active ORDER BY r.start_date DESC, r.id DESC
                """;
        List<Rental> rentals = new ArrayList<>();
        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                Property property = new Property();
                property.setId(rows.getInt("property_id"));
                property.setTitle(rows.getString("title"));
                property.setAddress(rows.getString("address"));
                Client tenant = new Client();
                tenant.setId(rows.getInt("tenant_id"));
                tenant.setFirstName(rows.getString("first_name"));
                tenant.setLastName(rows.getString("last_name"));
                Rental rental = new Rental();
                rental.setId(rows.getInt("id"));
                rental.setProperty(property);
                rental.setTenant(tenant);
                rental.setStartDate(rows.getObject("start_date", LocalDate.class));
                rental.setEndDate(rows.getObject("end_date", LocalDate.class));
                rentals.add(rental);
            }
        }
        return rentals;
    }

    public Integer lockAvailableProperty(Connection connection, int id) throws SQLException {
        String sql = "SELECT owner_id FROM properties WHERE id = ? AND active AND status = 'AVAILABLE' FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? rows.getInt(1) : null;
            }
        }
    }

    public boolean isActiveTenant(Connection connection, int id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT 1 FROM clients WHERE id = ? AND active FOR SHARE")) {
            statement.setInt(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next();
            }
        }
    }

    public boolean overlaps(Connection connection, Rental rental) throws SQLException {
        String sql = """
                SELECT 1 FROM rentals WHERE property_id = ? AND active
                AND start_date <= ? AND end_date >= ? LIMIT 1
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, rental.getProperty().getId());
            statement.setObject(2, rental.getEndDate());
            statement.setObject(3, rental.getStartDate());
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next();
            }
        }
    }

    public int insert(Connection connection, Rental rental) throws SQLException {
        String sql = """
                INSERT INTO rentals (property_id, tenant_id, start_date, end_date)
                VALUES (?, ?, ?, ?) RETURNING id
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, rental.getProperty().getId());
            statement.setInt(2, rental.getTenant().getId());
            statement.setObject(3, rental.getStartDate());
            statement.setObject(4, rental.getEndDate());
            try (ResultSet rows = statement.executeQuery()) {
                rows.next();
                return rows.getInt(1);
            }
        }
    }

    public List<RentalRate> findRates(Rental rental) throws SQLException {
        String sql = """
                SELECT id, effective_period, monthly_rent FROM rental_rates
                WHERE rental_id = ? AND active ORDER BY effective_period DESC
                """;
        List<RentalRate> rates = new ArrayList<>();
        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, rental.getId());
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    RentalRate rate = new RentalRate();
                    rate.setId(rows.getInt("id"));
                    rate.setRental(rental);
                    rate.setEffectivePeriod(YearMonth.from(rows.getObject("effective_period", LocalDate.class)));
                    rate.setMonthlyRent(rows.getBigDecimal("monthly_rent"));
                    rates.add(rate);
                }
            }
        }
        return rates;
    }

    public boolean insertRate(Connection connection, int rentalId, YearMonth period,
                              BigDecimal amount) throws SQLException {
        String sql = """
                INSERT INTO rental_rates (rental_id, effective_period, monthly_rent)
                SELECT id, ?, ? FROM rentals
                WHERE id = ? AND active AND start_date <= ? AND end_date >= ?
                ON CONFLICT (rental_id, effective_period) WHERE active DO NOTHING
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, period.atDay(1));
            statement.setBigDecimal(2, amount);
            statement.setInt(3, rentalId);
            statement.setObject(4, period.atEndOfMonth());
            statement.setObject(5, period.atDay(1));
            return statement.executeUpdate() == 1;
        }
    }
}
