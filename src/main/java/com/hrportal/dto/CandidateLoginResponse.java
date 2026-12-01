
package com.hrportal.dto;

/**
 * DTO used to return candidate login information
 * and authentication token after successful login.
 */
public class CandidateLoginResponse {

    // JWT authentication token
    private String token;

    // Candidate's basic profile information
    private Long candidateId;
    private String fullName;
    private String email;
    private String role;

    // Default constructor
    public CandidateLoginResponse() {
    }

    // Parameterized constructor
    public CandidateLoginResponse(
            String token,
            Long candidateId,
            String fullName,
            String email,
            String role) {

        this.token = token;
        this.candidateId = candidateId;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
    }

    // Getters and Setters

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Long getCandidateId() {
        return candidateId;
    }

    public void setCandidateId(Long candidateId) {
        this.candidateId = candidateId;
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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
