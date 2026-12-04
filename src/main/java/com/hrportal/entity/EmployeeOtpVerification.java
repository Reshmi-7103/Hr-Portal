
package com.hrportal.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entity for storing employee email activation OTP details
 * and temporary password-setup authorization.
 */
@Entity
@Table(name = "employee_otp_verifications")
public class EmployeeOtpVerification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Registered employee email address
    @Column(nullable = false)
    private String email;

    // Hashed OTP value
    @Column(nullable = false)
    private String otpHash;

    // OTP expiration time
    @Column(nullable = false)
    private LocalDateTime expiresAt;

    // Indicates whether the OTP has been verified
    @Column(nullable = false)
    private boolean verified = false;

    // OTP creation timestamp
    @Column(nullable = false)
    private LocalDateTime createdAt;

    // Number of incorrect OTP attempts
    @Column(nullable = false)
    private int attempts = 0;

    // Hashed temporary token used for password setup
    @Column(length = 64)
    private String activationTokenHash;

    // Expiration time of the temporary activation token
    private LocalDateTime activationTokenExpiresAt;

    public EmployeeOtpVerification() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getOtpHash() {
        return otpHash;
    }

    public void setOtpHash(String otpHash) {
        this.otpHash = otpHash;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public int getAttempts() {
        return attempts;
    }

    public void setAttempts(int attempts) {
        this.attempts = attempts;
    }

    public String getActivationTokenHash() {
        return activationTokenHash;
    }

    public void setActivationTokenHash(String activationTokenHash) {
        this.activationTokenHash = activationTokenHash;
    }

    public LocalDateTime getActivationTokenExpiresAt() {
        return activationTokenExpiresAt;
    }

    public void setActivationTokenExpiresAt(
            LocalDateTime activationTokenExpiresAt) {
        this.activationTokenExpiresAt = activationTokenExpiresAt;
    }
}
