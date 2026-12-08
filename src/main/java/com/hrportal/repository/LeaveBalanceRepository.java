
package com.hrportal.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrportal.entity.LeaveBalance;
import com.hrportal.entity.LeaveType;

/**
 * Repository for employee yearly leave balance operations.
 */
@Repository
public interface LeaveBalanceRepository
        extends JpaRepository<LeaveBalance, Long> {

    /**
     * Finds leave balance for an employee, leave type and year.
     */
    Optional<LeaveBalance> findByEmployee_IdAndLeaveTypeAndLeaveYear(
            Long employeeId,
            LeaveType leaveType,
            Integer leaveYear);

    /**
     * Retrieves all leave balances of an employee for a year.
     */
    List<LeaveBalance> findByEmployee_IdAndLeaveYear(
            Long employeeId,
            Integer leaveYear);

    /**
     * Checks whether a balance record already exists.
     */
    boolean existsByEmployee_IdAndLeaveTypeAndLeaveYear(
            Long employeeId,
            LeaveType leaveType,
            Integer leaveYear);
    
    /**
     * Retrieves an employee's leave balance with a database write lock.
     * Prevents concurrent transactions from modifying the same balance.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
           SELECT lb FROM LeaveBalance lb
           WHERE lb.employee.id = :employeeId
           AND lb.leaveType = :leaveType
           AND lb.leaveYear = :leaveYear
           """)
    Optional<LeaveBalance> findForUpdate(
            @Param("employeeId") Long employeeId,
            @Param("leaveType") LeaveType leaveType,
            @Param("leaveYear") Integer leaveYear);
    
    /**
     * Finds all employee leave balances for a particular
     * leave type and leave year.
     */
    List<LeaveBalance> findByLeaveTypeAndLeaveYear(
            LeaveType leaveType,
            Integer leaveYear
    );
}
