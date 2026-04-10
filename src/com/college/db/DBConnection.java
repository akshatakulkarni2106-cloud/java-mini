package com.college.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
            "jdbc:mysql://127.0.0.1:3306/complaint_db?useSSL=false&allowPublicKeyRetrieval=true&useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC";

    private static final String USER = "root";
    private static final String PASSWORD = "akshu@123"; // ✅ your password

    public static Connection getConnection() {
        try {
            // Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Establish database connection
            Connection con = DriverManager.getConnection(URL, USER, PASSWORD);

            if (con != null && !con.isClosed()) {
                System.out.println("Database Connected Successfully ✅");
                return con;
            }

            System.err.println("❌ Connection object was created but is closed.");
        } catch (ClassNotFoundException e) {
            System.err.println("❌ MySQL JDBC driver not found. Add the driver jar to the classpath.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("❌ Database connection failed. Check the details below:");
            System.err.println("  URL: " + URL);
            System.err.println("  User: " + USER);
            System.err.println("  Password: (hidden)");
            System.err.println("  Make sure the database complaint_db exists and MySQL is running.");
            e.printStackTrace();
        }
        return null;
    }
}