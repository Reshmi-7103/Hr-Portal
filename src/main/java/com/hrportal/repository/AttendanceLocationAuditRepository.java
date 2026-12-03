package com.hrportal.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrportal.entity.AttendanceLocationAudit;

/**
 * Repository for managing employee attendance location audit records.
 * Stores and retrieves GPS verification attempts for check-in and check-out.
 */
@Repository
public interface AttendanceLocationAuditRepository
        extends JpaRepository<AttendanceLocationAudit, Long> {

    /**
     * Retrieves all location audit records of an employee,
     * ordered from newest to oldest.
     */
    List<AttendanceLocationAudit> findByEmployee_IdOrderByAttemptedAtDesc(Long employeeId);

    /**
     * Retrieves all failed GPS verification attempts.
     */
    List<AttendanceLocationAudit> findByVerificationSuccessfulFalseOrderByAttemptedAtDesc();

    /**
     * Retrieves location audit records for a specific employee
     * and attendance action.
     */
    List<AttendanceLocationAudit> findByEmployee_IdAndActionTypeOrderByAttemptedAtDesc(
            Long employeeId, String actionType);
}