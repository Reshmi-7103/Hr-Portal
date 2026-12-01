
package com.hrportal.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.hrportal.dto.CandidateProfileResponse;
import com.hrportal.dto.CandidateProfileUpdateRequest;
import com.hrportal.service.CandidateProfileService;

/**
 * Controller responsible for candidate profile operations.
 */
@RestController
@RequestMapping("/api/candidates/profile")
@CrossOrigin(origins = "http://localhost:5173")
public class CandidateProfileController {

    private final CandidateProfileService candidateProfileService;

    public CandidateProfileController(
            CandidateProfileService candidateProfileService) {

        this.candidateProfileService = candidateProfileService;
    }

    /**
     * Retrieves the profile of the logged-in candidate.
     */
    @GetMapping
    public ResponseEntity<CandidateProfileResponse> getMyProfile(
            Authentication authentication) {

        String email = authentication.getName();

        CandidateProfileResponse response =
                candidateProfileService.getMyProfile(email);

        return ResponseEntity.ok(response);
    }

    /**
     * Updates the profile of the logged-in candidate.
     */
    @PutMapping
    public ResponseEntity<CandidateProfileResponse> updateMyProfile(
            @RequestBody CandidateProfileUpdateRequest request,
            Authentication authentication) {

        String email = authentication.getName();

        CandidateProfileResponse response =
                candidateProfileService.updateMyProfile(email, request);

        return ResponseEntity.ok(response);
    }
}
