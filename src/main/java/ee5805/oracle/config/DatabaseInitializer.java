package ee5805.oracle.config;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

@WebListener
public class DatabaseInitializer implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext context = event.getServletContext();
        try (Connection connection = Database.getConnection()) {
            executeResource(connection, "/db/schema.sql");
            executeResource(connection, "/db/seed.sql");
            context.log("Oracle database schema and 96 fortunes are ready.");
        } catch (Exception e) {
            context.setAttribute("databaseStartupError", e.getMessage());
            context.log("Database initialization deferred: configure MySQL, then restart the application.", e);
        }
    }

    private void executeResource(Connection connection, String resource) throws IOException, SQLException {
        try (InputStream input = getClass().getResourceAsStream(resource)) {
            if (input == null) {
                throw new IOException("Missing SQL resource: " + resource);
            }
            String sql = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))
                    .lines()
                    .filter(line -> !line.stripLeading().startsWith("--"))
                    .collect(Collectors.joining("\n"));
            for (String command : sql.split(";\\s*(?:\\r?\\n|$)")) {
                if (!command.isBlank()) {
                    try (Statement statement = connection.createStatement()) {
                        statement.execute(command);
                    }
                }
            }
        }
    }
}
