package ee5805.oracle.web;

import ee5805.oracle.dao.UserDao;
import ee5805.oracle.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private final UserDao userDao = new UserDao();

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
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        request.setAttribute("username", username);
        try {
            Optional<User> user = userDao.authenticate(username == null ? "" : username.trim(), password);
            if (user.isEmpty()) {
                request.setAttribute("error", "Username or password is incorrect.");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                showForm(request, response);
                return;
            }
            WebSupport.login(request, user.get());
            response.sendRedirect(request.getContextPath() + "/app/dashboard");
        } catch (SQLException | IllegalStateException e) {
            getServletContext().log("Login failure", e);
            request.setAttribute("error", "Database unavailable. Check the MySQL configuration.");
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            showForm(request, response);
        }
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        WebSupport.prepare(request);
        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }
}
