package service;

import dao.CityDao;
import dao.PropertyDao;
import dao.ProvinceDao;
import database.DatabaseConnection;
import model.City;
import model.Province;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class LocationService {
    private final ProvinceDao provinceDao = new ProvinceDao();
    private final CityDao cityDao = new CityDao();
    private final PropertyDao propertyDao = new PropertyDao();

    public List<Province> getActiveProvinces() throws SQLException {
        return provinceDao.findActive();
    }

    public List<City> getActiveCities() throws SQLException {
        return cityDao.findActive();
    }

    public void createProvince(String name) throws SQLException {
        provinceDao.insert(validateName(name));
    }

    public void createCity(String name, int provinceId) throws SQLException {
        if (!cityDao.insert(validateName(name), provinceId)) {
            throw new IllegalArgumentException("Seleccioná una provincia activa.");
        }
    }

    public void renameProvince(int id, String name) throws SQLException {
        if (!provinceDao.rename(id, validateName(name))) {
            throw new IllegalArgumentException("La provincia ya no está disponible.");
        }
    }

    public void renameCity(int id, String name) throws SQLException {
        if (!cityDao.rename(id, validateName(name))) {
            throw new IllegalArgumentException("La ciudad ya no está disponible.");
        }
    }

    public void deactivateProvince(int id) throws SQLException {
        deactivate(id, true);
    }

    public void deactivateCity(int id) throws SQLException {
        deactivate(id, false);
    }

    private void deactivate(int id, boolean province) throws SQLException {
        // The update locks the parent before checking for concurrent child inserts.
        try (Connection connection = DatabaseConnection.connect()) {
            connection.setAutoCommit(false);
            try {
                if (province) {
                    if (!provinceDao.deactivate(connection, id)) {
                        throw new IllegalArgumentException("La provincia ya no está disponible.");
                    }
                    if (cityDao.hasActiveCities(connection, id)) {
                        throw new IllegalArgumentException("La provincia tiene ciudades activas.");
                    }
                } else {
                    if (!cityDao.deactivate(connection, id)) {
                        throw new IllegalArgumentException("La ciudad ya no está disponible.");
                    }
                    if (propertyDao.hasActiveProperties(connection, id)) {
                        throw new IllegalArgumentException("La ciudad tiene propiedades activas.");
                    }
                }
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    private String validateName(String name) {
        if (name == null || name.isBlank() || name.strip().length() > 100) {
            throw new IllegalArgumentException("Ingresá un nombre de entre 1 y 100 caracteres.");
        }
        return name.strip();
    }
}
