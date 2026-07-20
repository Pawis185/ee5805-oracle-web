package ee5805.oracle.util;

import org.mindrot.jbcrypt.BCrypt;

public final class PasswordService {
    private static final int COST = 12;

    private PasswordService() {
    }

    public static String hash(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(COST));
    }

    public static boolean matches(String password, String hash) {
        return password != null && hash != null && BCrypt.checkpw(password, hash);
    }
}
