package com.company.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {
    private static final String URL = "jdbc:mysql://localhost:3306/company_managements?zeroDateTimeBehavior=CONVERT_TO_NULL";
    private static final String USER = "root";
    private static final String PASSWORD = "";
    
    private static Connection connection;
    
    // Di Database.java
    public static Connection getConnection() throws SQLException {
        System.out.println("Creating new connection...");
        Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
        System.out.println("Connection valid: " + conn.isValid(2));
        return conn;
    }
    
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                connection = null;
                System.out.println("Connection closed successfully!");
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }
}