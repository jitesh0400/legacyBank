package com.legacybank.init;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import org.junit.Assert;
import org.junit.Test;

public class DatabaseScriptTest {
    @Test
    public void shouldLoadSchemaAndSeedData() throws Exception {
        Class.forName("org.hsqldb.jdbcDriver");

        Connection connection = DriverManager.getConnection("jdbc:hsqldb:mem:legacybanktest", "sa", "");
        try {
            executeScript(connection, "schema.sql");
            executeScript(connection, "data.sql");

            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM CUSTOMER");
            resultSet.next();
            Assert.assertEquals(6, resultSet.getInt(1));
            resultSet.close();
            statement.close();
        } finally {
            connection.close();
        }
    }

    private void executeScript(Connection connection, String resourceName) throws Exception {
        String[] statements = readResource(resourceName).split(";");
        Statement statement = connection.createStatement();
        try {
            for (int i = 0; i < statements.length; i++) {
                String sql = statements[i];
                if (sql != null && sql.trim().length() > 0) {
                    statement.execute(sql.trim());
                }
            }
        } finally {
            statement.close();
        }
    }

    private String readResource(String resourceName) throws Exception {
        InputStream inputStream = Thread.currentThread().getContextClassLoader().getResourceAsStream(resourceName);
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, "UTF-8"));
        StringBuilder builder = new StringBuilder();
        try {
            String line = reader.readLine();
            while (line != null) {
                builder.append(line).append('\n');
                line = reader.readLine();
            }
        } finally {
            reader.close();
        }
        return builder.toString();
    }
}
