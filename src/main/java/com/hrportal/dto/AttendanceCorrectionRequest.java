
package com.hrportal.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request DTO used by HR to correct an employee attendance record.
 */
public class AttendanceCorrectionRequest {

    @NotNull(message = "Check-in time is required.")
    private LocalDateTime checkInAt;

    private LocalDateTime checkOutAt;

    @NotBlank(message = "Correction reason is required.")
    @Size(max = 1000, message = "Reason cannot exceed 1000 characters.")
    private String reason;

    public LocalDateTime getCheckInAt() {
        return checkInAt;
    }

    public void setCheckInAt(LocalDateTime checkInAt) {
        this.checkInAt = checkInAt;
    }

    public LocalDateTime getCheckOutAt() {
        return checkOutAt;
    }

    public void setCheckOutAt(LocalDateTime checkOutAt) {
        this.checkOutAt = checkOutAt;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
