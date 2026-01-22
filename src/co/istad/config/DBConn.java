package co.istad.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConn {
    private static final String URL =
            "jdbc:postgresql://localhost:5432/a01_elearning_db";
    private static final String USER = "postgres";
    private static final String PASSWORD = "9903";

    private DBConn() {}
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
