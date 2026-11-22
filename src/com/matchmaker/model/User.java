package com.matchmaker.model;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;

public abstract class User {
    private int userId;
    private String fullName;
    private String email;
    private String password;
    private String gender;
    private String genderPreference;
    private String city;
    private LocalDate dob;
    private String contactInfo;
    private boolean verified;
    private boolean active;
    private String university;
    private String faculty;
    private String yearOfStudy;
    private String photoPath;
    private String uniIdPath;
    private ArrayList<String> interests;

    public User(int userId, String fullName, String email, String password,
                String gender, String genderPreference, String city, LocalDate dob, String contactInfo,
                boolean verified, boolean active,
                String university, String faculty, String yearOfStudy,
                String photoPath, String uniIdPath) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.gender = gender;
        this.genderPreference = genderPreference;
        this.city = city;
        this.dob = dob;
        this.contactInfo = contactInfo;
        this.verified = verified;
        this.active = active;
        this.university = university;
        this.faculty = faculty;
        this.yearOfStudy = yearOfStudy;
        this.photoPath = photoPath;
        this.uniIdPath = uniIdPath;
        this.interests = new ArrayList<>();
    }

    public abstract String getRoleName();
    public abstract int getDailyLikeLimit();
    public abstract boolean canSeeAdmirers();

    public int getAge() {
        return Period.between(this.dob, LocalDate.now()).getYears();
    }

    // Getters and Setters
    public int getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public String getGender() { return gender; }
    public String getGenderPreference() { return genderPreference; }
    public void setGenderPreference(String genderPreference) { this.genderPreference = genderPreference; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public LocalDate getDob() { return dob; }
    public String getContactInfo() { return contactInfo; }
    public void setContactInfo(String contactInfo) { this.contactInfo = contactInfo; }
    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public String getUniversity() { return university; }
    public void setUniversity(String university) { this.university = university; }
    public String getFaculty() { return faculty; }
    public void setFaculty(String faculty) { this.faculty = faculty; }
    public String getYearOfStudy() { return yearOfStudy; }
    public void setYearOfStudy(String yearOfStudy) { this.yearOfStudy = yearOfStudy; }
    public String getPhotoPath() { return photoPath; }
    public void setPhotoPath(String photoPath) { this.photoPath = photoPath; }
    public String getUniIdPath() { return uniIdPath; }
    public void setUniIdPath(String uniIdPath) { this.uniIdPath = uniIdPath; }
    public ArrayList<String> getInterests() { return interests; }
    public void setInterests(ArrayList<String> interests) { this.interests = interests; }
}