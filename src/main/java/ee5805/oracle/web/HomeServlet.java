package ee5805.oracle.web;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("")
public class HomeServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        if (request.getSession(false) != null
                && request.getSession(false).getAttribute(WebSupport.USER_SESSION_KEY) != null) {
            response.sendRedirect(request.getContextPath() + "/app/dashboard");
            return;
        }
        WebSupport.prepare(request);
        request.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(request, response);
    }
}
