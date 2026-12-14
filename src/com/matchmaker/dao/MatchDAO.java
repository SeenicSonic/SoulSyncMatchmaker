package com.matchmaker.dao;

import com.matchmaker.model.*;
import com.matchmaker.util.DBConnection;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class MatchDAO {

    public ArrayList<Object[]> getMutualMatches(int userId) throws SQLException {
        ArrayList<Object[]> list = new ArrayList<>();
        String sql = "SELECT m.match_id, u.* FROM matches m " +
                     "JOIN users u ON (u.user_id = CASE WHEN m.user1_id = ? THEN m.user2_id ELSE m.user1_id END) " +
                     "WHERE m.user1_id = ? OR m.user2_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            ps.setInt(3, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                int matchId = rs.getInt("match_id");
                User partner = buildUser(conn, rs);
                list.add(new Object[]{ matchId, partner });
            }
        }
        return list;
    }

    public void sendDateProposal(int matchId, int senderId, String activity, String venue, LocalDateTime dateTime) throws SQLException {
        String sql = "INSERT INTO date_proposals (match_id, sender_id, activity, venue, proposed_date) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, matchId);
            ps.setInt(2, senderId);
            ps.setString(3, activity);
            ps.setString(4, venue);
            ps.setTimestamp(5, Timestamp.valueOf(dateTime));
            ps.executeUpdate();
        }
    }

    public ArrayList<String[]> getDateProposals(int userId) throws SQLException {
        ArrayList<String[]> list = new ArrayList<>();
        String sql = "SELECT dp.proposal_id, u.full_name, dp.activity, dp.venue, dp.proposed_date, dp.status " +
                     "FROM date_proposals dp " +
                     "JOIN matches m ON dp.match_id = m.match_id " +
                     "JOIN users u ON dp.sender_id = u.user_id " +
                     "WHERE m.user1_id = ? OR m.user2_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new String[]{
                    String.valueOf(rs.getInt("proposal_id")),
                    rs.getString("full_name"),
                    rs.getString("activity"),
                    rs.getString("venue"),
                    rs.getTimestamp("proposed_date").toLocalDateTime().toString().replace("T", " "),
                    rs.getString("status")
                });
            }
        }
        return list;
    }

    public void respondToProposal(int proposalId, String status) throws SQLException {
        String sql = "UPDATE date_proposals SET status = ? WHERE proposal_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, proposalId);
            ps.executeUpdate();
        }
    }

    public ArrayList<String[]> getAdmirers(int userId) throws SQLException {
        ArrayList<String[]> list = new ArrayList<>();
        String sql = "SELECT u.user_id, u.full_name, u.gender, u.city FROM swipes s " +
                     "JOIN users u ON s.swiper_id = u.user_id " +
                     "WHERE s.target_id = ? AND s.action = 'LIKE' " +
                     "AND s.swiper_id NOT IN (SELECT target_id FROM swipes WHERE swiper_id = ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new String[]{
                    String.valueOf(rs.getInt("user_id")),
                    rs.getString("full_name"),
                    rs.getString("gender"),
                    rs.getString("city")
                });
            }
        }
        return list;
    }

    public void upgradeToVIP(int userId) throws SQLException {
        String sql = "UPDATE users SET role = 'VIP', vip_expiry = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(LocalDate.now().plusMonths(1)));
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    public void reportUser(int reporterId, int reportedId, String reason) throws SQLException {
        String sql = "INSERT INTO reports (reporter_id, reported_id, reason) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reporterId);
            ps.setInt(2, reportedId);
            ps.setString(3, reason);
            ps.executeUpdate();
        }
    }

    private User buildUser(Connection conn, ResultSet rs) throws SQLException {
        int id = rs.getInt("user_id");
        String role = rs.getString("role");
        LocalDate dob = rs.getDate("dob").toLocalDate();
        String genderPref = rs.getString("gender_preference");
        String university = rs.getString("university");
        String faculty = rs.getString("faculty");
        String yearOfStudy = rs.getString("year_of_study");
        String photoPath = rs.getString("photo_path");
        String uniIdPath = rs.getString("uni_id_path");

        User u;
        if ("VIP".equals(role)) {
            Date exp = rs.getDate("vip_expiry");
            u = new VIPMember(id, rs.getString("full_name"), rs.getString("email"), rs.getString("password"),
                    rs.getString("gender"), genderPref, rs.getString("city"), dob, rs.getString("contact_info"),
                    rs.getBoolean("is_verified"), rs.getBoolean("is_active"),
                    exp != null ? exp.toLocalDate() : LocalDate.now().plusMonths(1),
                    university, faculty, yearOfStudy, photoPath, uniIdPath);
        } else {
            u = new StandardMember(id, rs.getString("full_name"), rs.getString("email"), rs.getString("password"),
                    rs.getString("gender"), genderPref, rs.getString("city"), dob, rs.getString("contact_info"),
                    rs.getBoolean("is_verified"), rs.getBoolean("is_active"),
                    university, faculty, yearOfStudy, photoPath, uniIdPath);
        }

        ArrayList<String> interests = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT interest_name FROM user_interests WHERE user_id = ?")) {
            ps.setInt(1, id);
            ResultSet irs = ps.executeQuery();
            while (irs.next()) interests.add(irs.getString("interest_name"));
        }
        u.setInterests(interests);
        return u;
    }
}
//hiiiiii
