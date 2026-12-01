
package com.hrportal.dto;

/**
 * Request DTO for updating a candidate's application status.
 * HR can use this to move an application through the hiring process.
 */
public class JobApplicationStatusUpdateRequest {

    private String applicationStatus;

    // Default constructor
    public JobApplicationStatusUpdateRequest() {
    }

    // Getter and setter

    public String getApplicationStatus() {
        return applicationStatus;
    }

    public void setApplicationStatus(String applicationStatus) {
        this.applicationStatus = applicationStatus;
    }
}
