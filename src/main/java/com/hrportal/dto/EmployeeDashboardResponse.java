
package com.hrportal.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class EmployeeDashboardResponse {

    private Long id;
    private String employeeCode;
    private String name;
    private String email;
    private String phone;
    private String department;
    private String designation;
    private LocalDate dateOfJoining;
    private BigDecimal salary;
    private String status;
    private String profilePhotoUrl;

    public EmployeeDashboardResponse() {
    }

    public EmployeeDashboardResponse(
            Long id,
            String employeeCode,
            String name,
            String email,
            String phone,
            String department,
            String designation,
            LocalDate dateOfJoining,
            BigDecimal salary,
            String status,
            String profilePhotoUrl) {

        this.id = id;
        this.employeeCode = employeeCode;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.department = department;
        this.designation = designation;
        this.dateOfJoining = dateOfJoining;
        this.salary = salary;
        this.status = status;
        this.profilePhotoUrl = profilePhotoUrl;
    }

    public Long getId() {
        return id;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getDepartment() {
        return department;
    }

    public String getDesignation() {
        return designation;
    }

    public LocalDate getDateOfJoining() {
        return dateOfJoining;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public String getStatus() {
        return status;
    }

    public String getProfilePhotoUrl() {
        return profilePhotoUrl;
    }
}
