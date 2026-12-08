
package com.hrportal.dto;

import com.hrportal.entity.LeaveType;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Stores the request details for creating or updating
 * a yearly company leave policy.
 */
public class LeavePolicyRequest {

    @NotNull(message = "Leave type is required")
    private LeaveType leaveType;

    @NotNull(message = "Policy year is required")
    @Min(value = 2026, message = "Policy year must be 2026 or later")
    private Integer policyYear;

    @NotNull(message = "Annual allocation is required")
    @Min(value = 1, message = "Annual allocation must be at least 1 day")
    @Max(value = 365, message = "Annual allocation cannot exceed 365 days")
    private Integer annualAllocation;

    // Getters and setters

    public LeaveType getLeaveType() {
        return leaveType;
    }

    public void setLeaveType(LeaveType leaveType) {
        this.leaveType = leaveType;
    }

    public Integer getPolicyYear() {
        return policyYear;
    }

    public void setPolicyYear(Integer policyYear) {
        this.policyYear = policyYear;
    }

    public Integer getAnnualAllocation() {
        return annualAllocation;
    }

    public void setAnnualAllocation(Integer annualAllocation) {
        this.annualAllocation = annualAllocation;
    }
}
