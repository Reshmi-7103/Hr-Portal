
package com.hrportal.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.hrportal.dto.AttendanceCorrectionRequest;
import com.hrportal.dto.AttendanceLocationRequest;
import com.hrportal.dto.AttendanceResponse;
import com.hrportal.entity.AttendanceCorrectionAudit;
import com.hrportal.service.AttendanceService;

import jakarta.validation.Valid;

/**
 * REST APIs for employee attendance and HR attendance management.
 *
 * Employee APIs use the authenticated employee identity.
 * HR APIs allow authorized HR users to view and correct attendance.
 */
@RestController
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    // ---------------------------------------------------------
    // EMPLOYEE ATTENDANCE APIs
    // ---------------------------------------------------------

    /**
     * Employee checks in using current GPS coordinates.
     */
    @PostMapping("/api/employee/attendance/check-in")
    public ResponseEntity<AttendanceResponse> checkIn(
            @Valid @RequestBody AttendanceLocationRequest request,
            Authentication authentication) {

        AttendanceResponse response = attendanceService.checkIn(
                authentication.getName(), request);

        return ResponseEntity.ok(response);
    }

    /**
     * Employee checks out using current GPS coordinates.
     */
    @PostMapping("/api/employee/attendance/check-out")
    public ResponseEntity<AttendanceResponse> checkOut(
            @Valid @RequestBody AttendanceLocationRequest request,
            Authentication authentication) {

        AttendanceResponse response = attendanceService.checkOut(
                authentication.getName(), request);

        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves today's attendance for the logged-in employee.
     */
    @GetMapping("/api/employee/attendance/today")
    public ResponseEntity<AttendanceResponse> getTodayAttendance(
            Authentication authentication) {

        return ResponseEntity.ok(
                attendanceService.getTodayAttendance(
                        authentication.getName()));
    }

    /**
     * Retrieves complete attendance history of the logged-in employee.
     */
    @GetMapping("/api/employee/attendance/history")
    public ResponseEntity<List<AttendanceResponse>> getEmployeeHistory(
            Authentication authentication) {

        return ResponseEntity.ok(
                attendanceService.getEmployeeHistory(
                        authentication.getName()));
    }

    // ---------------------------------------------------------
    // HR ATTENDANCE APIs
    // ---------------------------------------------------------

    /**
     * Retrieves attendance records for a selected date.
     * Date format: yyyy-MM-dd
     */
    @GetMapping("/api/hr/attendance")
    public ResponseEntity<List<AttendanceResponse>> getAttendanceByDate(
            @RequestParam LocalDate date) {

        return ResponseEntity.ok(
                attendanceService.getAttendanceByDate(date));
    }

    /**
     * Retrieves attendance history for a particular employee.
     */
    @GetMapping("/api/hr/attendance/employee/{employeeId}")
    public ResponseEntity<List<AttendanceResponse>> getEmployeeHistoryByHr(
            @PathVariable Long employeeId) {

        return ResponseEntity.ok(
                attendanceService.getEmployeeHistoryByHr(employeeId));
    }

    /**
     * Retrieves attendance records for a selected employee and month.
     */
    @GetMapping("/api/hr/attendance/monthly")
    public ResponseEntity<List<AttendanceResponse>> getMonthlyAttendance(
            @RequestParam Long employeeId,
            @RequestParam int year,
            @RequestParam int month) {

        return ResponseEntity.ok(
                attendanceService.getMonthlyAttendance(
                        employeeId, year, month));
    }

    /**
     * Allows HR to correct an attendance record.
     * The authenticated HR email is stored in the audit record.
     */
    @PatchMapping("/api/hr/attendance/{attendanceId}/correction")
    public ResponseEntity<AttendanceResponse> correctAttendance(
            @PathVariable Long attendanceId,
            @Valid @RequestBody AttendanceCorrectionRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                attendanceService.correctAttendance(
                        attendanceId,
                        request,
                        authentication.getName()));
    }

    /**
     * Retrieves the correction audit trail for an attendance record.
     */
    @GetMapping("/api/hr/attendance/{attendanceId}/corrections")
    public ResponseEntity<List<AttendanceCorrectionAudit>> getCorrectionHistory(
            @PathVariable Long attendanceId) {

        return ResponseEntity.ok(
                attendanceService.getCorrectionHistory(attendanceId));
    }
}
