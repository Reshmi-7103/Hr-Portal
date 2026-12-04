
package com.hrportal.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrportal.entity.AttendanceCorrectionAudit;

/**
 * Repository for retrieving HR attendance correction history.
 */
@Repository
public interface AttendanceCorrectionAuditRepository
        extends JpaRepository<AttendanceCorrectionAudit, Long> {

    /**
     * Retrieves all corrections for one attendance record.
     */
    List<AttendanceCorrectionAudit>
            findByAttendance_IdOrderByChangedAtDesc(Long attendanceId);
}
