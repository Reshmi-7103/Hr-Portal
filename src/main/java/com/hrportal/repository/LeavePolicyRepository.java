
package com.hrportal.repository;

import java.util.List;
import java.util.Optional;

import com.hrportal.entity.LeavePolicy;
import com.hrportal.entity.LeaveType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


/**
 * Repository for managing company leave policies.
 */
@Repository
public interface LeavePolicyRepository extends JpaRepository<LeavePolicy, Long> {

	/**
	 * Finds the policy configured for a particular leave type.
	 */
	Optional<LeavePolicy> findByLeaveType(LeaveType leaveType);

	/**
	 * Retrieves all active leave policies.
	 */
	List<LeavePolicy> findByActiveTrue();

	/**
	 * Checks whether a policy already exists for a leave type.
	 */
	boolean existsByLeaveType(LeaveType leaveType);

	/**
	 * Finds a leave policy for a specific leave type and year.
	 */
	Optional<LeavePolicy> findByLeaveTypeAndPolicyYear(LeaveType leaveType, Integer policyYear);

	/**
	 * Retrieves all active leave policies for a specific year.
	 */
	List<LeavePolicy> findByPolicyYearAndActiveTrue(Integer policyYear);

	/**
	 * Checks whether a policy already exists for a leave type and year.
	 */
	boolean existsByLeaveTypeAndPolicyYear(LeaveType leaveType, Integer policyYear);
}
