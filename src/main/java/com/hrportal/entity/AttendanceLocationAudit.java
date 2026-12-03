
package com.hrportal.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

/**
 * Entity for maintaining GPS verification audit records
 * for employee attendance check-in and check-out attempts.
 */
@Entity
@Table(name = "attendance_location_audits")
public class AttendanceLocationAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Employee who attempted the attendance action.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    /**
     * Related attendance record.
     * Nullable because failed check-in attempts may not create attendance.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "attendance_id")
    private Attendance attendance;

    /**
     * CHECK_IN or CHECK_OUT.
     */
    @Column(name = "action_type", nullable = false)
    private String actionType;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    /**
     * GPS accuracy reported by the device, in metres.
     */
    @Column(name = "location_accuracy")
    private Double locationAccuracy;

    /**
     * Calculated distance from the configured office location, in metres.
     */
    @Column(name = "distance_from_office")
    private Double distanceFromOffice;

    /**
     * Whether the GPS location passed the verification rules.
     */
    @Column(name = "verification_successful", nullable = false)
    private Boolean verificationSuccessful;

    /**
     * Reason for rejection, if verification fails.
     */
    @Column(name = "failure_reason", length = 500)
    private String failureReason;

    /**
     * Server-generated timestamp of the location attempt.
     */
    @Column(name = "attempted_at", nullable = false)
    private LocalDateTime attemptedAt;

    public AttendanceLocationAudit() {
    }

    /**
     * Automatically records the server timestamp.
     */
    @PrePersist
    public void onCreate() {
        attemptedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public Attendance getAttendance() {
        return attendance;
    }

    public void setAttendance(Attendance attendance) {
        this.attendance = attendance;
    }

    public String getActionType() {
        return actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public Double getLocationAccuracy() {
        return locationAccuracy;
    }

    public void setLocationAccuracy(Double locationAccuracy) {
        this.locationAccuracy = locationAccuracy;
    }

    public Double getDistanceFromOffice() {
        return distanceFromOffice;
    }

    public void setDistanceFromOffice(Double distanceFromOffice) {
        this.distanceFromOffice = distanceFromOffice;
    }

    public Boolean getVerificationSuccessful() {
        return verificationSuccessful;
    }

    public void setVerificationSuccessful(Boolean verificationSuccessful) {
        this.verificationSuccessful = verificationSuccessful;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }

    public LocalDateTime getAttemptedAt() {
        return attemptedAt;
    }

    public void setAttemptedAt(LocalDateTime attemptedAt) {
        this.attemptedAt = attemptedAt;
    }
}
