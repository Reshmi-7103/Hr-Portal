
package com.hrportal.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.hrportal.dto.LeaveBalanceResponse;
import com.hrportal.dto.LeaveBalanceUpdateRequest;
import com.hrportal.dto.LeaveRequestResponse;
import com.hrportal.dto.LeaveReviewRequest;
import com.hrportal.entity.LeaveStatus;
import com.hrportal.entity.LeaveType;
import com.hrportal.service.LeaveBalanceService;
import com.hrportal.service.LeaveRequestService;

import jakarta.validation.Valid;

/**
 * REST controller for HR leave application and balance management.
 *
 * All endpoints are protected by the HR role.
 *
 * Responsibilities:
 * 1. Retrieve and filter employee leave applications.
 * 2. Search leave applications with pagination and sorting.
 * 3. Approve or reject leave applications.
 * 4. Retrieve employee leave history and balances.
 * 5. Update individual employee leave allocations.
 */
@RestController
@RequestMapping("/api/hr/leaves")
public class HrLeaveController {

    private final LeaveRequestService leaveRequestService;
    private final LeaveBalanceService leaveBalanceService;

    /**
     * Constructor-based dependency injection.
     */
    public HrLeaveController(
            LeaveRequestService leaveRequestService,
            LeaveBalanceService leaveBalanceService) {

        this.leaveRequestService = leaveRequestService;
        this.leaveBalanceService = leaveBalanceService;
    }

    /**
     * Retrieves all employee leave applications.
     */
    @GetMapping
    public ResponseEntity<List<LeaveRequestResponse>> getAllLeaveRequests() {

        return ResponseEntity.ok(
                leaveRequestService.getAllLeaveRequests());
    }

    /**
     * Retrieves all pending leave applications for HR review.
     */
    @GetMapping("/pending")
    public ResponseEntity<List<LeaveRequestResponse>> getPendingLeaveRequests() {

        return ResponseEntity.ok(
                leaveRequestService.getLeaveRequestsByStatus(
                        LeaveStatus.PENDING));
    }

    /**
     * Retrieves leave applications filtered by status.
     */
    @GetMapping("/status")
    public ResponseEntity<List<LeaveRequestResponse>> getLeaveRequestsByStatus(
            @RequestParam LeaveStatus status) {

        return ResponseEntity.ok(
                leaveRequestService.getLeaveRequestsByStatus(status));
    }

    /**
     * Retrieves leave history of a particular employee.
     */
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<LeaveRequestResponse>> getEmployeeLeaveRequests(
            @PathVariable Long employeeId) {

        return ResponseEntity.ok(
                leaveRequestService.getEmployeeLeaveRequests(employeeId));
    }

    /**
     * Searches and filters leave applications for HR.
     *
     * Supports employee name, code, email, status, leave type,
     * date range, pagination, and sorting.
     */
    @GetMapping("/search")
    public ResponseEntity<Page<LeaveRequestResponse>> searchLeaveRequests(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) LeaveStatus status,
            @RequestParam(required = false) LeaveType leaveType,
            @RequestParam(required = false) LocalDate fromDate,
            @RequestParam(required = false) LocalDate toDate,
            @PageableDefault(
                    page = 0,
                    size = 10,
                    sort = "appliedAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable) {

        Page<LeaveRequestResponse> response =
                leaveRequestService.searchLeaveRequests(
                        search, status, leaveType,
                        fromDate, toDate, pageable);

        return ResponseEntity.ok(response);
    }

    /**
     * Approves a pending employee leave application.
     */
    @PatchMapping("/{leaveRequestId}/approve")
    public ResponseEntity<LeaveRequestResponse> approveLeaveRequest(
            @PathVariable Long leaveRequestId,
            @Valid @RequestBody LeaveReviewRequest request,
            Authentication authentication) {

        LeaveRequestResponse response =
                leaveRequestService.approveLeaveRequest(
                        leaveRequestId,
                        authentication.getName(),
                        request);

        return ResponseEntity.ok(response);
    }

    /**
     * Rejects a pending employee leave application.
     */
    @PatchMapping("/{leaveRequestId}/reject")
    public ResponseEntity<LeaveRequestResponse> rejectLeaveRequest(
            @PathVariable Long leaveRequestId,
            @Valid @RequestBody LeaveReviewRequest request,
            Authentication authentication) {

        LeaveRequestResponse response =
                leaveRequestService.rejectLeaveRequest(
                        leaveRequestId,
                        authentication.getName(),
                        request);

        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves leave balances of an employee for a selected year.
     * Defaults to the current calendar year when no year is provided.
     */
    @GetMapping("/employee/{employeeId}/balance")
    public ResponseEntity<List<LeaveBalanceResponse>> getEmployeeLeaveBalance(
            @PathVariable Long employeeId,
            @RequestParam(required = false) Integer year) {

        List<LeaveBalanceResponse> response;

        if (year == null) {
            response = leaveBalanceService
                    .getCurrentYearLeaveBalances(employeeId);
        } else {
            response = leaveBalanceService
                    .getEmployeeLeaveBalances(employeeId, year);
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Updates an individual employee's leave allocation.
     */
    @PutMapping("/employee/{employeeId}/balance")
    public ResponseEntity<LeaveBalanceResponse> updateEmployeeLeaveAllocation(
            @PathVariable Long employeeId,
            @Valid @RequestBody LeaveBalanceUpdateRequest request) {

        LeaveBalanceResponse response =
                leaveBalanceService.updateEmployeeLeaveAllocation(
                        employeeId, request);

        return ResponseEntity.ok(response);
    }
}
