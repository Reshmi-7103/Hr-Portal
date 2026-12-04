
package com.hrportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for setting an employee account password
 * after successful email OTP verification.
 */
public class EmployeeSetPasswordRequest {

    // One-time token received after successful OTP verification
    @NotBlank(message = "Activation token is required.")
    private String activationToken;

    // New employee password
    @NotBlank(message = "Password is required.")
    @Size(min = 8, max = 72,
            message = "Password must contain between 8 and 72 characters.")
    private String password;

    // Password confirmation
    @NotBlank(message = "Confirm password is required.")
    private String confirmPassword;

    public EmployeeSetPasswordRequest() {
    }

    public String getActivationToken() {
        return activationToken;
    }

    public void setActivationToken(String activationToken) {
        this.activationToken = activationToken;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}
