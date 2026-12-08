
package com.hrportal.controller;

import java.util.List;

import com.hrportal.dto.LeaveBalanceResponse;
import com.hrportal.service.LeaveBalanceService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.hrportal.dto.ApplyLeaveRequest;
import com.hrportal.dto.LeaveRequestResponse;
import com.hrportal.entity.Employee;
import com.hrportal.repository.EmployeeRepository;
import com.hrportal.service.LeaveRequestService;

import jakarta.validation.Valid;

/**
 * REST controller for employee leave management operations.
 */
@RestController
@RequestMapping("/api/employee/leaves")
public class LeaveController {

    private final LeaveRequestService leaveRequestService;
    private final EmployeeRepository employeeRepository;
    private final LeaveBalanceService leaveBalanceService;

    public LeaveController(
            LeaveRequestService leaveRequestService,
            EmployeeRepository employeeRepository,
            LeaveBalanceService leaveBalanceService) {

        this.leaveRequestService = leaveRequestService;
        this.employeeRepository = employeeRepository;
        this.leaveBalanceService = leaveBalanceService;
    }

    /**
     * Applies for a new leave using the logged-in employee account.
     */
    @PostMapping("/apply")
    public ResponseEntity<LeaveRequestResponse> applyForLeave(
            @Valid @RequestBody ApplyLeaveRequest request,
            Authentication authentication) {

        Employee employee = getLoggedInEmployee(authentication);

        LeaveRequestResponse response =
                leaveRequestService.applyForLeave(employee, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Retrieves leave application history of the logged-in employee.
     */
    @GetMapping("/my-requests")
    public ResponseEntity<List<LeaveRequestResponse>> getMyLeaveRequests(
            Authentication authentication) {

        Employee employee = getLoggedInEmployee(authentication);

        return ResponseEntity.ok(
                leaveRequestService.getMyLeaveRequests(employee.getId()));
    }

    /**
     * Cancels a pending leave application belonging to the employee.
     */
    @PatchMapping("/{leaveRequestId}/cancel")
    public ResponseEntity<LeaveRequestResponse> cancelLeaveRequest(
            @PathVariable Long leaveRequestId,
            Authentication authentication) {

        Employee employee = getLoggedInEmployee(authentication);

        LeaveRequestResponse response =
                leaveRequestService.cancelLeaveRequest(
                        employee.getId(), leaveRequestId);

        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves the employee associated with the authenticated email.
     */
    private Employee getLoggedInEmployee(Authentication authentication) {

        if (authentication == null || authentication.getName() == null) {
            throw new IllegalStateException(
                    "Employee authentication is required.");
        }

        return employeeRepository.findByEmailIgnoreCase(
                authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Employee account not found."));
    }
    
    /**
     * Retrieves the logged-in employee's current year leave balances.
     */
    @GetMapping("/balance")
    public ResponseEntity<List<LeaveBalanceResponse>> getMyLeaveBalance(
            Authentication authentication) {

        Employee employee = getLoggedInEmployee(authentication);

        return ResponseEntity.ok(
                leaveBalanceService.getCurrentYearLeaveBalances(
                        employee.getId()));
    }
}
