
package com.hrportal.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hrportal.dto.JobApplicationResponse;
import com.hrportal.service.JobApplicationService;

/**
 * REST controller for HR application management.
 *
 * HR users can view, search, filter, paginate, sort and update
 * applications received for their own job postings.
 */
@RestController
@RequestMapping("/api/hr/applications")
@CrossOrigin(origins = "http://localhost:5173")
public class HrApplicationController {

    private final JobApplicationService jobApplicationService;

    /**
     * Constructor-based dependency injection.
     */
    public HrApplicationController(
            JobApplicationService jobApplicationService) {

        this.jobApplicationService = jobApplicationService;
    }

    /**
     * Get all applications belonging to the authenticated HR.
     */
    @GetMapping
    public ResponseEntity<List<JobApplicationResponse>> getMyJobApplications(
            Authentication authentication) {

        String hrEmail = authentication.getName();

        List<JobApplicationResponse> applications =
                jobApplicationService.getApplicationsForHr(hrEmail);

        return ResponseEntity.ok(applications);
    }

    /**
     * Get complete details of a single application.
     * Only the HR who posted the associated job can access it.
     */
    @GetMapping("/{applicationId}")
    public ResponseEntity<JobApplicationResponse> getApplicationDetails(
            @PathVariable Long applicationId,
            Authentication authentication) {

        String hrEmail = authentication.getName();

        JobApplicationResponse application =
                jobApplicationService.getApplicationDetailsForHr(
                        applicationId,
                        hrEmail);

        return ResponseEntity.ok(application);
    }

    /**
     * Search and filter applications belonging to the authenticated HR.
     */
    @GetMapping("/search")
    public ResponseEntity<List<JobApplicationResponse>> searchApplications(
            @RequestParam(required = false) Long jobId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String searchTerm,
            Authentication authentication) {

        String hrEmail = authentication.getName();

        List<JobApplicationResponse> applications =
                jobApplicationService.searchApplicationsForHr(
                        hrEmail,
                        jobId,
                        status,
                        searchTerm);

        return ResponseEntity.ok(applications);
    }

    /**
     * Get paginated and sorted applications belonging to the authenticated HR.
     *
     * Supports optional job ID, status and keyword filters.
     */
    @GetMapping("/paginated")
    public ResponseEntity<Page<JobApplicationResponse>> getPaginatedApplications(
            @RequestParam(required = false) Long jobId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String searchTerm,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "appliedAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction,
            Authentication authentication) {

        String hrEmail = authentication.getName();

        Page<JobApplicationResponse> applications =
                jobApplicationService.getPaginatedApplicationsForHr(
                        hrEmail,
                        jobId,
                        status,
                        searchTerm,
                        page,
                        size,
                        sortBy,
                        direction);

        return ResponseEntity.ok(applications);
    }

    /**
     * Update the status of an application belonging to the authenticated HR.
     */
    @PatchMapping("/{applicationId}/status")
    public ResponseEntity<JobApplicationResponse> updateApplicationStatus(
            @PathVariable Long applicationId,
            @RequestParam String status,
            Authentication authentication) {

        String hrEmail = authentication.getName();

        JobApplicationResponse updatedApplication =
                jobApplicationService.updateApplicationStatus(
                        applicationId,
                        hrEmail,
                        status);

        return ResponseEntity.ok(updatedApplication);
    }
}
