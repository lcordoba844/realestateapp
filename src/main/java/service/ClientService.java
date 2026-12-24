package service;

import dao.ClientDao;
import dao.PropertyDao;
import database.DatabaseConnection;
import model.Client;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.regex.Pattern;

public class ClientService {
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private final ClientDao clientDao = new ClientDao();
    private final PropertyDao propertyDao = new PropertyDao();

    public List<Client> getAll() throws SQLException {
        return clientDao.findActive();
    }

    public Client findById(int id) throws SQLException {
        return clientDao.findById(id);
    }

    public void save(Client client) throws SQLException {
        client.setFirstName(required(client.getFirstName(), "nombre"));
        client.setLastName(required(client.getLastName(), "apellido"));
        String dni = clean(client.getDni());
        if (dni == null || !dni.matches("[0-9]{1,20}")) {
            throw new IllegalArgumentException("Ingresá el DNI solo con números, sin puntos ni espacios.");
        }
        client.setDni(dni);
        String email = clean(client.getEmail());
        if (email != null && (email.length() > 254 || !EMAIL.matcher(email).matches())) {
            throw new IllegalArgumentException("Ingresá un correo electrónico válido.");
        }
        client.setEmail(email);
        String phone = clean(client.getPhone());
        if (phone != null && phone.length() > 50) {
            throw new IllegalArgumentException("El teléfono admite hasta 50 caracteres.");
        }
        client.setPhone(phone);
        if (client.getId() == null) {
            clientDao.insert(client);
        } else if (!clientDao.update(client)) {
            throw new IllegalArgumentException("El cliente ya no está disponible.");
        }
    }

    public void deactivate(int id) throws SQLException {
        try (Connection connection = DatabaseConnection.connect()) {
            connection.setAutoCommit(false);
            try {
                if (!clientDao.deactivate(connection, id)) {
                    throw new IllegalArgumentException("El cliente ya no está disponible.");
                }
                if (propertyDao.hasActivePropertiesForOwner(connection, id)) {
                    throw new IllegalArgumentException("El cliente tiene propiedades activas. Reasignalas antes de darlo de baja.");
                }
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    private String required(String value, String label) {
        String text = clean(value);
        if (text == null || text.length() > 100) {
            throw new IllegalArgumentException("Ingresá un " + label + " de hasta 100 caracteres.");
        }
        return text;
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
