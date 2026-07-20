package ee5805.oracle.web;

import ee5805.oracle.dao.UserDao;
import ee5805.oracle.model.BaziProfile;
import ee5805.oracle.model.User;
import ee5805.oracle.service.BaziService;
import ee5805.oracle.util.InputValidator;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private final UserDao userDao = new UserDao();
    private final BaziService baziService = new BaziService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (WebSupport.isLoggedIn(request)) {
            response.sendRedirect(request.getContextPath() + "/app/dashboard");
            return;
        }
        showForm(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!WebSupport.validCsrf(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid form token");
            return;
        }
        String username = clean(request.getParameter("username"));
        String password = request.getParameter("password");
        String birthPlace = clean(request.getParameter("birthPlace"));
        String birthDateTimeText = clean(request.getParameter("birthDateTime"));
        request.setAttribute("username", username);
        request.setAttribute("birthPlace", birthPlace);
        request.setAttribute("birthDateTime", birthDateTimeText);

        if (!InputValidator.validUsername(username)) {
            fail(request, response, "Username must be 3-32 letters, numbers, or underscores.");
            return;
        }
        if (!InputValidator.validPassword(password)) {
            fail(request, response, "Password must contain 8-72 characters.");
            return;
        }
        if (birthPlace == null || birthPlace.length() < 2 || birthPlace.length() > 120) {
            fail(request, response, "Enter a specific birthplace, including country.");
            return;
        }

        try {
            LocalDateTime birthDateTime = LocalDateTime.parse(birthDateTimeText);
            BaziProfile profile = baziService.calculate(birthPlace, birthDateTime);
            User user = userDao.create(username, password, birthPlace, birthDateTime, profile);
            WebSupport.login(request, user);
            response.sendRedirect(request.getContextPath() + "/app/dashboard?welcome=1");
        } catch (DateTimeParseException e) {
            fail(request, response, "Enter a valid birth date and time.");
        } catch (IllegalArgumentException e) {
            fail(request, response, e.getMessage());
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState())) {
                fail(request, response, "That username is already registered.");
            } else {
                getServletContext().log("Registration database failure", e);
                fail(request, response, "Database unavailable. Check the MySQL configuration.");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            fail(request, response, "The AI request was interrupted. Please try again.");
        } catch (IOException | IllegalStateException e) {
            getServletContext().log("BaZi service failure", e);
            String message = e.getMessage() != null && e.getMessage().contains("AZURE")
                    ? "Azure OpenAI is not configured. Please contact the administrator."
                    : "Unable to calculate BaZi. Check the Azure API configuration and try again.";
            fail(request, response, message);
        }
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        WebSupport.prepare(request);
        request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
    }

    private void fail(HttpServletRequest request, HttpServletResponse response, String message)
            throws ServletException, IOException {
        request.setAttribute("error", message);
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        showForm(request, response);
    }

    private String clean(String value) {
        return value == null ? null : value.trim();
    }
}
