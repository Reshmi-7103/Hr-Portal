
package com.hrportal.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrportal.entity.CandidateOtpVerification;

/**
 * Repository for managing candidate OTP verification records.
 */
@Repository
public interface CandidateOtpVerificationRepository
        extends JpaRepository<CandidateOtpVerification, Long> {

    // Find the latest OTP generated for a candidate email
    Optional<CandidateOtpVerification> findTopByEmailOrderByCreatedAtDesc(
            String email);

    // Delete previous OTP records before generating a new OTP
    void deleteByEmail(String email);
}
