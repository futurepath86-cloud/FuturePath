package com.futurepath.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String fullName;

    @NotBlank
    @Email
    @Column(nullable = false, unique = true)
    private String email;

    // Education information
    private String course;
    private String school;

    // Personal profile information
    private String phoneNumber;
    private String address;

    @Column(length = 1000)
    private String bio;

    @Column(length = 2000)
    private String skills;

    private String graduationYear;

    // Student settings
    @Column(length = 20)
    private String theme = "light";

    @Column(length = 30)
    private String accentColor = "purple";

    @Column(length = 10)
    private String language = "en";

    // Password
    @Column(name = "password_hash", length = 100)
    private String passwordHash;

    @Column(nullable = false)
    private String accountStatus = "ACTIVE";

    @Column(nullable = false, updatable = false)
    private LocalDateTime registeredAt;

    @PrePersist
    protected void onCreate() {
        registeredAt = LocalDateTime.now();

        if (accountStatus == null || accountStatus.isBlank()) {
            accountStatus = "ACTIVE";
        }

        if (theme == null || theme.isBlank()) {
            theme = "light";
        }

        if (accentColor == null || accentColor.isBlank()) {
            accentColor = "purple";
        }

        if (language == null || language.isBlank()) {
            language = "en";
        }
    }

    public Student() {
    }

    // ID
    public Long getId() {
        return id;
    }

    // FULL NAME
    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    // EMAIL
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // EDUCATION
    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public String getSchool() {
        return school;
    }

    public void setSchool(String school) {
        this.school = school;
    }

    // PERSONAL INFORMATION
    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    // SKILLS
    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    // GRADUATION YEAR
    public String getGraduationYear() {
        return graduationYear;
    }

    public void setGraduationYear(String graduationYear) {
        this.graduationYear = graduationYear;
    }

    // THEME
    public String getTheme() {
        return theme;
    }

    public void setTheme(String theme) {
        this.theme = theme;
    }

    // ACCENT COLOR
    public String getAccentColor() {
        return accentColor;
    }

    public void setAccentColor(String accentColor) {
        this.accentColor = accentColor;
    }

    // LANGUAGE
    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    // PASSWORD
    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    // ACCOUNT STATUS
    public String getAccountStatus() {
        return accountStatus;
    }

    public void setAccountStatus(String accountStatus) {
        this.accountStatus = accountStatus;
    }

    // REGISTRATION DATE
    public LocalDateTime getRegisteredAt() {
        return registeredAt;
    }
}