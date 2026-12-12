
package com.hrportal.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hrportal.dto.JobRequest;
import com.hrportal.dto.JobResponse;
import com.hrportal.entity.HrUser;
import com.hrportal.entity.Job;
import com.hrportal.repository.HrUserRepository;
import com.hrportal.repository.JobRepository;

/**
 * Service for managing job postings.
 *
 * Handles job creation, updates, closure, validation,
 * searching, filtering, pagination and HR ownership.
 */
@Service
public class JobService {

    private final JobRepository jobRepository;
    private final HrUserRepository hrUserRepository;

    /**
     * Constructor-based dependency injection.
     */
    public JobService(
            JobRepository jobRepository,
            HrUserRepository hrUserRepository) {

        this.jobRepository = jobRepository;
        this.hrUserRepository = hrUserRepository;
    }

    /**
     * CREATE JOB
     *
     * Saves the authenticated HR user as the job owner.
     */
    @Transactional
    public JobResponse createJob(String hrEmail, JobRequest request) {

        validateRequest(request);

        // Identify the HR user creating the job.
        HrUser hrUser = getHrUserByEmail(hrEmail);

        Job job = new Job();

        job.setJobTitle(request.getJobTitle().trim());
        job.setDepartment(request.getDepartment());
        job.setDescription(request.getDescription());
        job.setLocation(request.getLocation());
        job.setMinSalary(request.getMinSalary());
        job.setMaxSalary(request.getMaxSalary());
        job.setEmploymentType(request.getEmploymentType());
        job.setVacancies(request.getVacancies());
        job.setApplicationDeadline(request.getApplicationDeadline());
        job.setExperienceRequired(request.getExperienceRequired());

        // Save the HR owner of this job.
        job.setHrUser(hrUser);

        // Save the technical skills required for this job.
        job.setRequiredSkills(cleanSkills(request.getRequiredSkills()));

        job.setStatus("OPEN");

        Job savedJob = jobRepository.save(job);

        return mapToResponse(savedJob);
    }

    /**
     * GET ALL OPEN JOBS
     */
    @Transactional(readOnly = true)
    public List<JobResponse> getAllJobs() {

        return jobRepository.findByStatus("OPEN")
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    
    /**
     * GET ALL JOBS POSTED BY LOGGED-IN HR
     * Includes both OPEN and CLOSED jobs.
     */
    @Transactional(readOnly = true)
    public List<JobResponse> getMyJobs(String hrEmail) {

        return jobRepository
                .findByHrUser_EmailOrderByCreatedAtDesc(hrEmail)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * GET JOB BY ID
     */
    @Transactional(readOnly = true)
    public JobResponse getJobById(Long id) {

        Job job = jobRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Job not found."));

        return mapToResponse(job);
    }

    /**
     * UPDATE JOB
     *
     * Only the HR user who created the job can update it.
     */
    @Transactional
    public JobResponse updateJob(
            Long id,
            String hrEmail,
            JobRequest request) {

        validateRequest(request);

        HrUser hrUser = getHrUserByEmail(hrEmail);

        Job job = jobRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Job not found."));

        validateJobOwnership(job, hrUser);

        if (!"OPEN".equals(job.getStatus())) {
            throw new IllegalArgumentException(
                    "Cannot update a closed job.");
        }

        job.setJobTitle(request.getJobTitle().trim());
        job.setDepartment(request.getDepartment());
        job.setDescription(request.getDescription());
        job.setLocation(request.getLocation());
        job.setMinSalary(request.getMinSalary());
        job.setMaxSalary(request.getMaxSalary());
        job.setEmploymentType(request.getEmploymentType());
        job.setVacancies(request.getVacancies());
        job.setApplicationDeadline(request.getApplicationDeadline());
        job.setExperienceRequired(request.getExperienceRequired());

        // Update the required skills.
        job.setRequiredSkills(cleanSkills(request.getRequiredSkills()));

        Job updatedJob = jobRepository.save(job);

        return mapToResponse(updatedJob);
    }

    /**
     * CLOSE JOB
     *
     * Only the HR user who created the job can close it.
     */
    @Transactional
    public String closeJob(Long id, String hrEmail) {

        HrUser hrUser = getHrUserByEmail(hrEmail);

        Job job = jobRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Job not found."));

        validateJobOwnership(job, hrUser);

        if (!"OPEN".equals(job.getStatus())) {
            throw new IllegalArgumentException(
                    "Job is already closed.");
        }

        job.setStatus("CLOSED");

        jobRepository.save(job);

        return "Job closed successfully.";
    }

    /**
     * SEARCH JOB BY TITLE
     */
    @Transactional(readOnly = true)
    public List<JobResponse> searchJobs(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException(
                    "Search keyword cannot be empty.");
        }

        return jobRepository
                .findByJobTitleContainingIgnoreCase(keyword.trim())
                .stream()
                .filter(job -> "OPEN".equals(job.getStatus()))
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * FILTER BY DEPARTMENT
     */
    @Transactional(readOnly = true)
    public List<JobResponse> filterByDepartment(String department) {

        if (department == null || department.isBlank()) {
            throw new IllegalArgumentException(
                    "Department cannot be empty.");
        }

        return jobRepository
                .findByDepartmentIgnoreCase(department.trim())
                .stream()
                .filter(job -> "OPEN".equals(job.getStatus()))
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * FILTER BY EMPLOYMENT TYPE
     */
    @Transactional(readOnly = true)
    public List<JobResponse> filterByEmploymentType(
            String employmentType) {

        if (employmentType == null || employmentType.isBlank()) {
            throw new IllegalArgumentException(
                    "Employment type cannot be empty.");
        }

        return jobRepository
                .findByEmploymentTypeIgnoreCase(employmentType.trim())
                .stream()
                .filter(job -> "OPEN".equals(job.getStatus()))
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * PAGINATION AND SORTING
     */
    @Transactional(readOnly = true)
    public Page<JobResponse> getJobsWithPagination(
            int page,
            int size,
            String sortBy,
            String direction) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative.");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100.");
        }

        List<String> allowedSortFields = List.of(
                "jobTitle",
                "department",
                "minSalary",
                "maxSalary",
                "applicationDeadline",
                "createdAt"
        );

        if (sortBy == null || !allowedSortFields.contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Invalid sorting field.");
        }

        if (direction == null
                || (!direction.equalsIgnoreCase("asc")
                && !direction.equalsIgnoreCase("desc"))) {

            throw new IllegalArgumentException(
                    "Sorting direction must be asc or desc.");
        }

        Sort sort = direction.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        PageRequest pageable = PageRequest.of(page, size, sort);

        return jobRepository.findByStatus("OPEN", pageable)
                .map(this::mapToResponse);
    }

    /**
     * Find an HR user using the authenticated email.
     */
    private HrUser getHrUserByEmail(String hrEmail) {

        if (hrEmail == null || hrEmail.isBlank()) {
            throw new IllegalArgumentException(
                    "Authenticated HR email is required.");
        }

        HrUser hrUser = hrUserRepository.findByEmail(hrEmail.trim());

        if (hrUser == null) {
            throw new IllegalArgumentException(
                    "HR account not found.");
        }

        return hrUser;
    }

    /**
     * Verify that the requested job belongs to the authenticated HR.
     */
    private void validateJobOwnership(Job job, HrUser hrUser) {

        if (job.getHrUser() == null
                || !job.getHrUser().getId().equals(hrUser.getId())) {

            throw new IllegalStateException(
                    "You are not authorized to manage this job.");
        }
    }

    /**
     * VALIDATION
     */
    private void validateRequest(JobRequest request) {

        if (request == null
                || request.getJobTitle() == null
                || request.getJobTitle().isBlank()
                || request.getApplicationDeadline() == null) {

            throw new IllegalArgumentException(
                    "Job title and application deadline are required.");
        }

        if (request.getApplicationDeadline().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Application deadline cannot be in the past.");
        }

        if (request.getMinSalary() != null
                && request.getMaxSalary() != null
                && request.getMinSalary().compareTo(
                        request.getMaxSalary()) > 0) {

            throw new IllegalArgumentException(
                    "Minimum salary cannot exceed maximum salary.");
        }

        if (request.getMinSalary() != null
                && request.getMinSalary().signum() < 0) {

            throw new IllegalArgumentException(
                    "Minimum salary cannot be negative.");
        }

        if (request.getMaxSalary() != null
                && request.getMaxSalary().signum() < 0) {

            throw new IllegalArgumentException(
                    "Maximum salary cannot be negative.");
        }

        if (request.getVacancies() != null
                && request.getVacancies() < 1) {

            throw new IllegalArgumentException(
                    "Vacancies must be at least 1.");
        }
    }

    /**
     * REMOVE BLANK AND DUPLICATE SKILLS.
     */
    private List<String> cleanSkills(List<String> skills) {

        if (skills == null || skills.isEmpty()) {
            return new ArrayList<>();
        }

        Set<String> uniqueSkills = new LinkedHashSet<>();

        for (String skill : skills) {

            if (skill != null && !skill.isBlank()) {
                uniqueSkills.add(skill.trim());
            }
        }

        return new ArrayList<>(uniqueSkills);
    }

    /**
     * ENTITY TO RESPONSE DTO
     */
    private JobResponse mapToResponse(Job job) {

        return new JobResponse(
                job.getId(),
                job.getJobTitle(),
                job.getDepartment(),
                job.getDescription(),
                job.getLocation(),
                job.getMinSalary(),
                job.getMaxSalary(),
                job.getEmploymentType(),
                job.getVacancies(),
                job.getApplicationDeadline(),
                job.getExperienceRequired(),
                job.getRequiredSkills(),
                job.getStatus(),
                job.getCreatedAt()
        );
    }
}
