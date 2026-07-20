package ee5805.oracle.config;

public final class AppConfig {
    private AppConfig() {
    }

    public static String get(String name, String fallback) {
        String value = System.getProperty(name);
        if (value == null || value.isBlank()) {
            value = System.getenv(name);
        }
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    public static String require(String name) {
        String value = get(name, null);
        if (value == null) {
            throw new IllegalStateException("Missing required configuration: " + name);
        }
        return value;
    }

    public static String databaseUrl() {
        return get("ORACLE_DB_URL",
                "jdbc:mysql://localhost:3306/oracle_db?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai");
    }

    public static String databaseUser() {
        return get("ORACLE_DB_USERNAME", get("ORACLE_DB_USER", "oracle_app"));
    }

    public static String databasePassword() {
        return require("ORACLE_DB_PASSWORD");
    }

    public static String azureEndpoint() {
        String configured = get("AZURE_OPENAI_ENDPOINT", null);
        if (configured != null) {
            return configured;
        }
        String base = get("AZURE_OPENAI_BASE_URL", null);
        if (base != null) {
            String deployment = get("AZURE_OPENAI_DEPLOYMENT", "gpt4o");
            String apiVersion = get("AZURE_OPENAI_API_VERSION", "2024-03-01-preview");
            return base.replaceAll("/+$", "") + "/openai/deployments/" + deployment
                    + "/chat/completions?api-version=" + apiVersion;
        }
        return "https://apim-aoai-eas-dev02.azure-api.net/ted-auseas/openai/deployments/gpt4o/chat/completions?api-version=2024-03-01-preview";
    }

    public static String azureApiKey() {
        return require("AZURE_OPENAI_API_KEY");
    }
}
