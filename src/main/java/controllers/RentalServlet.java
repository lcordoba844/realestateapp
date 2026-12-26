package controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Rental;
import model.RentalRate;
import service.RentalService;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.UUID;

@WebServlet("/rentals")
public class RentalServlet extends HttpServlet {
    private final RentalService service = new RentalService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session.getAttribute("rentalToken") == null) {
            session.setAttribute("rentalToken", UUID.randomUUID().toString());
        }
        try {
            List<Rental> rentals = service.getAll();
            request.setAttribute("rentals", rentals);
            LocalDate today = LocalDate.now();
            request.setAttribute("today", today);
            if (request.getParameter("id") != null) {
                int id = readId(request, "id");
                Rental rental = rentals.stream().filter(r -> r.getId() == id).findFirst().orElse(null);
                if (rental == null) {
                    response.sendError(404);
                    return;
                }
                List<RentalRate> rates = service.getHistory(rental);
                YearMonth month = YearMonth.from(today);
                YearMonth next = month.plusMonths(1);
                request.setAttribute("rental", rental);
                request.setAttribute("rates", rates);
                request.setAttribute("currentRate", rates.stream()
                        .filter(rate -> !rate.getEffectivePeriod().isAfter(month)).findFirst().orElse(null));
                request.setAttribute("currentPeriod", month);
                request.setAttribute("nextPeriod", next);
                request.setAttribute("canSchedule", !today.isBefore(rental.getStartDate())
                        && !next.atDay(1).isAfter(rental.getEndDate())
                        && rates.stream().noneMatch(rate -> next.equals(rate.getEffectivePeriod())));
            } else {
                request.setAttribute("properties", service.getProperties());
                request.setAttribute("tenants", service.getTenants());
            }
            request.getRequestDispatcher("/WEB-INF/views/secure/rentals.jsp").forward(request, response);
        } catch (IllegalArgumentException exception) {
            response.sendError(400);
        } catch (SQLException exception) {
            throw new ServletException("No se pudieron consultar los alquileres.", exception);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Object token = request.getSession(false).getAttribute("rentalToken");
        if (token == null || !token.equals(request.getParameter("rentalToken"))) {
            response.sendError(403);
            return;
        }
        String destination = request.getContextPath() + "/rentals";
        try {
            BigDecimal amount = new BigDecimal(required(request, "monthlyRent"));
            if ("create".equals(request.getParameter("action"))) {
                service.create(readId(request, "propertyId"), readId(request, "tenantId"),
                        LocalDate.parse(required(request, "startDate")),
                        LocalDate.parse(required(request, "endDate")), amount);
            } else if ("rate".equals(request.getParameter("action"))) {
                int id = readId(request, "id");
                destination += "?id=" + id;
                service.scheduleRate(id, amount, YearMonth.parse(required(request, "period")));
            } else {
                response.sendError(400);
                return;
            }
            response.sendRedirect(destination);
            return;
        } catch (NumberFormatException | DateTimeParseException exception) {
            request.setAttribute("errorMessage", "Revisá los importes, las fechas y los datos seleccionados.");
        } catch (IllegalArgumentException exception) {
            request.setAttribute("errorMessage", exception.getMessage());
        } catch (SQLException exception) {
            throw new ServletException("No se pudo guardar el alquiler.", exception);
        }
        response.setStatus(400);
        doGet(request, response);
    }

    private String required(HttpServletRequest request, String key) {
        String value = request.getParameter(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Completá los campos obligatorios.");
        }
        return value.strip();
    }

    private int readId(HttpServletRequest request, String key) {
        int id = Integer.parseInt(request.getParameter(key));
        if (id < 1) {
            throw new IllegalArgumentException("Seleccioná un registro válido.");
        }
        return id;
    }
}
