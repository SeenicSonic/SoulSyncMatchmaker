package com.matchmaker.dao;

import com.matchmaker.exception.*;
import com.matchmaker.model.*;
import com.matchmaker.util.DBConnection;
import java.sql.*;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;

public class UserDAO {

    public User login(String email, String password) throws UnauthorizedAccessException, SQLException {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            String sql = "SELECT * FROM users WHERE email = ? AND password = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, email.trim());
            ps.setString(2, password);
            rs = ps.executeQuery();

            if (rs.next()) {
                if (!rs.getBoolean("is_active")) {
                    throw new UnauthorizedAccessException("Your account has been deactivated by an Admin.");
                }
                User user = mapRowToUser(rs);
                user.setInterests(getUserInterests(user.getUserId()));
                return user;
            } else {
                throw new UnauthorizedAccessException("Invalid email or password.");
            }
        } finally {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            if (conn != null) conn.close();
        }
    }

    public void registerMember(String name, String email, String password,
                               String gender, String genderPreference,
                               String city, LocalDate dob, String contact,
                               String university, String faculty, String yearOfStudy,
                               String photoPath, String uniIdPath, ArrayList<String> interests)
            throws InvalidInputException, DuplicateRecordException, SQLException {

        if (name.trim().isEmpty() || email.trim().isEmpty() || !email.contains("@")) {
            throw new InvalidInputException("Please enter a valid name and email address.");
        }
        if (university.trim().isEmpty() || faculty.trim().isEmpty()) {
            throw new InvalidInputException("Please enter your University and Faculty name.");
        }
        if (uniIdPath == null || uniIdPath.trim().isEmpty()) {
            throw new InvalidInputException("Uploading a picture of your University ID is compulsory.");
        }
        if (Period.between(dob, LocalDate.now()).getYears() < 18) {
            throw new InvalidInputException("You must be at least 18 years old to register.");
        }

        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBConnection.getConnection();
            String sql = "INSERT INTO users (full_name, email, password, role, gender, gender_preference, city, dob, contact_info, university, faculty, year_of_study, photo_path, uni_id_path) " +
                         "VALUES (?, ?, ?, 'STANDARD', ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, name.trim());
            ps.setString(2, email.trim());
            ps.setString(3, password);
            ps.setString(4, gender);
            ps.setString(5, genderPreference);
            ps.setString(6, city.trim());
            ps.setDate(7, Date.valueOf(dob));
            ps.setString(8, contact.trim());
            ps.setString(9, university.trim());
            ps.setString(10, faculty.trim());
            ps.setString(11, yearOfStudy);
            ps.setString(12, photoPath);
            ps.setString(13, uniIdPath);
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                int newUserId = keys.getInt(1);
                saveUserInterests(conn, newUserId, interests);
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DuplicateRecordException("An account with this email already exists.");
        } finally {
            if (ps != null) ps.close();
            if (conn != null) conn.close();
        }
    }

    // Overloaded search method 1: Filter by feed preference and city
    public ArrayList<User> searchCandidates(User currentUser, String city) throws SQLException {
        return searchCandidates(currentUser, city, false);
    }

    // Overloaded search method 2: Filter by feed preference, city, and verified status
    public ArrayList<User> searchCandidates(User currentUser, String city, boolean verifiedOnly) throws SQLException {
        ArrayList<User> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM users WHERE user_id != ? AND role != 'ADMIN' AND is_active = TRUE");

        String pref = currentUser.getGenderPreference();
        if ("Boys".equalsIgnoreCase(pref)) {
            sql.append(" AND gender = 'Male'");
        } else if ("Girls".equalsIgnoreCase(pref)) {
            sql.append(" AND gender = 'Female'");
        }

        if (city != null && !city.trim().isEmpty()) {
            sql.append(" AND city LIKE ?");
        }
        if (verifiedOnly) {
            sql.append(" AND is_verified = TRUE");
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setInt(1, currentUser.getUserId());
            if (city != null && !city.trim().isEmpty()) {
                ps.setString(2, "%" + city.trim() + "%");
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                User u = mapRowToUser(rs);
                u.setInterests(getUserInterests(u.getUserId()));
                list.add(u);
            }
        }
        return list;
    }

    public void updateProfile(int userId, String newCity, String newContact, String newPreference) throws SQLException {
        String sql = "UPDATE users SET city = ?, contact_info = ?, gender_preference = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newCity);
            ps.setString(2, newContact);
            ps.setString(3, newPreference);
            ps.setInt(4, userId);
            ps.executeUpdate();
        }
    }

    public void updateProfilePhoto(int userId, String photoPath) throws SQLException {
        String sql = "UPDATE users SET photo_path = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, photoPath);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    public void updateUniIdPhoto(int userId, String uniIdPath) throws SQLException {
        String sql = "UPDATE users SET uni_id_path = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, uniIdPath);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    public void deactivateUser(int userId) throws SQLException {
        String sql = "UPDATE users SET is_active = FALSE WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    private void saveUserInterests(Connection conn, int userId, ArrayList<String> interests) throws SQLException {
        String sql = "INSERT INTO user_interests (user_id, interest_name) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (String interest : interests) {
                ps.setInt(1, userId);
                ps.setString(2, interest.trim());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private ArrayList<String> getUserInterests(int userId) throws SQLException {
        ArrayList<String> interests = new ArrayList<>();
        String sql = "SELECT interest_name FROM user_interests WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                interests.add(rs.getString("interest_name"));
            }
        }
        return interests;
    }

    private User mapRowToUser(ResultSet rs) throws SQLException {
        int id = rs.getInt("user_id");
        String name = rs.getString("full_name");
        String email = rs.getString("email");
        String pass = rs.getString("password");
        String role = rs.getString("role");
        String gender = rs.getString("gender");
        String genderPref = rs.getString("gender_preference");
        String city = rs.getString("city");
        LocalDate dob = rs.getDate("dob").toLocalDate();
        String contact = rs.getString("contact_info");
        boolean verified = rs.getBoolean("is_verified");
        boolean active = rs.getBoolean("is_active");
        String university = rs.getString("university");
        String faculty = rs.getString("faculty");
        String yearOfStudy = rs.getString("year_of_study");
        String photoPath = rs.getString("photo_path");
        String uniIdPath = rs.getString("uni_id_path");

        if ("ADMIN".equals(role)) {
            return new Admin(id, name, email, pass, gender, genderPref, city, dob, contact,
                             verified, active, university, faculty, yearOfStudy, photoPath, uniIdPath);
        } else if ("VIP".equals(role)) {
            Date exp = rs.getDate("vip_expiry");
            LocalDate expiryDate = (exp != null) ? exp.toLocalDate() : LocalDate.now().plusMonths(1);
            return new VIPMember(id, name, email, pass, gender, genderPref, city, dob, contact,
                                 verified, active, expiryDate, university, faculty, yearOfStudy, photoPath, uniIdPath);
        } else {
            return new StandardMember(id, name, email, pass, gender, genderPref, city, dob, contact,
                                      verified, active, university, faculty, yearOfStudy, photoPath, uniIdPath);
        }
    }
}