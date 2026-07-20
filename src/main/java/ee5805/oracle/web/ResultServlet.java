package ee5805.oracle.web;

import ee5805.oracle.model.FortuneResult;
import ee5805.oracle.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/app/result")
public class ResultServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        FortuneResult result = (FortuneResult) request.getSession().getAttribute(WebSupport.LAST_RESULT_SESSION_KEY);
        if (result == null) {
            response.sendRedirect(request.getContextPath() + "/app/dashboard");
            return;
        }
        User user = WebSupport.currentUser(request);
        WebSupport.prepare(request);
        request.setAttribute("user", user);
        request.setAttribute("result", result);
        request.getRequestDispatcher("/WEB-INF/views/result.jsp").forward(request, response);
    }
}
