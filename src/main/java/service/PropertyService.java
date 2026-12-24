package service;

import dao.CityDao;
import dao.ClientDao;
import dao.PropertyDao;
import model.City;
import model.Client;
import model.Property;

import java.sql.SQLException;
import java.util.List;

public class PropertyService {
    private final PropertyDao propertyDao = new PropertyDao();
    private final CityDao cityDao = new CityDao();
    private final ClientDao clientDao = new ClientDao();

    public List<Property> getAll() throws SQLException {
        return propertyDao.findActive();
    }

    public Property findById(int id) throws SQLException {
        return propertyDao.findById(id);
    }

    public List<City> getActiveCities() throws SQLException {
        return cityDao.findActive();
    }

    public List<Client> getActiveOwners() throws SQLException {
        return clientDao.findActive();
    }

    public void create(Property property) throws SQLException {
        validateReferences(property);
        propertyDao.insert(property);
    }

    public boolean update(Property property) throws SQLException {
        validateReferences(property);
        return propertyDao.update(property);
    }

    private void validateReferences(Property property) throws SQLException {
        if (getActiveCities().stream().noneMatch(city -> city.getId().equals(property.getCity().getId()))) {
            throw new IllegalArgumentException("Seleccioná una ciudad activa.");
        }
        if (getActiveOwners().stream().noneMatch(owner -> owner.getId().equals(property.getOwner().getId()))) {
            throw new IllegalArgumentException("Seleccioná un propietario activo.");
        }
    }
}
