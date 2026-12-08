
package com.hrportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO used by HR to review an employee leave application.
 */
public class LeaveReviewRequest {

    @NotBlank(message = "Review remarks are required")
    @Size(max = 1000, message = "Remarks cannot exceed 1000 characters")
    private String remarks;

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
