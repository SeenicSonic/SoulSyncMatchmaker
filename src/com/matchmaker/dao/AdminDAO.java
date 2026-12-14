package com.matchmaker.dao;

import com.matchmaker.exception.InvalidInputException;
import com.matchmaker.util.DBConnection;
import java.io.File;
import java.sql.*;
import java.util.ArrayList;

public class AdminDAO {

    public ArrayList<String[]> getAllMembers() throws SQLException {
        ArrayList<String[]> list = new ArrayList<>();
        String sql = "SELECT user_id, full_name, university, role, uni_id_path, is_verified, is_active FROM users WHERE role != 'ADMIN'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String idPath = rs.getString("uni_id_path");
                boolean hasId = (idPath != null && !idPath.trim().isEmpty());
                list.add(new String[]{
                    String.valueOf(rs.getInt("user_id")),
                    rs.getString("full_name"),
                    rs.getString("university"),
                    rs.getString("role"),
                    hasId ? "Uploaded" : "Missing",
                    rs.getBoolean("is_verified") ? "Yes" : "No",
                    rs.getBoolean("is_active") ? "Active" : "Deactivated"
                });
            }
        }
        return list;
    }

    public String getUserUniIdPath(int userId) throws SQLException {
        String sql = "SELECT uni_id_path FROM users WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("uni_id_path");
            }
        }
        return null;
    }

    public void verifyUser(int userId) throws InvalidInputException, SQLException {
        String idPath = getUserUniIdPath(userId);
        if (idPath == null || idPath.trim().isEmpty() || !new File(idPath).exists()) {
            throw new InvalidInputException("Verification blocked: User has not uploaded a valid University ID picture.");
        }

        String sql = "UPDATE users SET is_verified = TRUE WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    public ArrayList<String[]> getAllReports() throws SQLException {
        ArrayList<String[]> list = new ArrayList<>();
        String sql = "SELECT r.report_id, u1.full_name AS reporter, u2.user_id AS reported_id, u2.full_name AS reported, r.reason, r.status " +
                     "FROM reports r " +
                     "JOIN users u1 ON r.reporter_id = u1.user_id " +
                     "JOIN users u2 ON r.reported_id = u2.user_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new String[]{
                    String.valueOf(rs.getInt("report_id")),
                    rs.getString("reporter"),
                    String.valueOf(rs.getInt("reported_id")),
                    rs.getString("reported"),
                    rs.getString("reason"),
                    rs.getString("status")
                });
            }
        }
        return list;
    } //change

    public void resolveReport(int reportId) throws SQLException {
        String sql = "UPDATE reports SET status = 'RESOLVED' WHERE report_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reportId);
            ps.executeUpdate();
        }
    }
}

//hi
