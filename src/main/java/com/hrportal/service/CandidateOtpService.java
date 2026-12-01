
package com.hrportal.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hrportal.entity.CandidateOtpVerification;
import com.hrportal.repository.CandidateOtpVerificationRepository;

/**
 * Service responsible for candidate email OTP generation and verification.
 * This service is independent of the existing HR OTP service.
 */
@Service
public class CandidateOtpService {

    private final CandidateOtpVerificationRepository otpRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;

    private final SecureRandom secureRandom = new SecureRandom();

    public CandidateOtpService(
            CandidateOtpVerificationRepository otpRepository,
            PasswordEncoder passwordEncoder,
            JavaMailSender mailSender) {

        this.otpRepository = otpRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
    }

    /**
     * Generates a six-digit OTP, stores its hash,
     * and sends the OTP to the candidate's email.
     */
    @Transactional
    public void sendOtp(String email) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required.");
        }

        email = email.trim().toLowerCase();

        int otpNumber = 100000 + secureRandom.nextInt(900000);
        String otp = String.valueOf(otpNumber);

        // Delete previous OTP records for this email
        otpRepository.deleteByEmail(email);

        CandidateOtpVerification verification =
                new CandidateOtpVerification();

        verification.setEmail(email);
        verification.setOtpHash(passwordEncoder.encode(otp));
        verification.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        verification.setVerified(false);
        verification.setAttempts(0);
        verification.setCreatedAt(LocalDateTime.now());

        otpRepository.save(verification);

        // Prepare candidate email verification message
        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(email);
        message.setSubject(
                "Account Email Verification - Careers Portal");

        message.setText(
                "Hello,\n\n"
                + "Thank you for creating an account on our Careers Portal.\n\n"
                + "Your OTP for email verification is: " + otp
                + "\n\nThis OTP is valid for 5 minutes."
                + "\n\nPlease do not share it with anyone."
                + "\n\nAfter verifying your email, you can access "
                + "your candidate account, explore available job "
                + "opportunities, and submit applications."
                + "\n\nBest Regards,\nRecruitment Team"
        );

        mailSender.send(message);
    }

    /**
     * Verifies the candidate's OTP.
     * Allows a maximum of five incorrect attempts.
     *
     * Incorrect OTP attempts are saved even when an exception is thrown.
     */
    @Transactional(noRollbackFor = IllegalArgumentException.class)
    public void verifyOtp(String email, String enteredOtp) {

        if (email == null || email.isBlank()
                || enteredOtp == null || enteredOtp.isBlank()) {

            throw new IllegalArgumentException(
                    "Email and OTP are required.");
        }

        email = email.trim().toLowerCase();
        enteredOtp = enteredOtp.trim();

        CandidateOtpVerification verification =
                otpRepository.findTopByEmailOrderByCreatedAtDesc(email)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "OTP not found. Please request a new OTP."));

        if (verification.isVerified()) {
            throw new IllegalArgumentException(
                    "OTP has already been used.");
        }

        if (verification.getAttempts() >= 5) {
            throw new IllegalArgumentException(
                    "Maximum OTP attempts exceeded. Please request a new OTP.");
        }

        if (LocalDateTime.now().isAfter(verification.getExpiresAt())) {
            throw new IllegalArgumentException(
                    "OTP has expired. Please request a new OTP.");
        }

        // Compare entered OTP with the stored hash
        if (!passwordEncoder.matches(
                enteredOtp, verification.getOtpHash())) {

            int attempts = verification.getAttempts() + 1;
            verification.setAttempts(attempts);

            otpRepository.save(verification);

            if (attempts >= 5) {
                throw new IllegalArgumentException(
                        "Maximum OTP attempts exceeded. Please request a new OTP.");
            }

            throw new IllegalArgumentException(
                    "Invalid OTP. Attempts remaining: "
                    + (5 - attempts));
        }

        // Mark OTP as verified
        verification.setVerified(true);
        otpRepository.save(verification);
    }
}
