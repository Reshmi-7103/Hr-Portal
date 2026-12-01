
package com.hrportal.service;

import java.time.LocalDate;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hrportal.dto.CandidateSignupRequest;
import com.hrportal.dto.CandidateVerifyOtpRequest;
import com.hrportal.entity.Candidate;
import com.hrportal.repository.CandidateRepository;

/**
 * Service responsible for candidate registration and email verification.
 */
@Service
public class CandidateService {

    private final CandidateRepository candidateRepository;
    private final PasswordEncoder passwordEncoder;
    private final CandidateOtpService candidateOtpService;

    public CandidateService(
            CandidateRepository candidateRepository,
            PasswordEncoder passwordEncoder,
            CandidateOtpService candidateOtpService) {

        this.candidateRepository = candidateRepository;
        this.passwordEncoder = passwordEncoder;
        this.candidateOtpService = candidateOtpService;
    }

    /**
     * Registers a new candidate and sends an email verification OTP.
     */
    @Transactional
    public void registerCandidate(CandidateSignupRequest request) {

        // Check whether the request is valid
        if (request == null) {
            throw new IllegalArgumentException(
                    "Registration details are required.");
        }

        if (isBlank(request.getFullName())
                || isBlank(request.getEmail())
                || isBlank(request.getPassword())
                || isBlank(request.getConfirmPassword())) {

            throw new IllegalArgumentException(
                    "Name, email and password fields are required.");
        }

        String email = request.getEmail().trim().toLowerCase();
        String fullName = request.getFullName().trim();

        // Validate email format
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException(
                    "Please enter a valid email address.");
        }

        // Validate password length
        if (request.getPassword().length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters.");
        }

        // Confirm password validation
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException(
                    "Password and confirm password do not match.");
        }

        // Check duplicate email
        if (candidateRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "An account with this email already exists.");
        }

        // Validate date of birth
        if (request.getDateOfBirth() != null
                && request.getDateOfBirth().isAfter(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "Date of birth cannot be in the future.");
        }

        // Validate passing year
        if (request.getPassingYear() != null
                && request.getPassingYear() > LocalDate.now().getYear()) {

            throw new IllegalArgumentException(
                    "Passing year cannot be in the future.");
        }

        // Create candidate entity
        Candidate candidate = new Candidate();

        candidate.setFullName(fullName);
        candidate.setEmail(email);

        // Store encrypted password, never store plain password
        candidate.setPassword(
                passwordEncoder.encode(request.getPassword()));

        candidate.setPhone(request.getPhone());
        candidate.setDateOfBirth(request.getDateOfBirth());
        candidate.setAddress(request.getAddress());
        candidate.setCity(request.getCity());
        candidate.setHighestQualification(
                request.getHighestQualification());
        candidate.setCollegeName(request.getCollegeName());
        candidate.setPassingYear(request.getPassingYear());
        candidate.setSkills(request.getSkills());
        candidate.setExperienceLevel(request.getExperienceLevel());

        // Candidate must verify email before account activation
        candidate.setEmailVerified(false);
        candidate.setAccountStatus("PENDING_VERIFICATION");

        // Save candidate details
        candidateRepository.save(candidate);

        // Send email verification OTP
        candidateOtpService.sendOtp(email);
    }

    /**
     * Verifies the candidate's email OTP and activates the account.
     */
    
    public void verifyCandidateOtp(CandidateVerifyOtpRequest request) {

        if (request == null
                || isBlank(request.getEmail())
                || isBlank(request.getOtp())) {

            throw new IllegalArgumentException(
                    "Email and OTP are required.");
        }

        String email = request.getEmail().trim().toLowerCase();

        // Find candidate by email
        Candidate candidate = candidateRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Candidate account not found. Please register first."));

        // Prevent verification of an already active account
        if (Boolean.TRUE.equals(candidate.getEmailVerified())) {
            throw new IllegalArgumentException(
                    "Email is already verified.");
        }

        // Verify OTP
        candidateOtpService.verifyOtp(email, request.getOtp());

        // Activate candidate account after successful verification
        candidate.setEmailVerified(true);
        candidate.setAccountStatus("ACTIVE");

        candidateRepository.save(candidate);
    }

    /**
     * Checks whether a string is null, empty or blank.
     */
    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
