
package com.hrportal.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrportal.entity.Attendance;

/**
 * Repository for managing employee attendance records.
 */
@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    /**
     * Finds an employee's attendance record for a particular date.
     */
    Optional<Attendance> findByEmployee_IdAndAttendanceDate(
            Long employeeId,
            LocalDate attendanceDate);

    /**
     * Fetches all attendance records of a particular employee.
     */
    List<Attendance> findByEmployee_IdOrderByAttendanceDateDesc(
            Long employeeId);

    /**
     * Fetches attendance records for a particular date.
     */
    List<Attendance> findByAttendanceDateOrderByCheckInAtAsc(
            LocalDate attendanceDate);

    /**
     * Checks whether an employee already has an attendance record
     * for the specified date.
     */
    boolean existsByEmployee_IdAndAttendanceDate(
            Long employeeId,
            LocalDate attendanceDate);

    /**
     * Retrieves all attendance records between two dates.
     */
    List<Attendance> findByAttendanceDateBetweenOrderByAttendanceDateDesc(
            LocalDate startDate,
            LocalDate endDate);

    /**
     * Retrieves one employee's attendance records between two dates.
     */
    List<Attendance> findByEmployee_IdAndAttendanceDateBetweenOrderByAttendanceDateDesc(
            Long employeeId,
            LocalDate startDate,
            LocalDate endDate);
}
