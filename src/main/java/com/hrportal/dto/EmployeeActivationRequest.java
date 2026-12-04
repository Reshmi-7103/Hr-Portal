
package com.hrportal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for initiating employee account activation.
 * Employee must provide the code and email already registered by HR.
 */
public class EmployeeActivationRequest {

    @NotBlank(message = "Employee code is required.")
    private String employeeCode;

    @NotBlank(message = "Official email is required.")
    @Email(message = "Please provide a valid email address.")
    private String email;

    public EmployeeActivationRequest() {
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
