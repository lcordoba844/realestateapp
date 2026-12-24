package dao;

import database.DatabaseConnection;
import model.Client;
import model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClientDao {
    private static final String SELECT = """
            SELECT id, first_name, last_name, dni, email, phone, user_id
            FROM clients WHERE active
            """;

    public List<Client> findActive() throws SQLException {
        List<Client> clients = new ArrayList<>();
        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement = connection.prepareStatement(SELECT + " ORDER BY last_name, first_name");
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                clients.add(readClient(rows));
            }
        }
        return clients;
    }

    public Client findById(int id) throws SQLException {
        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement = connection.prepareStatement(SELECT + " AND id = ?")) {
            statement.setInt(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? readClient(rows) : null;
            }
        }
    }

    private Client readClient(ResultSet row) throws SQLException {
        Integer userId = row.getObject("user_id", Integer.class);
        User user = null;
        if (userId != null) {
            user = new User();
            user.setId(userId);
        }
        return new Client(row.getInt("id"), row.getString("first_name"), row.getString("last_name"),
                row.getString("dni"), row.getString("email"), row.getString("phone"), user, true);
    }

    public void insert(Client client) throws SQLException {
        String sql = "INSERT INTO clients (first_name, last_name, dni, email, phone) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindFields(statement, client);
            statement.executeUpdate();
        }
    }

    public boolean update(Client client) throws SQLException {
        String sql = """
                UPDATE clients SET first_name = ?, last_name = ?, dni = ?, email = ?, phone = ?
                WHERE id = ? AND active
                """;
        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindFields(statement, client);
            statement.setInt(6, client.getId());
            return statement.executeUpdate() == 1;
        }
    }

    private void bindFields(PreparedStatement statement, Client client) throws SQLException {
        statement.setString(1, client.getFirstName());
        statement.setString(2, client.getLastName());
        statement.setString(3, client.getDni());
        statement.setString(4, client.getEmail());
        statement.setString(5, client.getPhone());
    }

    public boolean deactivate(Connection connection, int id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE clients SET active = FALSE WHERE id = ? AND active")) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }
}
