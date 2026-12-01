
package com.hrportal.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.hrportal.entity.OtpVerification;
import com.hrportal.repository.OtpVerificationRepository;

@Service
public class OtpAttemptService {

    private final OtpVerificationRepository otpRepository;

    public OtpAttemptService(
            OtpVerificationRepository otpRepository) {
        this.otpRepository = otpRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public int recordFailedAttempt(Long otpId) {

        OtpVerification verification = otpRepository.findById(otpId)
                .orElseThrow(() ->
                        new IllegalArgumentException("OTP record not found."));

        int attempts = verification.getAttempts() + 1;

        verification.setAttempts(attempts);

        otpRepository.save(verification);

        return attempts;
    }
}
