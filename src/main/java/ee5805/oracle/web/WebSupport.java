package ee5805.oracle.web;

import ee5805.oracle.model.User;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.security.SecureRandom;
import java.util.Base64;

public final class WebSupport {
    public static final String USER_SESSION_KEY = "currentUser";
    public static final String LAST_RESULT_SESSION_KEY = "lastResult";
    private static final String CSRF_SESSION_KEY = "csrfToken";
    private static final SecureRandom RANDOM = new SecureRandom();

    private WebSupport() {
    }

    public static void prepare(HttpServletRequest request) {
        HttpSession session = request.getSession();
        String token = (String) session.getAttribute(CSRF_SESSION_KEY);
        if (token == null) {
            byte[] bytes = new byte[24];
            RANDOM.nextBytes(bytes);
            token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            session.setAttribute(CSRF_SESSION_KEY, token);
        }
        request.setAttribute("csrfToken", token);
    }

    public static boolean validCsrf(HttpServletRequest request) {
        Object expected = request.getSession().getAttribute(CSRF_SESSION_KEY);
        String actual = request.getParameter("csrfToken");
        return expected != null && expected.equals(actual);
    }

    public static User currentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session == null ? null : (User) session.getAttribute(USER_SESSION_KEY);
    }

    public static boolean isLoggedIn(HttpServletRequest request) {
        return currentUser(request) != null;
    }

    public static void login(HttpServletRequest request, User user) {
        HttpSession previous = request.getSession(false);
        if (previous != null) {
            previous.invalidate();
        }
        HttpSession session = request.getSession(true);
        session.setMaxInactiveInterval(30 * 60);
        session.setAttribute(USER_SESSION_KEY, user);
    }
}
