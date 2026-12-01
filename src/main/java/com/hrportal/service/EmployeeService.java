
package com.hrportal.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hrportal.dto.EmployeeRequest;
import com.hrportal.dto.EmployeeResponse;
import com.hrportal.entity.Employee;
import com.hrportal.repository.EmployeeRepository;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    // CREATE EMPLOYEE
    @Transactional
    public EmployeeResponse createEmployee(EmployeeRequest request) {

        validateRequest(request);

        String email = request.getEmail().trim().toLowerCase();
        String employeeCode = request.getEmployeeCode().trim().toUpperCase();

        if (employeeRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Employee email already exists.");
        }

        if (employeeRepository.existsByEmployeeCode(employeeCode)) {
            throw new IllegalArgumentException("Employee code already exists.");
        }

        Employee employee = new Employee();

        employee.setEmployeeCode(employeeCode);
        employee.setName(request.getName().trim());
        employee.setEmail(email);
        employee.setPhone(request.getPhone());
        employee.setDepartment(request.getDepartment());
        employee.setDesignation(request.getDesignation());
        employee.setDateOfJoining(request.getDateOfJoining());
        employee.setSalary(request.getSalary());
        employee.setProfilePhotoUrl(request.getProfilePhotoUrl());
        employee.setStatus("ACTIVE");

        Employee savedEmployee = employeeRepository.save(employee);

        return mapToResponse(savedEmployee);
    }

    // GET ALL ACTIVE EMPLOYEES
    @Transactional(readOnly = true)
    public List<EmployeeResponse> getAllEmployees() {

        return employeeRepository.findByStatus("ACTIVE")
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET ACTIVE EMPLOYEE BY ID
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(Long id) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Employee not found."));

        if (!"ACTIVE".equals(employee.getStatus())) {
            throw new IllegalArgumentException("Employee is inactive.");
        }

        return mapToResponse(employee);
    }

    // SEARCH ACTIVE EMPLOYEES
    @Transactional(readOnly = true)
    public List<EmployeeResponse> searchEmployees(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException(
                    "Search keyword cannot be empty.");
        }

        String searchKeyword = keyword.trim();

        return employeeRepository
                .findByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrEmployeeCodeContainingIgnoreCase(
                        searchKeyword, searchKeyword, searchKeyword)
                .stream()
                .filter(employee -> "ACTIVE".equals(employee.getStatus()))
                .map(this::mapToResponse)
                .toList();
    }

    // FILTER EMPLOYEES BY DEPARTMENT
    @Transactional(readOnly = true)
    public List<EmployeeResponse> filterByDepartment(String department) {

        if (department == null || department.isBlank()) {
            throw new IllegalArgumentException(
                    "Department cannot be empty.");
        }

        return employeeRepository
                .findByDepartmentIgnoreCaseAndStatus(
                        department.trim(), "ACTIVE")
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // FILTER EMPLOYEES BY STATUS
    @Transactional(readOnly = true)
    public List<EmployeeResponse> filterByStatus(String status) {

        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException(
                    "Status cannot be empty.");
        }

        String employeeStatus = status.trim().toUpperCase();

        if (!employeeStatus.equals("ACTIVE")
                && !employeeStatus.equals("INACTIVE")) {
            throw new IllegalArgumentException(
                    "Status must be ACTIVE or INACTIVE.");
        }

        return employeeRepository.findByStatus(employeeStatus)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // PAGINATION AND SORTING
    @Transactional(readOnly = true)
    public Page<EmployeeResponse> getEmployeesWithPagination(
            int page,
            int size,
            String sortBy,
            String direction) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative.");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100.");
        }

        List<String> allowedSortFields = List.of(
                "name", "salary", "dateOfJoining", "createdAt"
        );

        if (sortBy == null || !allowedSortFields.contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Invalid sorting field.");
        }

        if (direction == null
                || (!direction.equalsIgnoreCase("asc")
                && !direction.equalsIgnoreCase("desc"))) {

            throw new IllegalArgumentException(
                    "Sorting direction must be asc or desc.");
        }

        Sort sort = direction.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        PageRequest pageable = PageRequest.of(page, size, sort);

        return employeeRepository.findByStatus("ACTIVE", pageable)
                .map(this::mapToResponse);
    }

    // UPDATE ACTIVE EMPLOYEE
    @Transactional
    public EmployeeResponse updateEmployee(Long id, EmployeeRequest request) {

        validateRequest(request);

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Employee not found."));

        if (!"ACTIVE".equals(employee.getStatus())) {
            throw new IllegalArgumentException(
                    "Cannot update an inactive employee.");
        }

        String email = request.getEmail().trim().toLowerCase();
        String employeeCode = request.getEmployeeCode().trim().toUpperCase();

        Employee existingEmail = employeeRepository.findByEmail(email);

        if (existingEmail != null && !existingEmail.getId().equals(id)) {
            throw new IllegalArgumentException(
                    "Email is already used by another employee.");
        }

        Employee existingCode =
                employeeRepository.findByEmployeeCode(employeeCode);

        if (existingCode != null && !existingCode.getId().equals(id)) {
            throw new IllegalArgumentException(
                    "Employee code is already used by another employee.");
        }

        employee.setEmployeeCode(employeeCode);
        employee.setName(request.getName().trim());
        employee.setEmail(email);
        employee.setPhone(request.getPhone());
        employee.setDepartment(request.getDepartment());
        employee.setDesignation(request.getDesignation());
        employee.setDateOfJoining(request.getDateOfJoining());
        employee.setSalary(request.getSalary());
        employee.setProfilePhotoUrl(request.getProfilePhotoUrl());

        Employee updatedEmployee = employeeRepository.save(employee);

        return mapToResponse(updatedEmployee);
    }

    // SOFT DELETE EMPLOYEE
    @Transactional
    public String deleteEmployee(Long id) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Employee not found."));

        if (!"ACTIVE".equals(employee.getStatus())) {
            throw new IllegalArgumentException(
                    "Employee is already inactive.");
        }

        employee.setStatus("INACTIVE");

        employeeRepository.save(employee);

        return "Employee deactivated successfully.";
    }

    // VALIDATION
    private void validateRequest(EmployeeRequest request) {

        if (request == null
                || request.getEmployeeCode() == null
                || request.getEmployeeCode().isBlank()
                || request.getName() == null
                || request.getName().isBlank()
                || request.getEmail() == null
                || request.getEmail().isBlank()
                || request.getDateOfJoining() == null) {

            throw new IllegalArgumentException(
                    "Employee code, name, email and joining date are required.");
        }

        if (request.getSalary() != null
                && request.getSalary().signum() < 0) {

            throw new IllegalArgumentException(
                    "Salary cannot be negative.");
        }
    }

    // ENTITY TO RESPONSE DTO
    private EmployeeResponse mapToResponse(Employee employee) {

        return new EmployeeResponse(
                employee.getId(),
                employee.getEmployeeCode(),
                employee.getName(),
                employee.getEmail(),
                employee.getPhone(),
                employee.getDepartment(),
                employee.getDesignation(),
                employee.getDateOfJoining(),
                employee.getSalary(),
                employee.getStatus(),
                employee.getProfilePhotoUrl(),
                employee.getCreatedAt()
        );
    }
}
