
package com.hrportal.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

/**
 * Stores year-wise company leave policies and annual allocations.
 */
@Entity
@Table(
    name = "leave_policies",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_leave_policy_type_year",
            columnNames = {"leave_type", "policy_year"}
        )
    }
)
public class LeavePolicy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "leave_type", nullable = false, length = 30)
    private LeaveType leaveType;

    @Column(name = "policy_year", nullable = false)
    private Integer policyYear;

    @Column(name = "annual_allocation", nullable = false)
    private Integer annualAllocation;

    @Column(name = "carry_forward_allowed", nullable = false)
    private Boolean carryForwardAllowed = false;

    @Column(name = "max_carry_forward_days")
    private Integer maxCarryForwardDays;

    @Column(nullable = false)
    private Boolean active = true;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    /**
     * Initializes policy creation timestamp.
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    /**
     * Updates policy modification timestamp.
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Getters and Setters

    public Long getId() {
        return id;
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

    public Integer getMaxCarryForwardDays() {
        return maxCarryForwardDays;
    }

    public void setMaxCarryForwardDays(Integer maxCarryForwardDays) {
        this.maxCarryForwardDays = maxCarryForwardDays;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
