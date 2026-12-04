package com.hrportal.dto;

/**
 * Response DTO returned after successful employee OTP verification.
 * Contains a temporary activation token required for password setup.
 */
public class EmployeeVerifyOtpResponse {

    private String message;
    private String activationToken;

    public EmployeeVerifyOtpResponse() {
    }

    public EmployeeVerifyOtpResponse(String message, String activationToken) {
        this.message = message;
        this.activationToken = activationToken;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getActivationToken() {
        return activationToken;
    }

    public void setActivationToken(String activationToken) {
        this.activationToken = activationToken;
    }
}