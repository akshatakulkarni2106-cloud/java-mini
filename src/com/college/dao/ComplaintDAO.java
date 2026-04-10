package com.college.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import com.college.db.DBConnection;

public class ComplaintDAO {

    public static boolean addComplaint(int userId, String complaint, String category) {

        // Validation
        if (complaint == null || complaint.trim().isEmpty()) {
            return false;
        }

        // ✅ FIXED COLUMN NAME (complaint instead of complaint_text)
        String query = "INSERT INTO complaints(user_id, complaint, category, status) VALUES (?, ?, ?, 'Pending')";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            if (con == null) {
                System.out.println("❌ Database connection failed");
                return false;
            }

            ps.setInt(1, userId);
            ps.setString(2, complaint.trim());
            ps.setString(3, category);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Complaint inserted successfully ✅");
                return true;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
}