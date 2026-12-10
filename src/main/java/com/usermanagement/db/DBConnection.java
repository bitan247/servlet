package com.usermanagement.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // SQL Server JDBC URL — note: encrypt + trustServerCertificate are required by driver 13.x
    private static final String URL =
            "jdbc:sqlserver://localhost:1433;"
                    + "databaseName=UserMangement2;"
                    + "encrypt=true;"
                    + "trustServerCertificate=true;";

    private static final String USER = "sa";        // <-- your SQL Server login
    private static final String PASSWORD = "YourPassword";  // <-- your SQL Server password

    static {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("SQL Server JDBC Driver not found", e);
        }
    }

    private DBConnection() { }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}