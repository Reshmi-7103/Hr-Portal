
package com.hrportal.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * Stores a permanent audit trail for HR attendance corrections.
 * Each record preserves the old and new attendance values.
 */
@Entity
@Table(name = "attendance_correction_audits")
public class AttendanceCorrectionAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attendance_id", nullable = false)
    private Attendance attendance;

    @Column(nullable = false)
    private String changedByEmail;

    private LocalDateTime oldCheckInAt;
    private LocalDateTime newCheckInAt;

    private LocalDateTime oldCheckOutAt;
    private LocalDateTime newCheckOutAt;

    private Integer oldWorkingMinutes;
    private Integer newWorkingMinutes;

    private String oldStatus;
    private String newStatus;

    @Column(nullable = false, length = 1000)
    private String reason;

    @Column(nullable = false)
    private LocalDateTime changedAt;

    @PrePersist
    public void onCreate() {
        changedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Attendance getAttendance() {
        return attendance;
    }

    public void setAttendance(Attendance attendance) {
        this.attendance = attendance;
    }

    public String getChangedByEmail() {
        return changedByEmail;
    }

    public void setChangedByEmail(String changedByEmail) {
        this.changedByEmail = changedByEmail;
    }

    public LocalDateTime getOldCheckInAt() {
        return oldCheckInAt;
    }

    public void setOldCheckInAt(LocalDateTime oldCheckInAt) {
        this.oldCheckInAt = oldCheckInAt;
    }

    public LocalDateTime getNewCheckInAt() {
        return newCheckInAt;
    }

    public void setNewCheckInAt(LocalDateTime newCheckInAt) {
        this.newCheckInAt = newCheckInAt;
    }

    public LocalDateTime getOldCheckOutAt() {
        return oldCheckOutAt;
    }

    public void setOldCheckOutAt(LocalDateTime oldCheckOutAt) {
        this.oldCheckOutAt = oldCheckOutAt;
    }

    public LocalDateTime getNewCheckOutAt() {
        return newCheckOutAt;
    }

    public void setNewCheckOutAt(LocalDateTime newCheckOutAt) {
        this.newCheckOutAt = newCheckOutAt;
    }

    public Integer getOldWorkingMinutes() {
        return oldWorkingMinutes;
    }

    public void setOldWorkingMinutes(Integer oldWorkingMinutes) {
        this.oldWorkingMinutes = oldWorkingMinutes;
    }

    public Integer getNewWorkingMinutes() {
        return newWorkingMinutes;
    }

    public void setNewWorkingMinutes(Integer newWorkingMinutes) {
        this.newWorkingMinutes = newWorkingMinutes;
    }

    public String getOldStatus() {
        return oldStatus;
    }

    public void setOldStatus(String oldStatus) {
        this.oldStatus = oldStatus;
    }

    public String getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(String newStatus) {
        this.newStatus = newStatus;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }
}
