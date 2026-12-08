package com.hrportal.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hrportal.dto.ApplyLeaveRequest;
import com.hrportal.dto.LeaveRequestResponse;
import com.hrportal.dto.LeaveReviewRequest;
import com.hrportal.entity.Attendance;
import com.hrportal.entity.CompanyHoliday;
import com.hrportal.entity.Employee;
import com.hrportal.entity.LeaveBalance;
import com.hrportal.entity.LeaveRequest;
import com.hrportal.entity.LeaveStatus;
import com.hrportal.entity.LeaveType;
import com.hrportal.repository.AttendanceRepository;
import com.hrportal.repository.CompanyHolidayRepository;
import com.hrportal.repository.LeaveBalanceRepository;
import com.hrportal.repository.LeaveRequestRepository;

/**
 * Handles employee leave applications and their validations.
 *
 * Responsibilities:
 * 1. Submit employee leave applications.
 * 2. Validate leave dates and available balances.
 * 3. Retrieve employee leave history.
 * 4. Cancel pending and eligible approved leave requests.
 * 5. Approve or reject leave applications.
 * 6. Restore leave balance when approved leave is cancelled.
 * 7. Notify employees and HR users about leave decisions.
 * 8. Search and filter leave applications for HR.
 * 9. Reflect approved leaves in employee attendance records.
 */
@Service
public class LeaveRequestService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final LeaveBalanceService leaveBalanceService;
    private final LeaveDayCalculator leaveDayCalculator;
    private final NotificationService notificationService;
    private final AttendanceRepository attendanceRepository;
    private final CompanyHolidayRepository companyHolidayRepository;

    /**
     * Constructor-based dependency injection.
     */
    public LeaveRequestService(
            LeaveRequestRepository leaveRequestRepository,
            LeaveBalanceRepository leaveBalanceRepository,
            LeaveBalanceService leaveBalanceService,
            LeaveDayCalculator leaveDayCalculator,
            NotificationService notificationService,
            AttendanceRepository attendanceRepository,
            CompanyHolidayRepository companyHolidayRepository) {

        this.leaveRequestRepository = leaveRequestRepository;
        this.leaveBalanceRepository = leaveBalanceRepository;
        this.leaveBalanceService = leaveBalanceService;
        this.leaveDayCalculator = leaveDayCalculator;
        this.notificationService = notificationService;
        this.attendanceRepository = attendanceRepository;
        this.companyHolidayRepository = companyHolidayRepository;
    }

    /**
     * Submits a new leave application for an active employee.
     */
    @Transactional
    public LeaveRequestResponse applyForLeave(
            Employee employee,
            ApplyLeaveRequest request) {

        if (employee == null
                || !"ACTIVE".equalsIgnoreCase(employee.getStatus())) {

            throw new IllegalArgumentException(
                    "Only active employees can apply for leave."
            );
        }

        if (request == null) {
            throw new IllegalArgumentException(
                    "Leave application details are required."
            );
        }

        LeaveType leaveType = request.getLeaveType();
        LocalDate startDate = request.getStartDate();
        LocalDate endDate = request.getEndDate();

        if (leaveType == null || startDate == null || endDate == null) {
            throw new IllegalArgumentException(
                    "Leave type and dates are required."
            );
        }

        if (startDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Leave cannot be applied for past dates."
            );
        }

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date."
            );
        }

        if (startDate.getYear() != endDate.getYear()) {
            throw new IllegalArgumentException(
                    "Leave dates must belong to the same calendar year."
            );
        }

        int leaveYear = startDate.getYear();

        // Calculate working days excluding weekends and active holidays.
        int totalLeaveDays =
                leaveDayCalculator.calculateLeaveDays(startDate, endDate);

        if (totalLeaveDays <= 0) {
            throw new IllegalArgumentException(
                    "Selected dates do not contain any working days."
            );
        }

        // Prevent overlapping pending or approved leave applications.
        boolean overlappingLeave =
                leaveRequestRepository
                        .existsByEmployee_IdAndStatusInAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                                employee.getId(),
                                List.of(
                                        LeaveStatus.PENDING,
                                        LeaveStatus.APPROVED
                                ),
                                endDate,
                                startDate
                        );

        if (overlappingLeave) {
            throw new IllegalStateException(
                    "You already have a pending or approved leave for these dates."
            );
        }

        // Initialize yearly leave balances if they do not exist.
        leaveBalanceService.initializeLeaveBalances(
                employee.getId(),
                leaveYear
        );

        // Lock the balance before checking available leave days.
        LeaveBalance balance =
                leaveBalanceRepository.findForUpdate(
                        employee.getId(),
                        leaveType,
                        leaveYear
                ).orElseThrow(() -> new IllegalStateException(
                        "Leave balance is not configured for this leave type."
                ));

        // Calculate days reserved by other pending applications.
        int pendingLeaveDays =
                leaveRequestRepository
                        .findByEmployee_IdOrderByAppliedAtDesc(employee.getId())
                        .stream()
                        .filter(existing -> existing.getLeaveType() == leaveType)
                        .filter(existing -> existing.getStatus() == LeaveStatus.PENDING)
                        .filter(existing -> existing.getStartDate().getYear() == leaveYear)
                        .mapToInt(LeaveRequest::getTotalLeaveDays)
                        .sum();

        int availableDays =
                balance.getAllocatedDays()
                        - balance.getUsedDays()
                        - pendingLeaveDays;

        if (totalLeaveDays > availableDays) {
            throw new IllegalStateException(
                    "Insufficient leave balance. Available days: "
                            + Math.max(availableDays, 0)
            );
        }

        // Save the application as pending without deducting leave balance.
        LeaveRequest leaveRequest = new LeaveRequest();

        leaveRequest.setEmployee(employee);
        leaveRequest.setLeaveType(leaveType);
        leaveRequest.setStartDate(startDate);
        leaveRequest.setEndDate(endDate);
        leaveRequest.setTotalLeaveDays(totalLeaveDays);
        leaveRequest.setReason(request.getReason());
        leaveRequest.setStatus(LeaveStatus.PENDING);

        LeaveRequest savedRequest =
                leaveRequestRepository.save(leaveRequest);

        return mapToResponse(savedRequest);
    }

    /**
     * Retrieves all leave applications submitted by an employee.
     */
    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getMyLeaveRequests(Long employeeId) {

        return leaveRequestRepository
                .findByEmployee_IdOrderByAppliedAtDesc(employeeId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Cancels an employee's pending or eligible approved leave.
     *
     * Pending leave:
     * No balance restoration is required.
     *
     * Approved leave:
     * Can only be cancelled before its start date.
     * Previously deducted leave days are restored.
     * Automatically generated ON_LEAVE attendance records are removed.
     * The HR user who approved the leave is notified.
     */
    @Transactional
    public LeaveRequestResponse cancelLeaveRequest(
            Long employeeId,
            Long leaveRequestId) {

        LeaveRequest leaveRequest =
                leaveRequestRepository
                        .findByIdAndEmployee_Id(
                                leaveRequestId,
                                employeeId
                        )
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Leave application not found."
                        ));

        // Prevent cancelling an already cancelled or rejected request.
        if (leaveRequest.getStatus() == LeaveStatus.CANCELLED
                || leaveRequest.getStatus() == LeaveStatus.REJECTED) {

            throw new IllegalStateException(
                    "This leave application cannot be cancelled."
            );
        }

        // Pending leave can be cancelled without balance restoration.
        if (leaveRequest.getStatus() == LeaveStatus.PENDING) {

            leaveRequest.setStatus(LeaveStatus.CANCELLED);

            return mapToResponse(
                    leaveRequestRepository.save(leaveRequest)
            );
        }

        // Approved leave can only be cancelled before its start date.
        if (leaveRequest.getStatus() == LeaveStatus.APPROVED) {

            if (!leaveRequest.getStartDate().isAfter(LocalDate.now())) {
                throw new IllegalStateException(
                        "Approved leave can only be cancelled before its start date."
                );
            }

            Long requestEmployeeId =
                    leaveRequest.getEmployee().getId();

            LeaveType leaveType =
                    leaveRequest.getLeaveType();

            Integer leaveYear =
                    leaveRequest.getStartDate().getYear();

            // Lock the balance before restoring previously deducted days.
            LeaveBalance balance =
                    leaveBalanceRepository.findForUpdate(
                            requestEmployeeId,
                            leaveType,
                            leaveYear
                    ).orElseThrow(() -> new IllegalStateException(
                            "Employee leave balance not found."
                    ));

            // Prevent invalid balance restoration.
            if (balance.getUsedDays() < leaveRequest.getTotalLeaveDays()) {
                throw new IllegalStateException(
                        "Unable to restore leave balance due to inconsistent balance records."
                );
            }

            // Restore the approved leave days.
            balance.setUsedDays(
                    balance.getUsedDays()
                            - leaveRequest.getTotalLeaveDays()
            );

            leaveBalanceRepository.save(balance);

            /*
             * Remove only attendance records automatically created
             * with ON_LEAVE status. Existing attendance records are preserved.
             */
            removeOnLeaveAttendanceRecords(leaveRequest);

            // Update application status.
            leaveRequest.setStatus(LeaveStatus.CANCELLED);

            LeaveRequest cancelledRequest =
                    leaveRequestRepository.save(leaveRequest);

            // Notify the HR user who originally approved this application.
            String approvingHrEmail =
                    leaveRequest.getReviewedByEmail();

            if (approvingHrEmail != null
                    && !approvingHrEmail.isBlank()) {

                notificationService.createNotification(
                        approvingHrEmail,
                        "HR",
                        "Approved Leave Cancelled",
                        leaveRequest.getEmployee().getName()
                                + " ("
                                + leaveRequest.getEmployee().getEmployeeCode()
                                + ") has cancelled their previously approved "
                                + leaveType
                                + " leave from "
                                + leaveRequest.getStartDate()
                                + " to "
                                + leaveRequest.getEndDate()
                                + ". Restored leave days: "
                                + leaveRequest.getTotalLeaveDays()
                                + ".",
                        "LEAVE"
                );
            }

            return mapToResponse(cancelledRequest);
        }

        throw new IllegalStateException(
                "This leave application cannot be cancelled."
        );
    }

    /**
     * Approves a pending leave request and deducts the approved leave days.
     * Also creates ON_LEAVE attendance records for working days that do
     * not already have an attendance record.
     */
    @Transactional
    public LeaveRequestResponse approveLeaveRequest(
            Long leaveRequestId,
            String hrEmail,
            LeaveReviewRequest request) {

        LeaveRequest leaveRequest =
                leaveRequestRepository.findById(leaveRequestId)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Leave application not found."
                        ));

        if (leaveRequest.getStatus() != LeaveStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending leave applications can be approved."
            );
        }

        Long employeeId = leaveRequest.getEmployee().getId();
        LeaveType leaveType = leaveRequest.getLeaveType();
        Integer leaveYear = leaveRequest.getStartDate().getYear();

        // Lock the balance row before checking available days.
        LeaveBalance balance =
                leaveBalanceRepository.findForUpdate(
                        employeeId,
                        leaveType,
                        leaveYear
                ).orElseThrow(() -> new IllegalStateException(
                        "Employee leave balance not found."
                ));

        // Count other pending requests to avoid approving beyond allocation.
        int otherPendingDays =
                leaveRequestRepository
                        .findByEmployee_IdOrderByAppliedAtDesc(employeeId)
                        .stream()
                        .filter(existing -> !existing.getId().equals(leaveRequestId))
                        .filter(existing -> existing.getLeaveType() == leaveType)
                        .filter(existing -> existing.getStatus() == LeaveStatus.PENDING)
                        .filter(existing -> existing.getStartDate().getYear() == leaveYear)
                        .mapToInt(LeaveRequest::getTotalLeaveDays)
                        .sum();

        int availableDays =
                balance.getAllocatedDays()
                        - balance.getUsedDays()
                        - otherPendingDays;

        if (leaveRequest.getTotalLeaveDays() > availableDays) {
            throw new IllegalStateException(
                    "Insufficient leave balance to approve this request."
            );
        }

        // Deduct leave days only after HR approval.
        balance.setUsedDays(
                balance.getUsedDays()
                        + leaveRequest.getTotalLeaveDays()
        );

        leaveBalanceRepository.save(balance);

        leaveRequest.setStatus(LeaveStatus.APPROVED);
        leaveRequest.setReviewedAt(LocalDateTime.now());
        leaveRequest.setReviewedByEmail(hrEmail);
        leaveRequest.setHrRemarks(
                request != null ? request.getRemarks() : null
        );

        LeaveRequest savedRequest =
                leaveRequestRepository.save(leaveRequest);

        // Reflect approved leave in attendance reports.
        createOnLeaveAttendanceRecords(savedRequest);

        // Notify the employee about the approval.
        notificationService.createNotification(
                leaveRequest.getEmployee().getEmail(),
                "EMPLOYEE",
                "Leave Application Approved",
                "Your " + leaveType
                        + " application from " + leaveRequest.getStartDate()
                        + " to " + leaveRequest.getEndDate()
                        + " has been approved. HR Remarks: "
                        + (request != null ? request.getRemarks() : ""),
                "LEAVE"
        );

        return mapToResponse(savedRequest);
    }

    /**
     * Creates attendance records with ON_LEAVE status for approved leave days.
     *
     * Weekends and active company holidays are excluded.
     * Existing attendance records are never overwritten.
     */
    private void createOnLeaveAttendanceRecords(
            LeaveRequest leaveRequest) {

        LocalDate startDate = leaveRequest.getStartDate();
        LocalDate endDate = leaveRequest.getEndDate();

        // Retrieve active company holidays within the approved leave period.
        Set<LocalDate> holidays =
                companyHolidayRepository
                        .findByActiveTrueAndHolidayDateBetween(
                                startDate,
                                endDate
                        )
                        .stream()
                        .map(CompanyHoliday::getHolidayDate)
                        .collect(Collectors.toSet());

        List<Attendance> attendanceRecords = new ArrayList<>();

        LocalDate currentDate = startDate;

        while (!currentDate.isAfter(endDate)) {

            DayOfWeek day = currentDate.getDayOfWeek();

            boolean isWeekend =
                    day == DayOfWeek.SATURDAY
                            || day == DayOfWeek.SUNDAY;

            boolean isHoliday = holidays.contains(currentDate);

            if (!isWeekend && !isHoliday) {

                boolean attendanceAlreadyExists =
                        attendanceRepository
                                .existsByEmployee_IdAndAttendanceDate(
                                        leaveRequest.getEmployee().getId(),
                                        currentDate
                                );

                if (!attendanceAlreadyExists) {

                    Attendance attendance = new Attendance();

                    attendance.setEmployee(leaveRequest.getEmployee());
                    attendance.setAttendanceDate(currentDate);
                    attendance.setCheckInAt(null);
                    attendance.setCheckOutAt(null);
                    attendance.setTotalWorkingMinutes(0);
                    attendance.setAttendanceStatus("ON_LEAVE");

                    attendanceRecords.add(attendance);
                }
            }

            currentDate = currentDate.plusDays(1);
        }

        if (!attendanceRecords.isEmpty()) {
            attendanceRepository.saveAll(attendanceRecords);
        }
    }

    /**
     * Removes automatically generated ON_LEAVE attendance records
     * when an approved leave is cancelled.
     *
     * Records containing check-in or check-out details are preserved.
     */
    private void removeOnLeaveAttendanceRecords(
            LeaveRequest leaveRequest) {

        List<Attendance> attendanceRecords =
                attendanceRepository
                        .findByEmployee_IdAndAttendanceDateBetweenOrderByAttendanceDateDesc(
                                leaveRequest.getEmployee().getId(),
                                leaveRequest.getStartDate(),
                                leaveRequest.getEndDate()
                        );

        List<Attendance> recordsToDelete = attendanceRecords
                .stream()
                .filter(attendance ->
                        "ON_LEAVE".equalsIgnoreCase(
                                attendance.getAttendanceStatus()))
                .filter(attendance ->
                        attendance.getCheckInAt() == null
                                && attendance.getCheckOutAt() == null)
                .toList();

        if (!recordsToDelete.isEmpty()) {
            attendanceRepository.deleteAll(recordsToDelete);
        }
    }

    /**
     * Rejects a pending leave request without deducting leave balance.
     */
    @Transactional
    public LeaveRequestResponse rejectLeaveRequest(
            Long leaveRequestId,
            String hrEmail,
            LeaveReviewRequest request) {

        LeaveRequest leaveRequest =
                leaveRequestRepository.findById(leaveRequestId)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Leave application not found."
                        ));

        if (leaveRequest.getStatus() != LeaveStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending leave applications can be rejected."
            );
        }

        leaveRequest.setStatus(LeaveStatus.REJECTED);
        leaveRequest.setReviewedAt(LocalDateTime.now());
        leaveRequest.setReviewedByEmail(hrEmail);
        leaveRequest.setHrRemarks(
                request != null ? request.getRemarks() : null
        );

        LeaveRequest savedRequest =
                leaveRequestRepository.save(leaveRequest);

        // Notify the employee about the rejection.
        notificationService.createNotification(
                leaveRequest.getEmployee().getEmail(),
                "EMPLOYEE",
                "Leave Application Rejected",
                "Your " + leaveRequest.getLeaveType()
                        + " application from " + leaveRequest.getStartDate()
                        + " to " + leaveRequest.getEndDate()
                        + " has been rejected. HR Remarks: "
                        + (request != null ? request.getRemarks() : ""),
                "LEAVE"
        );

        return mapToResponse(savedRequest);
    }

    /**
     * Retrieves all leave applications for HR review.
     */
    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getAllLeaveRequests() {

        return leaveRequestRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Retrieves leave applications filtered by their status.
     */
    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getLeaveRequestsByStatus(
            LeaveStatus status) {

        if (status == null) {
            throw new IllegalArgumentException(
                    "Leave status is required."
            );
        }

        return leaveRequestRepository.findAll()
                .stream()
                .filter(request -> request.getStatus() == status)
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Retrieves all leave applications submitted by a particular employee.
     */
    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getEmployeeLeaveRequests(
            Long employeeId) {

        return leaveRequestRepository
                .findByEmployee_IdOrderByAppliedAtDesc(employeeId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Searches and filters leave applications for HR.
     *
     * Supports employee name, employee code, email,
     * leave status, leave type, and date range.
     * Results are returned with pagination and sorting.
     */
    @Transactional(readOnly = true)
    public Page<LeaveRequestResponse> searchLeaveRequests(
            String search,
            LeaveStatus status,
            LeaveType leaveType,
            LocalDate fromDate,
            LocalDate toDate,
            Pageable pageable) {

        // Validate the date range.
        if (fromDate != null
                && toDate != null
                && toDate.isBefore(fromDate)) {

            throw new IllegalArgumentException(
                    "To date cannot be before from date."
            );
        }

        if (pageable == null) {
            throw new IllegalArgumentException(
                    "Pagination details are required."
            );
        }

        // Remove unnecessary spaces from the search text.
        String searchText = search == null ? null : search.trim();

        // Execute the dynamic search query and convert results to DTOs.
        return leaveRequestRepository.searchLeaveRequests(
                searchText,
                status,
                leaveType,
                fromDate,
                toDate,
                pageable
        ).map(this::mapToResponse);
    }

    /**
     * Converts a leave request entity into an API response DTO.
     */
    private LeaveRequestResponse mapToResponse(
            LeaveRequest leaveRequest) {

        LeaveRequestResponse response =
                new LeaveRequestResponse();

        response.setId(leaveRequest.getId());
        response.setEmployeeId(leaveRequest.getEmployee().getId());
        response.setEmployeeName(leaveRequest.getEmployee().getName());
        response.setEmployeeCode(leaveRequest.getEmployee().getEmployeeCode());
        response.setLeaveType(leaveRequest.getLeaveType());
        response.setStartDate(leaveRequest.getStartDate());
        response.setEndDate(leaveRequest.getEndDate());
        response.setTotalLeaveDays(leaveRequest.getTotalLeaveDays());
        response.setReason(leaveRequest.getReason());
        response.setStatus(leaveRequest.getStatus());
        response.setAppliedAt(leaveRequest.getAppliedAt());
        response.setReviewedAt(leaveRequest.getReviewedAt());
        response.setReviewedByEmail(leaveRequest.getReviewedByEmail());
        response.setHrRemarks(leaveRequest.getHrRemarks());

        return response;
    }
}