package controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.UserRole;
import service.UserService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;

@WebServlet("/users/new")
public class RegisterServlet extends HttpServlet {
    private static final String VIEW = "/WEB-INF/views/secure/user-form.jsp";
    private static final String TOKEN_ATTRIBUTE = "userRegistrationToken";
    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        showForm(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Object expectedToken = session.getAttribute(TOKEN_ATTRIBUTE);
        if (expectedToken == null || !expectedToken.equals(request.getParameter("registrationToken"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String email = request.getParameter("email");
        String password = request.getParameter("password");
        request.setAttribute("email", email);
        try {
            if (password == null || !password.equals(request.getParameter("passwordConfirmation"))) {
                throw new IllegalArgumentException("Las contraseñas no coinciden.");
            }

            boolean created = userService.register(email, password, readRole(request));
            if (created) {
                session.removeAttribute(TOKEN_ATTRIBUTE);
                response.sendRedirect(request.getContextPath() + "/users/new?created=1");
                return;
            }

            response.setStatus(HttpServletResponse.SC_CONFLICT);
            request.setAttribute("errorMessage", "Ya existe una cuenta con ese correo.");
        } catch (IllegalArgumentException exception) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("errorMessage", exception.getMessage());
        } catch (SQLException exception) {
            log("No se pudo crear el usuario", exception);
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            request.setAttribute("errorMessage", "El servicio no está disponible. Intentá nuevamente.");
        }
        showForm(request, response);
    }

    private UserRole readRole(HttpServletRequest request) {
        try {
            return UserRole.valueOf(request.getParameter("role"));
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new IllegalArgumentException("Seleccioná un rol válido.");
        }
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Object token = session.getAttribute(TOKEN_ATTRIBUTE);
        if (token == null) {
            token = UUID.randomUUID().toString();
            session.setAttribute(TOKEN_ATTRIBUTE, token);
        }
        request.setAttribute("roles", UserRole.values());
        request.setAttribute("registrationToken", token);
        request.getRequestDispatcher(VIEW).forward(request, response);
    }
}
