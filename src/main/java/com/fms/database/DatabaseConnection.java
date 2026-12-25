package com.fms.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {
    private static final String LOCAL_URL =
            "jdbc:mysql://127.0.0.1:3306/football_management?serverTimezone=UTC";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException exception) {
            throw new ExceptionInInitializerError("MySQL JDBC driver is missing from the runtime classpath.");
        }
    }

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        String url = System.getenv("FBMS_DB_URL");
        String user = System.getenv("FBMS_DB_USERNAME");
        String password = System.getenv("FBMS_DB_PASSWORD");
        if (url == null || url.isBlank()) url = LOCAL_URL;
        if (user == null || user.isBlank()) user = "root";
        if (password == null && LOCAL_URL.equals(url) && "root".equals(user)) {
            var file = java.nio.file.Path.of(".env.mysql-password");
            if (java.nio.file.Files.isRegularFile(file)) {
                try {
                    password = java.nio.file.Files.readString(file).stripTrailing();
                } catch (java.io.IOException e) {
                    throw new SQLException("Cannot read the local MySQL password file.", e);
                }
            }
        }
        if (password == null) throw new SQLException("Set FBMS_DB_PASSWORD and restart FBMS.");
        return DriverManager.getConnection(url, user, password);
    }
}
