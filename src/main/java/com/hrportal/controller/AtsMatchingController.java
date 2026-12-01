
package com.hrportal.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hrportal.dto.AtsMatchResponse;
import com.hrportal.service.AtsMatchingService;

/**
 * Controller responsible for candidate ATS resume matching operations.
 */
@RestController
@RequestMapping("/api/candidates/ats")
@CrossOrigin(origins = "http://localhost:5173")
public class AtsMatchingController {

    private final AtsMatchingService atsMatchingService;

    // Constructor injection for ATS matching service.
    public AtsMatchingController(AtsMatchingService atsMatchingService) {
        this.atsMatchingService = atsMatchingService;
    }

    /**
     * Calculates the match percentage between the authenticated
     * candidate's resume and a selected job.
     */
    @GetMapping("/match")
    public ResponseEntity<AtsMatchResponse> calculateMatch(
            @RequestParam Long resumeId,
            @RequestParam Long jobId,
            Authentication authentication) {

        // Get the authenticated candidate's email from JWT.
        String candidateEmail = authentication.getName();

        // Calculate resume and job skill matching results.
        AtsMatchResponse response = atsMatchingService.calculateMatch(
                candidateEmail,
                resumeId,
                jobId
        );

        return ResponseEntity.ok(response);
    }
}
