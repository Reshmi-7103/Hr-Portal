
package com.hrportal.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.hrportal.dto.JobRequest;
import com.hrportal.dto.JobResponse;
import com.hrportal.service.JobService;

/**
 * REST controller for managing job postings.
 * HR users can create, update and close their own jobs.
 * Public users can view and search open jobs.
 */
@RestController
@RequestMapping("/api/jobs")
@CrossOrigin(origins = "http://localhost:5173")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    // CREATE JOB - Logged-in HR
    @PostMapping
    public ResponseEntity<JobResponse> createJob(
            @RequestBody JobRequest request,
            Authentication authentication) {

        String hrEmail = authentication.getName();

        JobResponse response = jobService.createJob(hrEmail, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET ALL OPEN JOBS
    @GetMapping
    public ResponseEntity<List<JobResponse>> getAllJobs() {
        return ResponseEntity.ok(jobService.getAllJobs());
    }
    
 // HR: Get only jobs created by logged-in HR
    @GetMapping("/my-jobs")
    public ResponseEntity<List<JobResponse>> getMyJobs(
            Authentication authentication) {

        String hrEmail = authentication.getName();

        return ResponseEntity.ok(jobService.getMyJobs(hrEmail));
    }

    // Get job by ID
    @GetMapping("/{id:\\d+}")
    public ResponseEntity<JobResponse> getJobById(
            @PathVariable Long id) {

        return ResponseEntity.ok(jobService.getJobById(id));
    }

    // UPDATE JOB - Only job owner HR
    @PutMapping("/{id}")
    public ResponseEntity<JobResponse> updateJob(
            @PathVariable Long id,
            @RequestBody JobRequest request,
            Authentication authentication) {

        String hrEmail = authentication.getName();

        return ResponseEntity.ok(
                jobService.updateJob(id, hrEmail, request));
    }

    // CLOSE JOB - Only job owner HR
    @PatchMapping("/{id}/close")
    public ResponseEntity<String> closeJob(
            @PathVariable Long id,
            Authentication authentication) {

        String hrEmail = authentication.getName();

        return ResponseEntity.ok(
                jobService.closeJob(id, hrEmail));
    }

    // SEARCH JOBS
    @GetMapping("/search")
    public ResponseEntity<List<JobResponse>> searchJobs(
            @RequestParam String keyword) {

        return ResponseEntity.ok(jobService.searchJobs(keyword));
    }

    // FILTER BY DEPARTMENT
    @GetMapping("/filter/department")
    public ResponseEntity<List<JobResponse>> filterByDepartment(
            @RequestParam String department) {

        return ResponseEntity.ok(
                jobService.filterByDepartment(department));
    }

    // FILTER BY EMPLOYMENT TYPE
    @GetMapping("/filter/employment-type")
    public ResponseEntity<List<JobResponse>> filterByEmploymentType(
            @RequestParam String employmentType) {

        return ResponseEntity.ok(
                jobService.filterByEmploymentType(employmentType));
    }

    // PAGINATION AND SORTING
    @GetMapping("/page")
    public ResponseEntity<Page<JobResponse>> getJobsWithPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "jobTitle") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        return ResponseEntity.ok(
                jobService.getJobsWithPagination(
                        page, size, sortBy, direction));
    }
}
