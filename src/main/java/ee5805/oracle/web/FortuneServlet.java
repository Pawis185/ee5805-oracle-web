package ee5805.oracle.web;

import ee5805.oracle.dao.FortuneDao;
import ee5805.oracle.dao.ReadingDao;
import ee5805.oracle.model.Fortune;
import ee5805.oracle.model.FortuneResult;
import ee5805.oracle.model.User;
import ee5805.oracle.service.FortuneInterpretationService;
import ee5805.oracle.util.FortuneSelector;
import ee5805.oracle.util.InputValidator;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;

@WebServlet("/app/fortune")
public class FortuneServlet extends HttpServlet {
    private final FortuneDao fortuneDao = new FortuneDao();
    private final ReadingDao readingDao = new ReadingDao();
    private final FortuneInterpretationService interpretationService = new FortuneInterpretationService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!WebSupport.validCsrf(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid form token");
            return;
        }
        User user = WebSupport.currentUser(request);
        try {
            String interests = InputValidator.validateInterests(request.getParameterValues("interests"));
            String language = InputValidator.validateLanguage(request.getParameter("language"));
            int index = FortuneSelector.select(LocalDate.now(ZoneId.of("Asia/Shanghai")), user.bazi());
            Fortune fortune = fortuneDao.findByIndex(index)
                    .orElseThrow(() -> new SQLException("Fortune " + index + " is missing"));
            String interpretation = interpretationService.interpret(user, fortune, interests, language);
            FortuneResult result = new FortuneResult(fortune, interests, language, interpretation);
            readingDao.save(user.id(), result);
            request.getSession().setAttribute(WebSupport.LAST_RESULT_SESSION_KEY, result);
            response.sendRedirect(request.getContextPath() + "/app/result");
        } catch (IllegalArgumentException e) {
            request.getSession().setAttribute("flashError", e.getMessage());
            response.sendRedirect(request.getContextPath() + "/app/dashboard");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            showFailure(request, response, "The AI request was interrupted. Please try again.");
        } catch (SQLException | IOException | IllegalStateException e) {
            getServletContext().log("Fortune generation failure", e);
            String message = e.getMessage() != null && e.getMessage().contains("AZURE")
                    ? "Azure OpenAI is not configured. Please contact the administrator."
                    : "The oracle could not complete this reading. Check the database and Azure configuration.";
            showFailure(request, response, message);
        }
    }

    private void showFailure(HttpServletRequest request, HttpServletResponse response, String message)
            throws IOException {
        request.getSession().setAttribute("flashError", message);
        response.sendRedirect(request.getContextPath() + "/app/dashboard");
    }
}
