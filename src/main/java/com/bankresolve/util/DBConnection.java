
package com.bankresolve.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {

    private static final String URL = getConfig(
            "BR_DB_URL",
            "jdbc:mysql://localhost:3306/bankresolve_db"
                    + "?useSSL=false"
                    + "&allowPublicKeyRetrieval=true"
                    + "&serverTimezone=UTC"
    );

    private static final String USER = getConfig("BR_DB_USER", null);
    private static final String PASS = getConfig("BR_DB_PASS", null);

    private DBConnection() {
    }

    private static String getConfig(String key, String defaultValue) {
        String value = System.getProperty(key);

        if (value == null || value.isBlank()) {
            value = System.getenv(key);
        }

        if (value == null || value.isBlank()) {
            return defaultValue;
        }

        return value;
    }

    public static Connection get() throws SQLException {

        if (USER == null || PASS == null) {
            throw new SQLException(
                    "Database credentials are missing. "
                    + "Configure BR_DB_USER and BR_DB_PASS."
            );
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "MySQL JDBC Driver not found.", e
            );
        }

        return DriverManager.getConnection(URL, USER, PASS);
    }
}
