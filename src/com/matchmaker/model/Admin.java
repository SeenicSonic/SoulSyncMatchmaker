package com.matchmaker.model;

import java.time.LocalDate;

public class Admin extends User {
    public Admin(int userId, String fullName, String email, String password,
                 String gender, String genderPreference, String city, LocalDate dob, String contactInfo,
                 boolean verified, boolean active,
                 String university, String faculty, String yearOfStudy,
                 String photoPath, String uniIdPath) {
        super(userId, fullName, email, password, gender, genderPreference, city, dob, contactInfo,
              verified, active, university, faculty, yearOfStudy, photoPath, uniIdPath);
    }

    @Override public String getRoleName() { return "ADMIN"; }
    @Override public int getDailyLikeLimit() { return 0; }
    @Override public boolean canSeeAdmirers() { return false; }
}