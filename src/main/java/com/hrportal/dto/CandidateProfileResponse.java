
package com.hrportal.dto;

import java.time.LocalDate;

/**
 * DTO used to return candidate profile information
 * to the frontend dashboard.
 *
 * Sensitive information such as password is excluded.
 */
public class CandidateProfileResponse {

    // Candidate identification
    private Long id;
    private String fullName;
    private String email;
    private String phone;

    // Personal information
    private LocalDate dateOfBirth;
    private String address;
    private String city;

    // Educational information
    private String highestQualification;
    private String collegeName;
    private Integer passingYear;

    // Professional information
    private String skills;
    private String experienceLevel;

    // Account information
    private String accountStatus;

    // Resume information
    private String resumeUrl;

    // Default constructor
    public CandidateProfileResponse() {
    }

    // Parameterized constructor
    public CandidateProfileResponse(
            Long id,
            String fullName,
            String email,
            String phone,
            LocalDate dateOfBirth,
            String address,
            String city,
            String highestQualification,
            String collegeName,
            Integer passingYear,
            String skills,
            String experienceLevel,
            String accountStatus,
            String resumeUrl) {

        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.dateOfBirth = dateOfBirth;
        this.address = address;
        this.city = city;
        this.highestQualification = highestQualification;
        this.collegeName = collegeName;
        this.passingYear = passingYear;
        this.skills = skills;
        this.experienceLevel = experienceLevel;
        this.accountStatus = accountStatus;
        this.resumeUrl = resumeUrl;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getHighestQualification() {
        return highestQualification;
    }

    public void setHighestQualification(String highestQualification) {
        this.highestQualification = highestQualification;
    }

    public String getCollegeName() {
        return collegeName;
    }

    public void setCollegeName(String collegeName) {
        this.collegeName = collegeName;
    }

    public Integer getPassingYear() {
        return passingYear;
    }

    public void setPassingYear(Integer passingYear) {
        this.passingYear = passingYear;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public String getExperienceLevel() {
        return experienceLevel;
    }

    public void setExperienceLevel(String experienceLevel) {
        this.experienceLevel = experienceLevel;
    }

    public String getAccountStatus() {
        return accountStatus;
    }

    public void setAccountStatus(String accountStatus) {
        this.accountStatus = accountStatus;
    }

    public String getResumeUrl() {
        return resumeUrl;
    }

    public void setResumeUrl(String resumeUrl) {
        this.resumeUrl = resumeUrl;
    }
}
