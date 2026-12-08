
package com.hrportal.dto;

import com.hrportal.entity.LeaveType;

/**
 * Represents the yearly leave policy details
 * returned to HR users.
 */
public class LeavePolicyResponse {

    private Long id;
    private LeaveType leaveType;
    private Integer policyYear;
    private Integer annualAllocation;
    private Boolean carryForwardAllowed;
    private Boolean active;

    public LeavePolicyResponse() {
    }

    public LeavePolicyResponse(
            Long id,
            LeaveType leaveType,
            Integer policyYear,
            Integer annualAllocation,
            Boolean carryForwardAllowed,
            Boolean active) {

        this.id = id;
        this.leaveType = leaveType;
        this.policyYear = policyYear;
        this.annualAllocation = annualAllocation;
        this.carryForwardAllowed = carryForwardAllowed;
        this.active = active;
    }

    // Getters and setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public Boolean getCarryForwardAllowed() {
        return carryForwardAllowed;
    }

    public void setCarryForwardAllowed(Boolean carryForwardAllowed) {
        this.carryForwardAllowed = carryForwardAllowed;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
