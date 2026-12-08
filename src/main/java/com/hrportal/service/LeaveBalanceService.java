
package com.hrportal.service;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hrportal.dto.LeaveBalanceResponse;
import com.hrportal.dto.LeaveBalanceUpdateRequest;
import com.hrportal.entity.Employee;
import com.hrportal.entity.LeaveBalance;
import com.hrportal.entity.LeaveRequest;
import com.hrportal.entity.LeaveStatus;
import com.hrportal.repository.EmployeeRepository;
import com.hrportal.repository.LeaveBalanceRepository;
import com.hrportal.repository.LeavePolicyRepository;
import com.hrportal.repository.LeaveRequestRepository;

/**
 * Handles employee leave balance initialization, retrieval, and individual
 * leave allocation management.
 */
@Service
public class LeaveBalanceService {

	private final LeaveBalanceRepository leaveBalanceRepository;
	private final LeavePolicyRepository leavePolicyRepository;
	private final EmployeeRepository employeeRepository;
	private final LeaveRequestRepository leaveRequestRepository;

	/**
	 * Constructor-based dependency injection.
	 */
	public LeaveBalanceService(LeaveBalanceRepository leaveBalanceRepository,
			LeavePolicyRepository leavePolicyRepository, EmployeeRepository employeeRepository,
			LeaveRequestRepository leaveRequestRepository) {

		this.leaveBalanceRepository = leaveBalanceRepository;
		this.leavePolicyRepository = leavePolicyRepository;
		this.employeeRepository = employeeRepository;
		this.leaveRequestRepository = leaveRequestRepository;
	}

	/**
	 * Initializes yearly leave balances using active company policies.
	 */
	@Transactional
	public void initializeLeaveBalances(Long employeeId, Integer year) {

		Employee employee = employeeRepository.findById(employeeId)
				.orElseThrow(() -> new IllegalArgumentException("Employee not found."));

		List<com.hrportal.entity.LeavePolicy> policies = leavePolicyRepository.findByPolicyYearAndActiveTrue(year);

		for (com.hrportal.entity.LeavePolicy policy : policies) {

			boolean exists = leaveBalanceRepository.existsByEmployee_IdAndLeaveTypeAndLeaveYear(employeeId,
					policy.getLeaveType(), year);

			if (!exists) {

				LeaveBalance balance = new LeaveBalance();

				balance.setEmployee(employee);
				balance.setLeaveType(policy.getLeaveType());
				balance.setLeaveYear(year);
				balance.setAllocatedDays(policy.getAnnualAllocation());
				balance.setUsedDays(0);

				leaveBalanceRepository.save(balance);
			}
		}
	}

	/**
	 * Retrieves all leave balances for an employee in a given year.
	 */
	@Transactional
	public List<LeaveBalanceResponse> getEmployeeLeaveBalances(Long employeeId, Integer year) {

		employeeRepository.findById(employeeId).orElseThrow(() -> new IllegalArgumentException("Employee not found."));

		if (year == null || year < 2026) {
			throw new IllegalArgumentException("Invalid leave year.");
		}

		initializeLeaveBalances(employeeId, year);

		List<LeaveBalance> balances = leaveBalanceRepository.findByEmployee_IdAndLeaveYear(employeeId, year);

		List<LeaveBalanceResponse> responses = new ArrayList<>();

		for (LeaveBalance balance : balances) {
			responses.add(mapToResponse(balance));
		}

		return responses;
	}

	/**
	 * Retrieves leave balances for the current calendar year.
	 */
	@Transactional
	public List<LeaveBalanceResponse> getCurrentYearLeaveBalances(Long employeeId) {

		return getEmployeeLeaveBalances(employeeId, Year.now().getValue());
	}

	/**
	 * Updates the individual yearly leave allocation of an employee.
	 *
	 * Used leave days and pending leave reservations are preserved. Previous year's
	 * allocations cannot be modified.
	 */
	@Transactional
	public LeaveBalanceResponse updateEmployeeLeaveAllocation(Long employeeId, LeaveBalanceUpdateRequest request) {

		if (request == null || request.getLeaveType() == null || request.getLeaveYear() == null
				|| request.getAllocatedDays() == null) {

			throw new IllegalArgumentException("All leave allocation details are required.");
		}

		Integer year = request.getLeaveYear();
		Integer newAllocation = request.getAllocatedDays();

		if (year < 2026) {
			throw new IllegalArgumentException("Invalid leave year.");
		}

		if (year < Year.now().getValue()) {
			throw new IllegalArgumentException("Previous year's leave balances cannot be modified.");
		}

		if (newAllocation < 1 || newAllocation > 365) {
			throw new IllegalArgumentException("Allocation must be between 1 and 365 days.");
		}

		Employee employee = employeeRepository.findById(employeeId)
				.orElseThrow(() -> new IllegalArgumentException("Employee not found."));

		// Initialize the employee's standard yearly balances if available.
		initializeLeaveBalances(employeeId, year);

		LeaveBalance balance = leaveBalanceRepository
				.findByEmployee_IdAndLeaveTypeAndLeaveYear(employeeId, request.getLeaveType(), year).orElseGet(() -> {

					// Create an individual balance if no policy initialized it.
					LeaveBalance newBalance = new LeaveBalance();

					newBalance.setEmployee(employee);
					newBalance.setLeaveType(request.getLeaveType());
					newBalance.setLeaveYear(year);
					newBalance.setUsedDays(0);

					return newBalance;
				});

		int usedDays = balance.getUsedDays();

		// Count pending leave days because they are reserved for employees.
		List<LeaveRequest> employeeRequests = leaveRequestRepository.findByEmployee_IdOrderByAppliedAtDesc(employeeId);

		int pendingDays = employeeRequests.stream()
				.filter(leaveRequest -> leaveRequest.getLeaveType() == request.getLeaveType())
				.filter(leaveRequest -> leaveRequest.getStatus() == LeaveStatus.PENDING)
				.filter(leaveRequest -> leaveRequest.getStartDate().getYear() == year)
				.mapToInt(LeaveRequest::getTotalLeaveDays).sum();

		if (newAllocation < usedDays + pendingDays) {
			throw new IllegalArgumentException(
					"Allocation cannot be less than the total of used and pending leave days. " + "Used days: "
							+ usedDays + ", Pending days: " + pendingDays);
		}

		// Update only the allocated days; preserve existing usage.
		balance.setAllocatedDays(newAllocation);

		LeaveBalance savedBalance = leaveBalanceRepository.save(balance);

		return mapToResponse(savedBalance);
	}

	/**
	 * Converts a LeaveBalance entity into its response DTO.
	 */
	private LeaveBalanceResponse mapToResponse(LeaveBalance balance) {

		LeaveBalanceResponse response = new LeaveBalanceResponse();

		response.setLeaveType(balance.getLeaveType());
		response.setLeaveYear(balance.getLeaveYear());
		response.setAllocatedDays(balance.getAllocatedDays());
		response.setUsedDays(balance.getUsedDays());
		response.setRemainingDays(balance.getRemainingDays());

		return response;
	}
}
