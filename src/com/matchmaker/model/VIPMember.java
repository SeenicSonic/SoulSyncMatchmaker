package com.matchmaker.model;

import java.time.LocalDate;

public class VIPMember extends User {
    private LocalDate vipExpiry;

    public VIPMember(int userId, String fullName, String email, String password,
                     String gender, String genderPreference, String city, LocalDate dob, String contactInfo,
                     boolean verified, boolean active, LocalDate vipExpiry,
                     String university, String faculty, String yearOfStudy,
                     String photoPath, String uniIdPath) {
        super(userId, fullName, email, password, gender, genderPreference, city, dob, contactInfo,
              verified, active, university, faculty, yearOfStudy, photoPath, uniIdPath);
        this.vipExpiry = vipExpiry;
    }

    public LocalDate getVipExpiry() { return vipExpiry; }

    @Override public String getRoleName() { return "VIP"; }
    @Override public int getDailyLikeLimit() { return 9999; }
    @Override public boolean canSeeAdmirers() { return true; }
}