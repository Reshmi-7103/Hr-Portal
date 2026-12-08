
package com.hrportal.config;

import java.time.Year;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.hrportal.entity.LeavePolicy;
import com.hrportal.entity.LeaveType;
import com.hrportal.repository.LeavePolicyRepository;

/**
 * Initializes default company leave policies for the current year.
 */
@Configuration
public class LeavePolicyInitializer {

    @Bean
    public CommandLineRunner initializeLeavePolicies(
            LeavePolicyRepository leavePolicyRepository) {

        return args -> {

            Integer currentYear = Year.now().getValue();

            createPolicyIfNotExists(
                    leavePolicyRepository,
                    LeaveType.CASUAL_LEAVE,
                    12,
                    currentYear,
                    false
            );

            createPolicyIfNotExists(
                    leavePolicyRepository,
                    LeaveType.SICK_LEAVE,
                    12,
                    currentYear,
                    false
            );

            createPolicyIfNotExists(
                    leavePolicyRepository,
                    LeaveType.EARNED_LEAVE,
                    15,
                    currentYear,
                    false
            );
        };
    }

    /**
     * Creates a yearly default policy only when it does not already exist.
     */
    private void createPolicyIfNotExists(
            LeavePolicyRepository repository,
            LeaveType leaveType,
            int annualAllocation,
            Integer policyYear,
            boolean carryForwardAllowed) {

        boolean exists = repository
                .existsByLeaveTypeAndPolicyYear(
                        leaveType,
                        policyYear
                );

        if (!exists) {

            LeavePolicy policy = new LeavePolicy();

            policy.setLeaveType(leaveType);
            policy.setPolicyYear(policyYear);
            policy.setAnnualAllocation(annualAllocation);
            policy.setCarryForwardAllowed(carryForwardAllowed);
            policy.setMaxCarryForwardDays(null);
            policy.setActive(true);

            repository.save(policy);
        }
    }
}
