
package com.hrportal.dto;

/**
 * DTO used to receive the candidate's email address
 * and OTP during email verification.
 */
public class CandidateVerifyOtpRequest {

    // Email address used during candidate registration
    private String email;

    // OTP received by the candidate through email
    private String otp;

    // Default constructor
    public CandidateVerifyOtpRequest() {
    }

    // Getter and Setter for email
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // Getter and Setter for OTP
    public String getOtp() {
        return otp;
    }

    public void setOtp(String otp) {
        this.otp = otp;
    }
}
