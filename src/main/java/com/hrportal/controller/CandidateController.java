
package com.hrportal.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.hrportal.dto.CandidateSignupRequest;
import com.hrportal.dto.CandidateVerifyOtpRequest;
import com.hrportal.dto.CandidateLoginRequest;
import com.hrportal.dto.CandidateLoginResponse;
import com.hrportal.service.CandidateService;
import com.hrportal.service.CandidateAuthService;

/**
 * Controller responsible for candidate registration,
 * email verification and login APIs.
 */
@RestController
@RequestMapping("/api/candidates")
@CrossOrigin(origins = "http://localhost:5173")
public class CandidateController {

    private final CandidateService candidateService;
    private final CandidateAuthService candidateAuthService;

    public CandidateController(
            CandidateService candidateService,
            CandidateAuthService candidateAuthService) {

        this.candidateService = candidateService;
        this.candidateAuthService = candidateAuthService;
    }

    /**
     * Registers a new candidate.
     */
    @PostMapping("/register")
    public ResponseEntity<String> registerCandidate(
            @RequestBody CandidateSignupRequest request) {

        candidateService.registerCandidate(request);

        return ResponseEntity.ok(
                "Registration successful. Please check your email for OTP verification.");
    }

    /**
     * Verifies the candidate's email using OTP.
     */
    @PostMapping("/verify-otp")
    public ResponseEntity<String> verifyCandidateOtp(
            @RequestBody CandidateVerifyOtpRequest request) {

        candidateService.verifyCandidateOtp(request);

        return ResponseEntity.ok(
                "Email verified successfully. You can now log in.");
    }

    /**
     * Authenticates a candidate and returns JWT token.
     */
    @PostMapping("/login")
    public ResponseEntity<CandidateLoginResponse> loginCandidate(
            @RequestBody CandidateLoginRequest request) {

        CandidateLoginResponse response =
                candidateAuthService.loginCandidate(request);

        return ResponseEntity.ok(response);
    }
}
