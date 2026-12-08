
package com.hrportal.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hrportal.entity.LeaveRequest;
import com.hrportal.entity.LeaveStatus;
import com.hrportal.entity.LeaveType;

/**
 * Repository for employee leave request database operations.
 *
 * Responsibilities:
 * 1. Retrieve employee leave applications.
 * 2. Check overlapping leave requests.
 * 3. Filter leave requests by status.
 * 4. Search leave requests using employee details.
 * 5. Support pagination and sorting for HR leave management.
 */
@Repository
public interface LeaveRequestRepository
        extends JpaRepository<LeaveRequest, Long> {

    /**
     * Retrieves all leave requests submitted by an employee.
     */
    List<LeaveRequest> findByEmployee_IdOrderByAppliedAtDesc(
            Long employeeId);

    /**
     * Retrieves employee leave requests with pagination.
     */
    Page<LeaveRequest> findByEmployee_Id(
            Long employeeId,
            Pageable pageable);

    /**
     * Finds a leave request belonging to a particular employee.
     */
    Optional<LeaveRequest> findByIdAndEmployee_Id(
            Long id,
            Long employeeId);

    /**
     * Checks whether an employee has an overlapping active leave request.
     */
    boolean existsByEmployee_IdAndStatusInAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            Long employeeId,
            List<LeaveStatus> statuses,
            LocalDate requestedEndDate,
            LocalDate requestedStartDate);

    /**
     * Retrieves leave requests filtered by status with pagination.
     */
    Page<LeaveRequest> findByStatus(
            LeaveStatus status,
            Pageable pageable);

    /**
     * Retrieves leave requests of a particular employee and status.
     */
    Page<LeaveRequest> findByEmployee_IdAndStatus(
            Long employeeId,
            LeaveStatus status,
            Pageable pageable);

    /**
     * Searches and filters leave applications for HR.
     *
     * Search:
     * Matches employee name, employee code, or email.
     *
     * Filters:
     * Leave status, leave type, and overlapping date range.
     *
     * All filters are optional.
     * Results support pagination and sorting.
     */
    @Query("""
            SELECT lr
            FROM LeaveRequest lr
            JOIN lr.employee e
            WHERE
                (
                    :search IS NULL
                    OR :search = ''
                    OR LOWER(e.name) LIKE LOWER(CONCAT('%', :search, '%'))
                    OR LOWER(e.employeeCode) LIKE LOWER(CONCAT('%', :search, '%'))
                    OR LOWER(e.email) LIKE LOWER(CONCAT('%', :search, '%'))
                )
                AND (
                    :status IS NULL
                    OR lr.status = :status
                )
                AND (
                    :leaveType IS NULL
                    OR lr.leaveType = :leaveType
                )
                AND (
                    :fromDate IS NULL
                    OR lr.endDate >= :fromDate
                )
                AND (
                    :toDate IS NULL
                    OR lr.startDate <= :toDate
                )
            """)
    Page<LeaveRequest> searchLeaveRequests(
            @Param("search") String search,
            @Param("status") LeaveStatus status,
            @Param("leaveType") LeaveType leaveType,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            Pageable pageable);
}
