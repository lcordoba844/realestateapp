package controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Property;
import model.PropertyType;
import service.PropertyService;
import util.PropertyFormHelper;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/property")
public class PropertyController extends HttpServlet {
    private final PropertyService propertyService = new PropertyService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        try {
            switch (action == null ? "list" : action) {
                case "list" -> {
                    request.setAttribute("properties", propertyService.getAll());
                    request.getRequestDispatcher("/WEB-INF/views/secure/property-list.jsp").forward(request, response);
                }
                case "create" -> showForm(request, response, null);
                case "edit" -> {
                    Property property = propertyService.findById(PropertyFormHelper.propertyId(request));
                    if (property == null) {
                        response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    } else {
                        showForm(request, response, property);
                    }
                }
                default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (IllegalArgumentException exception) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, exception.getMessage());
        } catch (SQLException exception) {
            throw new ServletException("No se pudo consultar las propiedades", exception);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        boolean updating = "update".equals(action);
        if (!updating && !"save".equals(action)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            Property property = PropertyFormHelper.buildPropertyFromRequest(request);
            if (updating) {
                property.setId(PropertyFormHelper.propertyId(request));
                if (!propertyService.update(property)) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
            } else {
                propertyService.create(property);
            }
            response.sendRedirect(request.getContextPath() + "/property");
        } catch (IllegalArgumentException exception) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, exception.getMessage());
        } catch (SQLException exception) {
            throw new ServletException("No se pudo guardar la propiedad", exception);
        }
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, Property property)
            throws SQLException, ServletException, IOException {
        request.setAttribute("property", property);
        request.setAttribute("cities", propertyService.getActiveCities());
        request.setAttribute("owners", propertyService.getActiveOwners());
        request.setAttribute("types", PropertyType.values());
        request.getRequestDispatcher("/WEB-INF/views/secure/property-form.jsp").forward(request, response);
    }
}
