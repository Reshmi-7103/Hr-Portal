
package com.hrportal.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.hrportal.dto.CandidateApplicationResponse;
import com.hrportal.service.JobApplicationService;

/**
 * REST controller for candidate job application operations.
 *
 * Allows authenticated candidates to apply for jobs
 * and view their own application history.
 */
@RestController
@RequestMapping("/api/candidates/applications")
@CrossOrigin(origins = "http://localhost:5173")
public class JobApplicationController {

    private final JobApplicationService jobApplicationService;

    /**
     * Constructor-based dependency injection.
     */
    public JobApplicationController(
            JobApplicationService jobApplicationService) {

        this.jobApplicationService = jobApplicationService;
    }

    /**
     * Submit an application for a selected job.
     *
     * Candidate identity is obtained from the authenticated JWT.
     */
    @PostMapping("/apply")
    public ResponseEntity<CandidateApplicationResponse> applyForJob(
            Authentication authentication,
            @RequestParam Long jobId,
            @RequestParam Long resumeId) {

        CandidateApplicationResponse response =
                jobApplicationService.applyForJob(
                        authentication.getName(),
                        jobId,
                        resumeId
                );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get all applications submitted by the logged-in candidate.
     */
    @GetMapping("/my-applications")
    public ResponseEntity<List<CandidateApplicationResponse>> getMyApplications(
            Authentication authentication) {

        List<CandidateApplicationResponse> applications =
                jobApplicationService.getMyApplications(
                        authentication.getName());

        return ResponseEntity.ok(applications);
    }
}
