package controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import service.LocationService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;

@WebServlet("/locations")
public class LocationServlet extends HttpServlet {
    private final LocationService service = new LocationService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            showLocations(request, response);
        } catch (SQLException exception) {
            throw new ServletException("No se pudieron consultar las ubicaciones.", exception);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Object token = request.getSession(false).getAttribute("locationToken");
        if (token == null || !token.equals(request.getParameter("locationToken"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String name = request.getParameter("name");
        try {
            switch (request.getParameter("action")) {
                case "createProvince" -> service.createProvince(name);
                case "createCity" -> service.createCity(name, readId(request, "provinceId"));
                case "renameProvince" -> service.renameProvince(readId(request, "id"), name);
                case "renameCity" -> service.renameCity(readId(request, "id"), name);
                case "deactivateProvince" -> service.deactivateProvince(readId(request, "id"));
                case "deactivateCity" -> service.deactivateCity(readId(request, "id"));
                case null, default -> throw new IllegalArgumentException("Acción inválida.");
            }
            response.sendRedirect(request.getContextPath() + "/locations");
            return;
        } catch (IllegalArgumentException exception) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("errorMessage", exception.getMessage());
        } catch (SQLException exception) {
            if (!"23505".equals(exception.getSQLState())) {
                throw new ServletException("No se pudo guardar la ubicación.", exception);
            }
            response.setStatus(HttpServletResponse.SC_CONFLICT);
            request.setAttribute("errorMessage", "Ese nombre ya existe, incluso entre las bajas.");
        }
        doGet(request, response);
    }

    private int readId(HttpServletRequest request, String parameter) {
        try {
            int id = Integer.parseInt(request.getParameter(parameter));
            if (id > 0) {
                return id;
            }
        } catch (NumberFormatException ignored) {
            // Use the same message for missing and malformed IDs.
        }
        throw new IllegalArgumentException("Seleccioná una ubicación válida.");
    }

    private void showLocations(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session.getAttribute("locationToken") == null) {
            session.setAttribute("locationToken", UUID.randomUUID().toString());
        }
        request.setAttribute("provinces", service.getActiveProvinces());
        request.setAttribute("cities", service.getActiveCities());
        request.getRequestDispatcher("/WEB-INF/views/secure/locations.jsp").forward(request, response);
    }
}
