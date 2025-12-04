package se.iths.sofia.jdbc.config;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConfig {

    private static DatabaseConfig instance;
    private final Properties properties;


    private DatabaseConfig() {
        properties = new Properties();
        try (InputStream input = ClassLoader.getSystemResourceAsStream("application.properties")) {

            if (input == null) {
                throw new RuntimeException("Could not find file in resources");
            }
            properties.load(input);

        } catch (Exception e) {
            throw new RuntimeException("Failed to load application.properties", e);
        }
    }

    public static DatabaseConfig getInstance() {
        if (instance == null) {
            instance = new DatabaseConfig();
        }
        return instance;
    }


    public String getProperty(String key) {
        return properties.getProperty(key);
    }


    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                getProperty("db.url"),
                getProperty("db.user"),
                getProperty("db.password")
        );
    }


}
