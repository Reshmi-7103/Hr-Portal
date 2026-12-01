
package com.hrportal.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hrportal.entity.HrRegistrationDraft;
import com.hrportal.entity.OtpVerification;
import com.hrportal.repository.HrRegistrationDraftRepository;
import com.hrportal.repository.OtpVerificationRepository;

@Service
public class OtpService {

    private final OtpVerificationRepository otpRepository;
    private final HrRegistrationDraftRepository draftRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;
    private final OtpAttemptService otpAttemptService;

    private final SecureRandom secureRandom = new SecureRandom();

    public OtpService(
            OtpVerificationRepository otpRepository,
            HrRegistrationDraftRepository draftRepository,
            PasswordEncoder passwordEncoder,
            JavaMailSender mailSender,
            OtpAttemptService otpAttemptService) {

        this.otpRepository = otpRepository;
        this.draftRepository = draftRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
        this.otpAttemptService = otpAttemptService;
    }

    // STEP 1: Generate and send OTP
    @Transactional
    public void sendOtp(String email) {

        int otpNumber = 100000 + secureRandom.nextInt(900000);
        String otp = String.valueOf(otpNumber);

        // Delete previous OTP
        otpRepository.deleteByEmail(email);

        OtpVerification verification = new OtpVerification();

        verification.setEmail(email);
        verification.setOtpHash(passwordEncoder.encode(otp));
        verification.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        verification.setVerified(false);
        verification.setAttempts(0);
        verification.setCreatedAt(LocalDateTime.now());

        otpRepository.save(verification);

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(email);
        message.setSubject("HR Portal - Email Verification OTP");

        message.setText(
                "Hello,\n\n"
                + "Your OTP for HR Portal registration is: " + otp
                + "\n\nThis OTP is valid for 5 minutes."
                + "\n\nPlease do not share this OTP with anyone."
                + "\n\nRegards,\nHR Portal Team"
        );

        mailSender.send(message);
    }

    // STEP 2: Verify OTP and generate verification token
    @Transactional
    public String verifyOtp(String email, String enteredOtp) {

        if (email == null || email.isBlank()
                || enteredOtp == null || enteredOtp.isBlank()) {

            throw new IllegalArgumentException(
                    "Email and OTP are required.");
        }

        email = email.trim().toLowerCase();

        HrRegistrationDraft draft = draftRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Registration draft not found. Please register again."));

        if (LocalDateTime.now().isAfter(draft.getExpiresAt())) {
            throw new IllegalArgumentException(
                    "Registration session expired. Please register again.");
        }

        OtpVerification verification = otpRepository
                .findTopByEmailOrderByCreatedAtDesc(email)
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

        // Check entered OTP
        if (!passwordEncoder.matches(
                enteredOtp, verification.getOtpHash())) {

            int attempts = otpAttemptService.recordFailedAttempt(
                    verification.getId());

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

        // Generate secure verification token
        byte[] tokenBytes = new byte[32];
        secureRandom.nextBytes(tokenBytes);

        String verificationToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(tokenBytes);

        // Store only token hash
        draft.setVerificationTokenHash(
                passwordEncoder.encode(verificationToken));

        draft.setVerificationTokenExpiresAt(
                LocalDateTime.now().plusMinutes(5));

        draftRepository.save(draft);

        // Return original token once
        return verificationToken;
    }
}
