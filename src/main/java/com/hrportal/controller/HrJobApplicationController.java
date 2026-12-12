
package com.hrportal.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.hrportal.dto.JobApplicationResponse;
import com.hrportal.service.JobApplicationService;

@RestController
@RequestMapping("/api/hr/job-applications")
@CrossOrigin(origins = "http://localhost:5173")
public class HrJobApplicationController {

    private final JobApplicationService jobApplicationService;

    public HrJobApplicationController(
            JobApplicationService jobApplicationService) {
        this.jobApplicationService = jobApplicationService;
    }

    // Get HR applications with optional filters
    @GetMapping
    public ResponseEntity<List<JobApplicationResponse>> getApplications(
            Authentication authentication,
            @RequestParam(required = false) Long jobId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search) {

        return ResponseEntity.ok(
                jobApplicationService.searchApplicationsForHr(
                        authentication.getName(),
                        jobId,
                        status,
                        search
                )
        );
    }

    // Get paginated applications
    @GetMapping("/page")
    public ResponseEntity<Page<JobApplicationResponse>> getPaginatedApplications(
            Authentication authentication,
            @RequestParam(required = false) Long jobId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "appliedAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction) {

        return ResponseEntity.ok(
                jobApplicationService.getPaginatedApplicationsForHr(
                        authentication.getName(),
                        jobId,
                        status,
                        search,
                        page,
                        size,
                        sortBy,
                        direction
                )
        );
    }

    // Get details of a single application
    @GetMapping("/{applicationId:[0-9]+}")
    public ResponseEntity<JobApplicationResponse> getApplicationDetails(
            Authentication authentication,
            @PathVariable Long applicationId) {

        return ResponseEntity.ok(
                jobApplicationService.getApplicationDetailsForHr(
                        applicationId,
                        authentication.getName()
                )
        );
    }

    // Update application status
    @PatchMapping("/{applicationId:[0-9]+}/status")
    public ResponseEntity<JobApplicationResponse> updateApplicationStatus(
            Authentication authentication,
            @PathVariable Long applicationId,
            @RequestParam String status) {

        return ResponseEntity.ok(
                jobApplicationService.updateApplicationStatus(
                        applicationId,
                        authentication.getName(),
                        status
                )
        );
    }
}
