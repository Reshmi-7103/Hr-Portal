
package com.hrportal.service;

import java.time.Year;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hrportal.dto.LeavePolicyRequest;
import com.hrportal.dto.LeavePolicyResponse;
import com.hrportal.entity.LeaveBalance;
import com.hrportal.entity.LeavePolicy;
import com.hrportal.entity.LeaveRequest;
import com.hrportal.entity.LeaveStatus;
import com.hrportal.repository.LeaveBalanceRepository;
import com.hrportal.repository.LeavePolicyRepository;
import com.hrportal.repository.LeaveRequestRepository;

/**
 * Handles yearly company leave policy management.
 *
 * Responsibilities:
 * 1. Retrieve yearly leave policies.
 * 2. Create or update yearly policies.
 * 3. Synchronize policy allocations with employee balances.
 * 4. Protect previous year's policies.
 * 5. Validate used and pending leave requests before reducing allocation.
 */
@Service
public class LeavePolicyService {

    private final LeavePolicyRepository leavePolicyRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final LeaveRequestRepository leaveRequestRepository;

    /**
     * Constructor-based dependency injection.
     */
    public LeavePolicyService(
            LeavePolicyRepository leavePolicyRepository,
            LeaveBalanceRepository leaveBalanceRepository,
            LeaveRequestRepository leaveRequestRepository) {

        this.leavePolicyRepository = leavePolicyRepository;
        this.leaveBalanceRepository = leaveBalanceRepository;
        this.leaveRequestRepository = leaveRequestRepository;
    }

    /**
     * Retrieves all active leave policies for a particular year.
     */
    @Transactional(readOnly = true)
    public List<LeavePolicyResponse> getPoliciesByYear(Integer year) {

        if (year == null || year < 2026) {
            throw new IllegalArgumentException("Invalid policy year.");
        }

        return leavePolicyRepository
                .findByPolicyYearAndActiveTrue(year)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Creates a new yearly leave policy or updates an existing policy.
     * Previous years cannot be modified.
     * Carry-forward is disabled for every leave type.
     */
    @Transactional
    public LeavePolicyResponse savePolicy(LeavePolicyRequest request) {

        // Validate request details.
        if (request == null
                || request.getLeaveType() == null
                || request.getPolicyYear() == null
                || request.getAnnualAllocation() == null) {

            throw new IllegalArgumentException(
                    "All leave policy details are required."
            );
        }

        Integer currentYear = Year.now().getValue();

        // Prevent modification of previous year's policies.
        if (request.getPolicyYear() < currentYear) {
            throw new IllegalArgumentException(
                    "Previous year's leave policies cannot be modified."
            );
        }

        // Validate annual allocation.
        if (request.getAnnualAllocation() < 1
                || request.getAnnualAllocation() > 365) {

            throw new IllegalArgumentException(
                    "Annual allocation must be between 1 and 365 days."
            );
        }

        // Fetch existing employee balances for this leave type and year.
        List<LeaveBalance> balances =
                leaveBalanceRepository.findByLeaveTypeAndLeaveYear(
                        request.getLeaveType(),
                        request.getPolicyYear()
                );

        // Validate used and pending leave days for every employee.
        for (LeaveBalance balance : balances) {

            int usedDays = balance.getUsedDays();

            // Fetch the employee's leave requests.
            List<LeaveRequest> employeeRequests =
                    leaveRequestRepository
                            .findByEmployee_IdOrderByAppliedAtDesc(
                                    balance.getEmployee().getId()
                            );

            // Calculate pending leave days for the same type and year.
            int pendingDays = employeeRequests.stream()
                    .filter(leaveRequest ->
                            leaveRequest.getLeaveType() == request.getLeaveType())
                    .filter(leaveRequest ->
                            leaveRequest.getStatus() == LeaveStatus.PENDING)
                    .filter(leaveRequest ->
                            leaveRequest.getStartDate().getYear()
                                    == request.getPolicyYear())
                    .mapToInt(LeaveRequest::getTotalLeaveDays)
                    .sum();

            // Used and pending leave days must fit within the new allocation.
            if (request.getAnnualAllocation() < usedDays + pendingDays) {

                throw new IllegalArgumentException(
                        "Allocation cannot be reduced below used and pending leave days "
                        + "for employee ID " + balance.getEmployee().getId()
                );
            }
        }

        // Find existing policy or create a new policy.
        LeavePolicy policy = leavePolicyRepository
                .findByLeaveTypeAndPolicyYear(
                        request.getLeaveType(),
                        request.getPolicyYear()
                )
                .orElseGet(LeavePolicy::new);

        policy.setLeaveType(request.getLeaveType());
        policy.setPolicyYear(request.getPolicyYear());
        policy.setAnnualAllocation(request.getAnnualAllocation());

        // Carry-forward is disabled for all leave types.
        policy.setCarryForwardAllowed(false);
        policy.setMaxCarryForwardDays(null);
        policy.setActive(true);

        // Save the policy.
        LeavePolicy savedPolicy =
                leavePolicyRepository.save(policy);

        // Synchronize allocation without changing used days.
        for (LeaveBalance balance : balances) {
            balance.setAllocatedDays(
                    savedPolicy.getAnnualAllocation()
            );
        }

        leaveBalanceRepository.saveAll(balances);

        return mapToResponse(savedPolicy);
    }

    /**
     * Converts a LeavePolicy entity into its response DTO.
     */
    private LeavePolicyResponse mapToResponse(LeavePolicy policy) {

        return new LeavePolicyResponse(
                policy.getId(),
                policy.getLeaveType(),
                policy.getPolicyYear(),
                policy.getAnnualAllocation(),
                policy.getCarryForwardAllowed(),
                policy.getActive()
        );
    }
}
