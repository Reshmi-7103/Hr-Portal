
package com.hrportal.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrportal.entity.EmployeeAccount;

/**
 * Repository for managing employee portal accounts.
 * Supports account lookup and duplicate account prevention.
 */
@Repository
public interface EmployeeAccountRepository
        extends JpaRepository<EmployeeAccount, Long> {

    /**
     * Finds an employee account using the employee's registered email.
     */
    Optional<EmployeeAccount> findByEmployee_EmailIgnoreCase(String email);

    /**
     * Checks whether an employee already has an activated account.
     */
    boolean existsByEmployee_Id(Long employeeId);
}
