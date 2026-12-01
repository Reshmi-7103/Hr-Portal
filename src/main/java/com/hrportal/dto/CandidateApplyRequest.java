
package com.hrportal.dto;

/**
 * Request DTO for submitting a job application.
 * Candidate selects the resume version to submit and confirms the application.
 */
public class CandidateApplyRequest {

    // ID of the resume selected for this application
    private Long resumeId;

    // Final confirmation before submitting the application
    private Boolean confirmApplication;

    // Default constructor
    public CandidateApplyRequest() {
    }

    // Getters and setters

    public Long getResumeId() {
        return resumeId;
    }

    public void setResumeId(Long resumeId) {
        this.resumeId = resumeId;
    }

    public Boolean getConfirmApplication() {
        return confirmApplication;
    }

    public void setConfirmApplication(Boolean confirmApplication) {
        this.confirmApplication = confirmApplication;
    }
}
