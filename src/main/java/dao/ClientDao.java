package dao;

import model.Client;
import database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClientDao {
    public List<Client> findActive() throws SQLException {
        String sql = "SELECT id, first_name, last_name FROM clients WHERE active ORDER BY last_name, first_name";
        List<Client> clients = new ArrayList<>();
        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                Client client = new Client();
                client.setId(rows.getInt("id"));
                client.setFirstName(rows.getString("first_name"));
                client.setLastName(rows.getString("last_name"));
                clients.add(client);
            }
        }
        return clients;
    }
}
