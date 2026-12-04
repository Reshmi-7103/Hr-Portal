
package com.hrportal.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrportal.entity.EmployeeOtpVerification;

/**
 * Repository for employee OTP verification and activation-token records.
 */
@Repository
public interface EmployeeOtpVerificationRepository
        extends JpaRepository<EmployeeOtpVerification, Long> {

    // Find the latest OTP record for an employee email.
    Optional<EmployeeOtpVerification>
            findTopByEmailIgnoreCaseOrderByCreatedAtDesc(String email);

    // Check whether an OTP record exists for the email.
    boolean existsByEmailIgnoreCase(String email);

    // Delete OTP records associated with an email.
    void deleteByEmailIgnoreCase(String email);

    // Find a verified OTP record using the hashed activation token.
    Optional<EmployeeOtpVerification>
            findByActivationTokenHashAndVerifiedTrue(String activationTokenHash);
}
