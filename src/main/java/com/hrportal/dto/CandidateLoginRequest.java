
package com.hrportal.dto;

/**
 * DTO used to receive candidate login credentials
 * from the frontend.
 */
public class CandidateLoginRequest {

    // Candidate's registered email address
    private String email;

    // Candidate's login password
    private String password;

    // Default constructor
    public CandidateLoginRequest() {
    }

    // Getter and Setter for email
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // Getter and Setter for password
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
