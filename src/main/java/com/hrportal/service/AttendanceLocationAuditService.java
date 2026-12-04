
package com.hrportal.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.hrportal.entity.Attendance;
import com.hrportal.entity.AttendanceLocationAudit;
import com.hrportal.entity.Employee;
import com.hrportal.repository.AttendanceLocationAuditRepository;

/**
 * Service for recording GPS verification attempts during attendance.
 *
 * Successful attempts are saved in the attendance transaction.
 * Failed attempts are saved independently so that they remain recorded
 * even when the attendance operation is rejected.
 */
@Service
public class AttendanceLocationAuditService {

    private final AttendanceLocationAuditRepository auditRepository;

    public AttendanceLocationAuditService(
            AttendanceLocationAuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    /**
     * Saves a successful GPS verification audit.
     * Uses the existing attendance transaction.
     */
    @Transactional(propagation = Propagation.REQUIRED)
    public void saveAudit(
            Employee employee,
            Attendance attendance,
            String actionType,
            Double latitude,
            Double longitude,
            Double locationAccuracy,
            Double distanceFromOffice,
            boolean verificationSuccessful,
            String failureReason) {

        AttendanceLocationAudit audit = new AttendanceLocationAudit();

        audit.setEmployee(employee);
        audit.setAttendance(attendance);
        audit.setActionType(actionType);
        audit.setLatitude(latitude);
        audit.setLongitude(longitude);
        audit.setLocationAccuracy(locationAccuracy);
        audit.setDistanceFromOffice(distanceFromOffice);
        audit.setVerificationSuccessful(verificationSuccessful);
        audit.setFailureReason(failureReason);

        auditRepository.save(audit);
    }

    /**
     * Saves failed GPS verification attempts independently.
     * No attendance record is linked because the operation failed.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveFailedAudit(
            Employee employee,
            String actionType,
            Double latitude,
            Double longitude,
            Double locationAccuracy,
            Double distanceFromOffice,
            String failureReason) {

        AttendanceLocationAudit audit = new AttendanceLocationAudit();

        audit.setEmployee(employee);
        audit.setAttendance(null);
        audit.setActionType(actionType);
        audit.setLatitude(latitude);
        audit.setLongitude(longitude);
        audit.setLocationAccuracy(locationAccuracy);
        audit.setDistanceFromOffice(distanceFromOffice);
        audit.setVerificationSuccessful(false);
        audit.setFailureReason(failureReason);

        auditRepository.save(audit);
    }
}
