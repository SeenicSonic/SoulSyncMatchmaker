package com.matchmaker.service;

import com.matchmaker.exception.DailyLimitExceededException;
import com.matchmaker.model.User;
import com.matchmaker.util.DBConnection;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;
import java.time.LocalDateTime;

public class MatchService {

    // Returns true if mutual match occurred!
    public boolean swipeUser(User swiper, int targetId, String action)
            throws DailyLimitExceededException, SQLException {

        try (Connection conn = DBConnection.getConnection()) {
            // 1. Check daily limit for LIKEs using Polymorphism
            if ("LIKE".equalsIgnoreCase(action)) {
                int todayLikes = countLikesLast24Hours(conn, swiper.getUserId());
                if (todayLikes >= swiper.getDailyLikeLimit()) {
                    throw new DailyLimitExceededException(
                        "Daily limit of " + swiper.getDailyLikeLimit() + " likes reached! Upgrade to VIP for unlimited likes."
                    );
                }
            }

            // 2. Record the swipe
            String insertSwipe = "INSERT INTO swipes (swiper_id, target_id, action) VALUES (?, ?, ?) " +
                                 "ON DUPLICATE KEY UPDATE action = ?, swiped_at = NOW()";
            try (PreparedStatement ps = conn.prepareStatement(insertSwipe)) {
                ps.setInt(1, swiper.getUserId());
                ps.setInt(2, targetId);
                ps.setString(3, action);
                ps.setString(4, action);
                ps.executeUpdate();
            }

            // 3. Check if target user already liked the swiper
            if ("LIKE".equalsIgnoreCase(action) && hasLikedBack(conn, targetId, swiper.getUserId())) {
                createMutualMatch(conn, swiper.getUserId(), targetId);
                return true;
            }
            return false;
        }
    }

    private int countLikesLast24Hours(Connection conn, int userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM swipes WHERE swiper_id = ? AND action = 'LIKE' " +
                     "AND swiped_at >= NOW() - INTERVAL 1 DAY";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private boolean hasLikedBack(Connection conn, int targetId, int swiperId) throws SQLException {
        String sql = "SELECT 1 FROM swipes WHERE swiper_id = ? AND target_id = ? AND action = 'LIKE'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, targetId);
            ps.setInt(2, swiperId);
            return ps.executeQuery().next();
        }
    }

    private void createMutualMatch(Connection conn, int user1, int user2) throws SQLException {
        String sql = "INSERT INTO matches (user1_id, user2_id) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, user1);
            ps.setInt(2, user2);
            ps.executeUpdate();
        }
    }

    // FILE HANDLING: Export mutual match contact card to a .txt file
    public String exportContactCard(User currentUser, User matchedUser) throws IOException {
        String fileName = "Match_" + matchedUser.getFullName().replaceAll("\\s+", "_") + ".txt";
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writer.write("=== SOULSYNC MUTUAL MATCH CONTACT CARD ===\n");
            writer.write("Generated On: " + LocalDateTime.now() + "\n");
            writer.write("Matched For : " + currentUser.getFullName() + "\n");
            writer.write("------------------------------------------\n");
            writer.write("Match Name  : " + matchedUser.getFullName() + " (" + matchedUser.getAge() + ")\n");
            writer.write("City        : " + matchedUser.getCity() + "\n");
            writer.write("Interests   : " + String.join(", ", matchedUser.getInterests()) + "\n");
            writer.write("Contact Info: " + matchedUser.getContactInfo() + "\n");
            writer.write("==========================================\n");
        }
        return fileName;
    }
}