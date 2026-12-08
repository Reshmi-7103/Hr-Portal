
package com.hrportal.repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrportal.entity.Employee;
import java.util.Optional;
import com.hrportal.entity.Employee;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    boolean existsByEmail(String email);

    boolean existsByEmployeeCode(String employeeCode);

    Employee findByEmail(String email);

    Employee findByEmployeeCode(String employeeCode);

    List<Employee> findByStatus(String status);

    // SEARCH EMPLOYEE BY NAME, EMAIL OR EMPLOYEE CODE
    List<Employee> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrEmployeeCodeContainingIgnoreCase(
            String name, String email, String employeeCode);
    
    List<Employee> findByDepartmentIgnoreCaseAndStatus(
            String department, String status);

    List<Employee> findByDepartmentIgnoreCase(String department);
    
    Page<Employee> findByStatus(String status, Pageable pageable);
    
    /**
     * Finds an employee using email without case sensitivity.
     */
    Optional<Employee> findByEmailIgnoreCase(String email);

}
