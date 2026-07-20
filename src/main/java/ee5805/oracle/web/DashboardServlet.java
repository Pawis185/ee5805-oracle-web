package ee5805.oracle.web;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/app/dashboard")
public class DashboardServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        WebSupport.prepare(request);
        request.setAttribute("user", WebSupport.currentUser(request));
        Object flashError = request.getSession().getAttribute("flashError");
        if (flashError != null) {
            request.setAttribute("error", flashError);
            request.getSession().removeAttribute("flashError");
        }
        request.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(request, response);
    }
}
