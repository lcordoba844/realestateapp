package util;

import jakarta.servlet.http.HttpServletRequest;
import model.City;
import model.Client;
import model.Property;
import model.PropertyType;

import java.math.BigDecimal;

public final class PropertyFormHelper {
    private PropertyFormHelper() {}

    public static Property buildPropertyFromRequest(HttpServletRequest request) {
        Property property = new Property();
        property.setTitle(requiredText(request, "title", "título", 150));
        property.setDescription(optionalText(request.getParameter("description")));
        property.setAddress(requiredText(request, "address", "dirección", 200));
        property.setFloor(limitedText(request.getParameter("floor"), "piso", 20));
        property.setUnit(limitedText(request.getParameter("unit"), "unidad", 20));
        property.setPrice(amount(request.getParameter("price"), "alquiler", false));
        property.setMaintenanceFee(amount(request.getParameter("maintenanceFee"), "expensas", true));
        property.setRooms(integer(request.getParameter("rooms"), "ambientes", 0));
        property.setBedrooms(integer(request.getParameter("bedrooms"), "dormitorios", 0));
        property.setBathrooms(integer(request.getParameter("bathrooms"), "baños", 0));
        property.setParking("true".equals(request.getParameter("parking")));
        try {
            property.setPropertyType(PropertyType.valueOf(request.getParameter("propertyType")));
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new IllegalArgumentException("Seleccioná un tipo de propiedad válido.");
        }

        City city = new City();
        city.setId(integer(request.getParameter("cityId"), "ciudad", 1));
        property.setCity(city);
        Client owner = new Client();
        owner.setId(integer(request.getParameter("ownerId"), "propietario", 1));
        property.setOwner(owner);
        return property;
    }

    public static int propertyId(HttpServletRequest request) {
        return integer(request.getParameter("id"), "identificador de propiedad", 1);
    }

    private static String requiredText(HttpServletRequest request, String name, String label, int limit) {
        String value = limitedText(request.getParameter(name), label, limit);
        if (value == null) {
            throw new IllegalArgumentException("Completá el campo " + label + ".");
        }
        return value;
    }

    private static String limitedText(String raw, String label, int limit) {
        String value = optionalText(raw);
        if (value != null && value.length() > limit) {
            throw new IllegalArgumentException("Revisá la longitud del campo " + label + ".");
        }
        return value;
    }

    private static String optionalText(String raw) {
        return raw == null || raw.isBlank() ? null : raw.strip();
    }

    private static int integer(String raw, String label, int minimum) {
        try {
            int value = Integer.parseInt(raw);
            if (value >= minimum) {
                return value;
            }
        } catch (NumberFormatException ignored) {
            // Report an invalid value using the field label below.
        }
        throw new IllegalArgumentException("Revisá el campo " + label + ".");
    }

    private static BigDecimal amount(String raw, String label, boolean optional) {
        String value = optionalText(raw);
        if (optional && value == null) {
            return null;
        }
        if (value != null && value.matches("[0-9]{1,12}(\\.[0-9]{1,2})?")) {
            return new BigDecimal(value);
        }
        throw new IllegalArgumentException("Ingresá un importe válido para " + label + ".");
    }
}
