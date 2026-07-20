package ee5805.oracle.util;

import java.util.Set;
import java.util.regex.Pattern;

public final class InputValidator {
    private static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9_]{3,32}");
    private static final Set<String> INTERESTS = Set.of("romance", "career", "money", "health", "family");
    private static final Set<String> LANGUAGES = Set.of("zh", "en", "ja");

    private InputValidator() {
    }

    public static boolean validUsername(String value) {
        return value != null && USERNAME.matcher(value).matches();
    }

    public static boolean validPassword(String value) {
        return value != null && value.length() >= 8 && value.length() <= 72;
    }

    public static String validateInterests(String[] values) {
        if (values == null || values.length == 0 || values.length > INTERESTS.size()) {
            throw new IllegalArgumentException("Select at least one area of interest");
        }
        for (String value : values) {
            if (!INTERESTS.contains(value)) {
                throw new IllegalArgumentException("Invalid area of interest");
            }
        }
        return String.join(",", values);
    }

    public static String validateLanguage(String value) {
        if (!LANGUAGES.contains(value)) {
            throw new IllegalArgumentException("Invalid language");
        }
        return value;
    }
}
