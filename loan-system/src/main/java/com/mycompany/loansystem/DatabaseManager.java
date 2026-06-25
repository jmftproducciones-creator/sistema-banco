package com.mycompany.loansystem;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseManager {
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/loan_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "root";

    private DatabaseManager() {
    }

    public static Connection getConnection() throws SQLException {
        ensureDriverAvailable();
        return DriverManager.getConnection(
                getSetting("LOAN_DB_URL", DEFAULT_URL),
                getSetting("LOAN_DB_USER", DEFAULT_USER),
                getSetting("LOAN_DB_PASSWORD", DEFAULT_PASSWORD));
    }

    private static void ensureDriverAvailable() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(
                    "No se encontro el driver JDBC de MySQL. Agregue mysql-connector-j al classpath o a Maven.",
                    e);
        }
    }

    private static String getSetting(String key, String defaultValue) {
        String value = System.getenv(key);
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        return value.trim();
    }
}
