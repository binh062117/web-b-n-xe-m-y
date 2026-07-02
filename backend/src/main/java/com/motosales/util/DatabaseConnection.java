package com.motosales.util;

import com.motosales.config.DatabaseConfig;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {
    private static final String SQL_SERVER_DRIVER = "com.microsoft.sqlserver.jdbc.SQLServerDriver";

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        loadDriver();
        return DriverManager.getConnection(
                DatabaseConfig.url(),
                DatabaseConfig.user(),
                DatabaseConfig.password()
        );
    }

    private static void loadDriver() throws SQLException {
        try {
            Class.forName(SQL_SERVER_DRIVER);
        } catch (ClassNotFoundException ex) {
            throw new SQLException("SQL Server JDBC driver is not available", ex);
        }
    }
}
