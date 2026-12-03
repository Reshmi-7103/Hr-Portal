
package com.hrportal.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hrportal.dto.InterviewRequest;
import com.hrportal.dto.InterviewResponse;
import com.hrportal.service.InterviewService;

/**
 * REST controller for managing candidate interviews.
 * Provides HR and Candidate interview APIs.
 */
@RestController
@RequestMapping("/api/interviews")
@CrossOrigin(origins = "http://localhost:5173")
public class InterviewController {

    private final InterviewService interviewService;

    // Constructor injection.
    public InterviewController(InterviewService interviewService) {
        this.interviewService = interviewService;
    }

    /**
     * Schedule an interview for a candidate.
     * Accessible only to HR.
     */
    @PostMapping("/schedule")
    public ResponseEntity<InterviewResponse> scheduleInterview(
            @RequestBody InterviewRequest request,
            Authentication authentication) {

        String hrEmail = authentication.getName();

        InterviewResponse response =
                interviewService.scheduleInterview(hrEmail, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get all interviews scheduled by the authenticated HR.
     */
    @GetMapping("/hr")
    public ResponseEntity<List<InterviewResponse>> getHrInterviews(
            Authentication authentication) {

        String hrEmail = authentication.getName();

        List<InterviewResponse> interviews =
                interviewService.getHrInterviews(hrEmail);

        return ResponseEntity.ok(interviews);
    }

    /**
     * Get all interviews belonging to the authenticated candidate.
     */
    @GetMapping("/candidate")
    public ResponseEntity<List<InterviewResponse>> getCandidateInterviews(
            Authentication authentication) {

        String candidateEmail = authentication.getName();

        List<InterviewResponse> interviews =
                interviewService.getCandidateInterviews(candidateEmail);

        return ResponseEntity.ok(interviews);
    }

    /**
     * Reschedule an existing interview.
     * Accessible only to the HR who owns the associated job.
     */
    @PatchMapping("/{interviewId}/reschedule")
    public ResponseEntity<InterviewResponse> rescheduleInterview(
            @PathVariable Long interviewId,
            @RequestBody InterviewRequest request,
            Authentication authentication) {

        String hrEmail = authentication.getName();

        InterviewResponse response =
                interviewService.rescheduleInterview(
                        interviewId, hrEmail, request);

        return ResponseEntity.ok(response);
    }

    /**
     * Cancel a scheduled interview.
     * Accessible only to the HR who owns the associated job.
     */
    @PatchMapping("/{interviewId}/cancel")
    public ResponseEntity<InterviewResponse> cancelInterview(
            @PathVariable Long interviewId,
            Authentication authentication) {

        String hrEmail = authentication.getName();

        InterviewResponse response =
                interviewService.cancelInterview(interviewId, hrEmail);

        return ResponseEntity.ok(response);
    }

    /**
     * Complete an interview and submit HR feedback.
     */
    @PatchMapping("/{interviewId}/complete")
    public ResponseEntity<InterviewResponse> completeInterview(
            @PathVariable Long interviewId,
            @RequestParam String feedback,
            Authentication authentication) {

        String hrEmail = authentication.getName();

        InterviewResponse response =
                interviewService.completeInterview(
                        interviewId, hrEmail, feedback);

        return ResponseEntity.ok(response);
    }
}
