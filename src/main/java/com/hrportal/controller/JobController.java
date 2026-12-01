
package com.hrportal.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.hrportal.dto.JobRequest;
import com.hrportal.dto.JobResponse;
import com.hrportal.service.JobService;

@RestController
@RequestMapping("/api/jobs")
@CrossOrigin(origins = "http://localhost:5173")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    // CREATE JOB
    @PostMapping
    public ResponseEntity<JobResponse> createJob(
            @RequestBody JobRequest request) {

        JobResponse response = jobService.createJob(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET ALL OPEN JOBS
    @GetMapping
    public ResponseEntity<List<JobResponse>> getAllJobs() {

        return ResponseEntity.ok(jobService.getAllJobs());
    }

    // GET JOB BY ID
    @GetMapping("/{id}")
    public ResponseEntity<JobResponse> getJobById(
            @PathVariable Long id) {

        return ResponseEntity.ok(jobService.getJobById(id));
    }

    // UPDATE JOB
    @PutMapping("/{id}")
    public ResponseEntity<JobResponse> updateJob(
            @PathVariable Long id,
            @RequestBody JobRequest request) {

        return ResponseEntity.ok(jobService.updateJob(id, request));
    }

    // CLOSE JOB
    @PatchMapping("/{id}/close")
    public ResponseEntity<String> closeJob(
            @PathVariable Long id) {

        return ResponseEntity.ok(jobService.closeJob(id));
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
