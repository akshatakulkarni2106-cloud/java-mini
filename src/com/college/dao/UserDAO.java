package com.college.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import com.college.db.DBConnection;

public class UserDAO {

    private static String lastError = "Unknown database error";

    public static String getLastError() {
        return lastError;
    }

    private static void setLastError(String error) {
        lastError = error;
    }

    public static int getUserId(String username, String password) {
        clearLastError();
        String query = "SELECT id FROM users WHERE username = ? AND password = ?";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                setLastError("Unable to connect to the database.");
                return -1;
            }
            try (PreparedStatement ps = con.prepareStatement(query)) {
                ps.setString(1, username);
                ps.setString(2, password);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt("id");
                    }
                }
            }
        } catch (SQLException e) {
            setLastError("Login failed: " + e.getMessage());
            e.printStackTrace();
            return -1;
        }
        setLastError("Invalid username or password.");
        return -1;
    }

    public static boolean login(String username, String password) {
        return getUserId(username, password) != -1;
    }

    private static void clearLastError() {
        lastError = null;
    }

    public static boolean exists(String username) {
        clearLastError();
        String query = "SELECT 1 FROM users WHERE username = ?";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                setLastError("Unable to connect to the database.");
                return false;
            }
            try (PreparedStatement ps = con.prepareStatement(query)) {
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        } catch (SQLException e) {
            setLastError("Database error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public static boolean register(String name, String roll, String phone, String username, String password) {
        clearLastError();
        if (name == null || name.trim().isEmpty()
                || roll == null || roll.trim().isEmpty()
                || phone == null || phone.trim().isEmpty()
                || username == null || username.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            setLastError("Please fill in all fields.");
            return false;
        }

        if (exists(username)) {
            if (lastError == null) {
                setLastError("That username is already taken.");
            }
            return false;
        }

        if (lastError != null) {
            // If exists() failed because the database was unavailable.
            return false;
        }

        String query = "INSERT INTO users(name, roll_no, phone, username, password, role) VALUES (?, ?, ?, ?, ?, 'student')";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                setLastError("Unable to connect to the database.");
                return false;
            }
            try (PreparedStatement ps = con.prepareStatement(query)) {
                ps.setString(1, name);
                ps.setString(2, roll);
                ps.setString(3, phone);
                ps.setString(4, username);
                ps.setString(5, password);
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    setLastError("Registration successful.");
                    
                    return true;
                }
                setLastError("Registration failed. Please try again.");
            }
        } catch (SQLException e) {
            setLastError("Registration failed: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
}

