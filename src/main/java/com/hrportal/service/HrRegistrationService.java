
package com.hrportal.service;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hrportal.dto.HrRegistrationDetailsRequest;
import com.hrportal.entity.HrRegistrationDraft;
import com.hrportal.entity.HrUser;
import com.hrportal.entity.OtpVerification;
import com.hrportal.repository.HrRegistrationDraftRepository;
import com.hrportal.repository.HrUserRepository;
import com.hrportal.repository.OtpVerificationRepository;
import com.hrportal.repository.SuperAdminRepository;

@Service
public class HrRegistrationService {

    private final HrRegistrationDraftRepository draftRepository;
    private final HrUserRepository hrUserRepository;
    private final SuperAdminRepository superAdminRepository;
    private final OtpVerificationRepository otpRepository;
    private final PasswordEncoder passwordEncoder;
    private final OtpService otpService;

    public HrRegistrationService(
            HrRegistrationDraftRepository draftRepository,
            HrUserRepository hrUserRepository,
            SuperAdminRepository superAdminRepository,
            OtpVerificationRepository otpRepository,
            PasswordEncoder passwordEncoder,
            OtpService otpService) {

        this.draftRepository = draftRepository;
        this.hrUserRepository = hrUserRepository;
        this.superAdminRepository = superAdminRepository;
        this.otpRepository = otpRepository;
        this.passwordEncoder = passwordEncoder;
        this.otpService = otpService;
    }

    // STEP 1: Start registration and send OTP
    @Transactional
    public void startRegistration(
            String name,
            String email,
            String password,
            String confirmPassword) {

        if (name == null || name.isBlank()
                || email == null || email.isBlank()
                || password == null || password.isBlank()
                || confirmPassword == null || confirmPassword.isBlank()) {

            throw new IllegalArgumentException(
                    "All registration fields are required.");
        }

        email = email.trim().toLowerCase();

        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException(
                    "Password and Confirm Password do not match.");
        }

        if (hrUserRepository.existsByEmail(email)
                || superAdminRepository.existsByEmail(email)) {

            throw new IllegalArgumentException(
                    "This email is already registered.");
        }

        HrRegistrationDraft draft = draftRepository
                .findByEmail(email)
                .orElseGet(HrRegistrationDraft::new);

        draft.setName(name.trim());
        draft.setEmail(email);
        draft.setPasswordHash(passwordEncoder.encode(password));
        draft.setCreatedAt(LocalDateTime.now());
        draft.setExpiresAt(LocalDateTime.now().plusMinutes(10));

        // Remove any old verification token
        draft.setVerificationTokenHash(null);
        draft.setVerificationTokenExpiresAt(null);

        draftRepository.save(draft);

        otpService.sendOtp(email);
    }

    // STEP 2: Complete registration after token validation
    @Transactional
    public HrUser completeRegistration(
            HrRegistrationDetailsRequest request) {

        if (request == null || request.getEmail() == null
                || request.getEmail().isBlank()
                || request.getVerificationToken() == null
                || request.getVerificationToken().isBlank()) {

            throw new IllegalArgumentException(
                    "Email and verification token are required.");
        }

        String email = request.getEmail().trim().toLowerCase();

        HrRegistrationDraft draft = draftRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Registration draft not found. Please register again."));

        // Check registration session expiry
        if (LocalDateTime.now().isAfter(draft.getExpiresAt())) {
            throw new IllegalArgumentException(
                    "Registration session expired. Please register again.");
        }

        // Check whether token exists
        if (draft.getVerificationTokenHash() == null
                || draft.getVerificationTokenExpiresAt() == null) {

            throw new IllegalArgumentException(
                    "Please verify your email OTP first.");
        }

        // Check token expiry
        if (LocalDateTime.now().isAfter(
                draft.getVerificationTokenExpiresAt())) {

            throw new IllegalArgumentException(
                    "Verification token expired. Please verify OTP again.");
        }

        // Compare submitted token with stored hash
        if (!passwordEncoder.matches(
                request.getVerificationToken(),
                draft.getVerificationTokenHash())) {

            throw new IllegalArgumentException(
                    "Invalid verification token.");
        }

        // Check email is not already registered
        if (hrUserRepository.existsByEmail(email)
                || superAdminRepository.existsByEmail(email)) {

            throw new IllegalArgumentException(
                    "This email is already registered.");
        }

        // Validate phone number
        if (request.getPhone() == null
                || !request.getPhone().matches("[0-9]{10}")) {

            throw new IllegalArgumentException(
                    "Please enter a valid 10-digit phone number.");
        }

        // Validate date of birth
        if (request.getDateOfBirth() == null
                || request.getDateOfBirth().isAfter(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "Please enter a valid date of birth.");
        }

        // Validate date of joining
        if (request.getDateOfJoining() == null) {
            throw new IllegalArgumentException(
                    "Date of joining is required.");
        }

        // Create HR account
        HrUser hrUser = new HrUser();

        hrUser.setName(draft.getName());
        hrUser.setEmail(draft.getEmail());
        hrUser.setPassword(draft.getPasswordHash());
        hrUser.setPhone(request.getPhone());
        hrUser.setDateOfBirth(request.getDateOfBirth());
        hrUser.setDateOfJoining(request.getDateOfJoining());

        hrUser.setEmailVerified(true);
        hrUser.setStatus("PENDING");
        hrUser.setCreatedAt(LocalDateTime.now());

        HrUser savedHr = hrUserRepository.save(hrUser);

        // Delete temporary registration data after successful registration
        draftRepository.deleteByEmail(email);
        otpRepository.deleteByEmail(email);

        return savedHr;
    }
}
