
package com.hrportal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Request DTO for verifying the employee account activation OTP.
 */
public class EmployeeVerifyOtpRequest {

    @NotBlank(message = "Official email is required.")
    @Email(message = "Please provide a valid email address.")
    private String email;

    @NotBlank(message = "OTP is required.")
    @Pattern(regexp = "^[0-9]{6}$", message = "OTP must contain exactly 6 digits.")
    private String otp;

    public EmployeeVerifyOtpRequest() {
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getOtp() {
        return otp;
    }

    public void setOtp(String otp) {
        this.otp = otp;
    }
}
