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
 * Audit records are saved independently of the attendance transaction.
 */
@Service
public class AttendanceLocationAuditService {

    private final AttendanceLocationAuditRepository auditRepository;

    public AttendanceLocationAuditService(
            AttendanceLocationAuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    /**
     * Saves a GPS verification attempt in an independent transaction.
     * This ensures failed attempts are also recorded.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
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
}