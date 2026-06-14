package com.legacybank.init;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.Statement;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.sql.DataSource;
import org.apache.log4j.Logger;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;

public class DatabaseBootstrapListener implements ServletContextListener {
    private static final Logger LOGGER = Logger.getLogger(DatabaseBootstrapListener.class);

    public void contextInitialized(ServletContextEvent event) {
        Connection connection = null;
        try {
            WebApplicationContext context = WebApplicationContextUtils.getRequiredWebApplicationContext(event.getServletContext());
            DataSource dataSource = (DataSource) context.getBean("dataSource");
            connection = dataSource.getConnection();

            executeScript(connection, "schema.sql");
            executeScript(connection, "data.sql");
            LOGGER.info("Legacy bank database initialized");
        } catch (Exception ex) {
            LOGGER.error("Unable to initialize database", ex);
            throw new RuntimeException("Unable to initialize legacy bank database", ex);
        } finally {
            if (connection != null) {
                try {
                    connection.close();
                } catch (Exception ex) {
                    LOGGER.warn("Unable to close bootstrap connection", ex);
                }
            }
        }
    }

    public void contextDestroyed(ServletContextEvent event) {
        LOGGER.info("Legacy bank application stopped");
    }

    private void executeScript(Connection connection, String resourceName) throws Exception {
        String script = readResource(resourceName);
        String[] statements = script.split(";");

        Statement statement = null;
        try {
            statement = connection.createStatement();
            for (int i = 0; i < statements.length; i++) {
                String sql = statements[i];
                if (sql != null && sql.trim().length() > 0) {
                    statement.execute(sql.trim());
                }
            }
        } finally {
            if (statement != null) {
                statement.close();
            }
        }
    }

    private String readResource(String resourceName) throws Exception {
        InputStream inputStream = Thread.currentThread().getContextClassLoader().getResourceAsStream(resourceName);
        if (inputStream == null) {
            throw new IllegalArgumentException("Resource not found: " + resourceName);
        }

        BufferedReader reader = null;
        StringBuilder builder = new StringBuilder();
        try {
            reader = new BufferedReader(new InputStreamReader(inputStream, "UTF-8"));
            String line = reader.readLine();
            while (line != null) {
                builder.append(line).append('\n');
                line = reader.readLine();
            }
            return builder.toString();
        } finally {
            if (reader != null) {
                reader.close();
            }
        }
    }
}
