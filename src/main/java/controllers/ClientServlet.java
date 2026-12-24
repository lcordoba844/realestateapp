package controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Client;
import service.ClientService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;

@WebServlet("/clients")
public class ClientServlet extends HttpServlet {
    private final ClientService service = new ClientService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session.getAttribute("clientToken") == null) {
            session.setAttribute("clientToken", UUID.randomUUID().toString());
        }
        try {
            String action = request.getParameter("action");
            if (action == null || "list".equals(action)) {
                showList(request, response);
            } else if ("create".equals(action)) {
                showForm(request, response, new Client());
            } else if ("edit".equals(action)) {
                Client client = service.findById(readId(request));
                if (client == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                showForm(request, response, client);
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (IllegalArgumentException exception) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, exception.getMessage());
        } catch (SQLException exception) {
            throw new ServletException("No se pudieron consultar los clientes.", exception);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Object token = request.getSession(false).getAttribute("clientToken");
        if (token == null || !token.equals(request.getParameter("clientToken"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        Client client = null;
        try {
            switch (request.getParameter("action")) {
                case "deactivate" -> service.deactivate(readId(request));
                case "create", "update" -> {
                    Integer id = "update".equals(request.getParameter("action")) ? readId(request) : null;
                    client = new Client();
                    client.setId(id);
                    client.setFirstName(request.getParameter("firstName"));
                    client.setLastName(request.getParameter("lastName"));
                    client.setDni(request.getParameter("dni"));
                    client.setEmail(request.getParameter("email"));
                    client.setPhone(request.getParameter("phone"));
                    service.save(client);
                }
                case null, default -> {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                    return;
                }
            }
            response.sendRedirect(request.getContextPath() + "/clients");
        } catch (IllegalArgumentException exception) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("errorMessage", exception.getMessage());
            if (client == null) {
                showList(request, response);
            } else {
                showForm(request, response, client);
            }
        } catch (SQLException exception) {
            if (!"23505".equals(exception.getSQLState())) {
                throw new ServletException("No se pudo guardar el cliente.", exception);
            }
            response.setStatus(HttpServletResponse.SC_CONFLICT);
            request.setAttribute("errorMessage", "Ese DNI ya está registrado, incluso entre las bajas.");
            showForm(request, response, client);
        }
    }

    private int readId(HttpServletRequest request) {
        String id = request.getParameter("id");
        if (id == null || !id.matches("[1-9][0-9]{0,9}") || Long.parseLong(id) > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Identificador de cliente inválido.");
        }
        return Integer.parseInt(id);
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("clients", service.getAll());
        } catch (SQLException exception) {
            throw new ServletException("No se pudieron consultar los clientes.", exception);
        }
        request.getRequestDispatcher("/WEB-INF/views/secure/client-list.jsp").forward(request, response);
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, Client client)
            throws ServletException, IOException {
        request.setAttribute("client", client);
        request.getRequestDispatcher("/WEB-INF/views/secure/client-form.jsp").forward(request, response);
    }
}
