
package com.hrportal.dto;

/**
 * DTO used to return employee login information
 * and authentication token after successful login.
 */
public class EmployeeLoginResponse {

    // JWT authentication token
    private String token;

    // Employee profile information
    private Long employeeId;
    private String employeeCode;
    private String name;
    private String email;
    private String role;

    public EmployeeLoginResponse() {
    }

    public EmployeeLoginResponse(
            String token,
            Long employeeId,
            String employeeCode,
            String name,
            String email,
            String role) {

        this.token = token;
        this.employeeId = employeeId;
        this.employeeCode = employeeCode;
        this.name = name;
        this.email = email;
        this.role = role;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
