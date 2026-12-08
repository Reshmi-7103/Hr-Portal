
package com.hrportal.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import com.hrportal.entity.LeaveType;

/**
 * Request DTO used by HR to update an employee's yearly leave allocation.
 */
public class LeaveBalanceUpdateRequest {

    /**
     * Type of leave whose allocation needs to be updated.
     */
    @NotNull(message = "Leave type is required.")
    private LeaveType leaveType;

    /**
     * Calendar year for which the allocation is being updated.
     */
    @NotNull(message = "Leave year is required.")
    @Min(value = 2026, message = "Invalid leave year.")
    private Integer leaveYear;

    /**
     * New total number of allocated leave days.
     */
    @NotNull(message = "Allocated days are required.")
    @Min(value = 1, message = "Allocation must be at least 1 day.")
    @Max(value = 365, message = "Allocation cannot exceed 365 days.")
    private Integer allocatedDays;

    public LeaveType getLeaveType() {
        return leaveType;
    }

    public void setLeaveType(LeaveType leaveType) {
        this.leaveType = leaveType;
    }

    public Integer getLeaveYear() {
        return leaveYear;
    }

    public void setLeaveYear(Integer leaveYear) {
        this.leaveYear = leaveYear;
    }

    public Integer getAllocatedDays() {
        return allocatedDays;
    }

    public void setAllocatedDays(Integer allocatedDays) {
        this.allocatedDays = allocatedDays;
    }
}
