
package com.hrportal.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrportal.entity.PasswordResetOtp;

/**
 * Repository for managing password reset OTP records.
 */
@Repository
public interface PasswordResetOtpRepository
        extends JpaRepository<PasswordResetOtp, Long> {

    /**
     * Finds the latest password reset OTP for a specific email and role.
     */
    Optional<PasswordResetOtp> findTopByEmailAndRoleOrderByCreatedAtDesc(
            String email, String role);

    /**
     * Deletes previous password reset OTP records for an email and role.
     */
    void deleteByEmailAndRole(String email, String role);
}
