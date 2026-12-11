package com.hrportal.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

// Holds HR account details for Super Admin management.
public class HrManagementResponse {

    private Long id;
    private String name;
    private String email;
    private String phone;
    private LocalDate dateOfBirth;
    private LocalDate dateOfJoining;
    private String status;
    private boolean active;
    private LocalDateTime createdAt;

    public HrManagementResponse(
            Long id,
            String name,
            String email,
            String phone,
            LocalDate dateOfBirth,
            LocalDate dateOfJoining,
            String status,
            boolean active,
            LocalDateTime createdAt) {

        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.dateOfBirth = dateOfBirth;
        this.dateOfJoining = dateOfJoining;
        this.status = status;
        this.active = active;
        this.createdAt = createdAt;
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

    public String getStatus() {
        return status;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}