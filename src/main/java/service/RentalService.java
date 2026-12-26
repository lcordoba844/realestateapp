package service;

import dao.ClientDao;
import dao.PropertyDao;
import dao.RentalDao;
import database.DatabaseConnection;
import model.Client;
import model.Property;
import model.PropertyStatus;
import model.Rental;
import model.RentalRate;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

public class RentalService {
    private final RentalDao rentalDao = new RentalDao();
    private final ClientDao clientDao = new ClientDao();
    private final PropertyDao propertyDao = new PropertyDao();

    public List<Rental> getAll() throws SQLException {
        return rentalDao.findAll();
    }

    public List<Client> getTenants() throws SQLException {
        return clientDao.findActive();
    }

    public List<Property> getProperties() throws SQLException {
        return propertyDao.findActive().stream()
                .filter(property -> property.getStatus() != PropertyStatus.IN_MAINTENANCE)
                .toList();
    }

    public List<RentalRate> getHistory(Rental rental) throws SQLException {
        return rentalDao.findRates(rental);
    }

    public void create(int propertyId, int tenantId, LocalDate start, LocalDate end, BigDecimal amount)
            throws SQLException {
        validateAmount(amount);
        if (start == null || end == null || end.isBefore(start)) {
            throw new IllegalArgumentException("Revisá las fechas de inicio y fin del contrato.");
        }
        Property property = new Property();
        property.setId(propertyId);
        Client tenant = new Client();
        tenant.setId(tenantId);
        Rental rental = new Rental();
        rental.setProperty(property);
        rental.setTenant(tenant);
        rental.setStartDate(start);
        rental.setEndDate(end);

        try (Connection connection = DatabaseConnection.connect()) {
            connection.setAutoCommit(false);
            try {
                // Serialize bookings for this property before checking the inclusive dates.
                Integer ownerId = rentalDao.lockAvailableProperty(connection, propertyId);
                if (ownerId == null) {
                    throw new IllegalArgumentException("La propiedad no está disponible.");
                }
                if (ownerId == tenantId || !rentalDao.isActiveTenant(connection, tenantId)) {
                    throw new IllegalArgumentException("Elegí un cliente activo distinto del propietario.");
                }
                if (rentalDao.overlaps(connection, rental)) {
                    throw new IllegalArgumentException("Ya hay un alquiler para esa propiedad en esas fechas.");
                }
                int id = rentalDao.insert(connection, rental);
                if (!rentalDao.insertRate(connection, id, YearMonth.from(start), amount)) {
                    throw new SQLException("No se pudo registrar el importe inicial.");
                }
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    public void scheduleRate(int rentalId, BigDecimal amount, YearMonth period) throws SQLException {
        validateAmount(amount);
        if (!YearMonth.now().plusMonths(1).equals(period)) {
            throw new IllegalArgumentException("El período cambió. Volvé a abrir el contrato.");
        }
        try (Connection connection = DatabaseConnection.connect()) {
            if (!rentalDao.insertRate(connection, rentalId, period, amount)) {
                throw new IllegalArgumentException("El contrato no cubre ese mes o ya hay una tarifa registrada.");
            }
        }
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0 || amount.scale() > 2
                || amount.precision() - amount.scale() > 12) {
            throw new IllegalArgumentException("Ingresá un alquiler positivo con hasta dos decimales.");
        }
    }
}
