
package com.hrportal.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.hrportal.dto.CandidateLoginRequest;
import com.hrportal.dto.CandidateLoginResponse;
import com.hrportal.entity.Candidate;
import com.hrportal.repository.CandidateRepository;

/**
 * Service responsible for candidate authentication and login.
 */
@Service
public class CandidateAuthService {

    private final CandidateRepository candidateRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public CandidateAuthService(
            CandidateRepository candidateRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.candidateRepository = candidateRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    /**
     * Authenticates a candidate and generates a JWT token.
     */
    public CandidateLoginResponse loginCandidate(
            CandidateLoginRequest request) {

        // Validate login request
        if (request == null
                || request.getEmail() == null
                || request.getEmail().isBlank()
                || request.getPassword() == null
                || request.getPassword().isBlank()) {

            throw new IllegalArgumentException(
                    "Email and password are required.");
        }

        // Normalize email address
        String email = request.getEmail().trim().toLowerCase();

        // Find candidate account
        Candidate candidate = candidateRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid email or password."));

        // Check whether email is verified
        if (!Boolean.TRUE.equals(candidate.getEmailVerified())) {

            throw new IllegalArgumentException(
                    "Please verify your email before logging in.");
        }

        // Check whether candidate account is active
        if (!"ACTIVE".equalsIgnoreCase(candidate.getAccountStatus())) {

            throw new IllegalArgumentException(
                    "Your candidate account is not active.");
        }

        // Verify password using BCrypt
        if (!passwordEncoder.matches(
                request.getPassword(),
                candidate.getPassword())) {

            throw new IllegalArgumentException(
                    "Invalid email or password.");
        }

        // Generate JWT token with CANDIDATE role
        String token = jwtService.generateToken(
                candidate.getEmail(),
                "CANDIDATE");

        // Prepare login response
        return new CandidateLoginResponse(
                token,
                candidate.getId(),
                candidate.getFullName(),
                candidate.getEmail(),
                "CANDIDATE");
    }
}
