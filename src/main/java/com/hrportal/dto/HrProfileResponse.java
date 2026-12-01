package com.hrportal.dto;

import java.time.LocalDate;

public class HrProfileResponse {

    private Long id;
    private String name;
    private String email;
    private String phone;
    private LocalDate dateOfBirth;
    private LocalDate dateOfJoining;
    private String profilePhotoUrl;
    private String status;

    public HrProfileResponse() {
    }

    public HrProfileResponse(Long id, String name, String email,
            String phone, LocalDate dateOfBirth,
            LocalDate dateOfJoining, String profilePhotoUrl,
            String status) {

        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.dateOfBirth = dateOfBirth;
        this.dateOfJoining = dateOfJoining;
        this.profilePhotoUrl = profilePhotoUrl;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public LocalDate getDateOfJoining() {
        return dateOfJoining;
    }

    public String getProfilePhotoUrl() {
        return profilePhotoUrl;
    }

    public String getStatus() {
        return status;
    }
}