
package com.hrportal.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hrportal.dto.AtsMatchResponse;
import com.hrportal.dto.CandidateApplicationResponse;
import com.hrportal.dto.JobApplicationResponse;
import com.hrportal.entity.Candidate;
import com.hrportal.entity.HrUser;
import com.hrportal.entity.Job;
import com.hrportal.entity.JobApplication;
import com.hrportal.entity.Resume;
import com.hrportal.repository.CandidateRepository;
import com.hrportal.repository.HrUserRepository;
import com.hrportal.repository.JobApplicationRepository;
import com.hrportal.repository.JobRepository;
import com.hrportal.repository.ResumeRepository;

/**
 * Service for managing candidate job applications.
 *
 * Handles application submission, validation, duplicate prevention,
 * ATS evaluation, candidate history and HR application management.
 */
@Service
public class JobApplicationService {

    private final JobApplicationRepository jobApplicationRepository;
    private final CandidateRepository candidateRepository;
    private final JobRepository jobRepository;
    private final ResumeRepository resumeRepository;
    private final HrUserRepository hrUserRepository;
    private final AtsMatchingService atsMatchingService;

    /**
     * Constructor-based dependency injection.
     */
    public JobApplicationService(
            JobApplicationRepository jobApplicationRepository,
            CandidateRepository candidateRepository,
            JobRepository jobRepository,
            ResumeRepository resumeRepository,
            HrUserRepository hrUserRepository,
            AtsMatchingService atsMatchingService) {

        this.jobApplicationRepository = jobApplicationRepository;
        this.candidateRepository = candidateRepository;
        this.jobRepository = jobRepository;
        this.resumeRepository = resumeRepository;
        this.hrUserRepository = hrUserRepository;
        this.atsMatchingService = atsMatchingService;
    }

    /**
     * Submit a job application for the authenticated candidate.
     */
    @Transactional
    public CandidateApplicationResponse applyForJob(
            String candidateEmail,
            Long jobId,
            Long resumeId) {

        // Validate input values.
        if (candidateEmail == null || candidateEmail.isBlank()) {
            throw new IllegalArgumentException("Candidate email is required.");
        }

        if (jobId == null || resumeId == null) {
            throw new IllegalArgumentException(
                    "Job ID and Resume ID are required.");
        }

        // Find the authenticated candidate.
        Candidate candidate = candidateRepository
                .findByEmail(candidateEmail.trim())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Candidate account not found."));

        // Check whether the candidate account is active.
        if (!"ACTIVE".equalsIgnoreCase(candidate.getAccountStatus())) {
            throw new IllegalStateException(
                    "Your candidate account is not active.");
        }

        // Find the selected job.
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Job not found."));

        // Only open jobs accept applications.
        if (!"OPEN".equalsIgnoreCase(job.getStatus())) {
            throw new IllegalStateException(
                    "This job is not accepting applications.");
        }

        // Check the application deadline.
        if (job.getApplicationDeadline() != null
                && job.getApplicationDeadline().isBefore(LocalDate.now())) {
            throw new IllegalStateException(
                    "The application deadline has passed.");
        }

        // Prevent duplicate applications.
        boolean alreadyApplied = jobApplicationRepository
                .existsByCandidateIdAndJobId(candidate.getId(), job.getId());

        if (alreadyApplied) {
            throw new IllegalStateException(
                    "You have already applied for this job.");
        }

        // Verify that the selected resume belongs to this candidate.
        Resume resume = resumeRepository
                .findByIdAndCandidateId(resumeId, candidate.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Resume not found or does not belong to you."));

        // Calculate ATS matching for the selected resume and job.
        AtsMatchResponse atsResult = atsMatchingService.calculateMatch(
                candidate.getEmail(),
                resume.getId(),
                job.getId()
        );

        // Create a new job application.
        JobApplication application = new JobApplication();
        application.setCandidate(candidate);
        application.setJob(job);
        application.setResume(resume);

        // Store ATS information for HR review only.
        application.setAtsScore(atsResult.getMatchPercentage());
        application.setMatchedSkills(
                convertSkillsToString(atsResult.getMatchedSkills()));
        application.setMissingSkills(
                convertSkillsToString(atsResult.getMissingSkills()));

        // Set initial application status.
        application.setApplicationStatus("APPLIED");

        // Save the application in the database.
        JobApplication savedApplication =
                jobApplicationRepository.save(application);

        // Return only candidate-visible application information.
        return mapToCandidateResponse(savedApplication);
    }

    /**
     * Fetch all applications submitted by the authenticated candidate.
     */
    @Transactional(readOnly = true)
    public List<CandidateApplicationResponse> getMyApplications(
            String candidateEmail) {

        // Validate candidate email.
        if (candidateEmail == null || candidateEmail.isBlank()) {
            throw new IllegalArgumentException(
                    "Candidate email is required.");
        }

        // Find the authenticated candidate.
        Candidate candidate = candidateRepository
                .findByEmail(candidateEmail.trim())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Candidate account not found."));

        // Fetch applications belonging only to this candidate.
        List<JobApplication> applications =
                jobApplicationRepository
                        .findByCandidateIdOrderByAppliedAtDesc(
                                candidate.getId());

        // Convert entities into candidate-safe response DTOs.
        return applications.stream()
                .map(this::mapToCandidateResponse)
                .collect(Collectors.toList());
    }

    /**
     * Fetch all applications only for jobs posted by the authenticated HR.
     */
    @Transactional(readOnly = true)
    public List<JobApplicationResponse> getApplicationsForHr(
            String hrEmail) {

        // Validate HR email.
        if (hrEmail == null || hrEmail.isBlank()) {
            throw new IllegalArgumentException(
                    "Authenticated HR email is required.");
        }

        // Find the authenticated HR account.
        HrUser hrUser = hrUserRepository.findByEmail(hrEmail.trim());

        if (hrUser == null) {
            throw new IllegalArgumentException(
                    "HR account not found.");
        }

        // Fetch applications only for jobs owned by this HR.
        List<JobApplication> applications =
                jobApplicationRepository
                        .findByJob_HrUser_IdOrderByAppliedAtDesc(
                                hrUser.getId());

        // Convert application entities into HR response DTOs.
        return applications.stream()
                .map(this::mapToHrResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * Fetch a single application belonging to the authenticated HR.
     *
     * Verifies HR ownership before returning application details.
     */
    @Transactional(readOnly = true)
    public JobApplicationResponse getApplicationDetailsForHr(
            Long applicationId,
            String hrEmail) {

        // Validate application ID.
        if (applicationId == null || applicationId <= 0) {
            throw new IllegalArgumentException(
                    "Valid application ID is required.");
        }

        // Validate authenticated HR email.
        if (hrEmail == null || hrEmail.isBlank()) {
            throw new IllegalArgumentException(
                    "Authenticated HR email is required.");
        }

        // Find the authenticated HR account.
        HrUser hrUser = hrUserRepository.findByEmail(hrEmail.trim());

        if (hrUser == null) {
            throw new IllegalArgumentException(
                    "HR account not found.");
        }

        // Find the requested application.
        JobApplication application = jobApplicationRepository
                .findById(applicationId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Job application not found."));

        // Verify that the application belongs to this HR's job.
        Job job = application.getJob();

        if (job.getHrUser() == null
                || !job.getHrUser().getId().equals(hrUser.getId())) {
            throw new IllegalStateException(
                    "You are not authorized to view this application.");
        }

        // Return complete HR application details.
        return mapToHrResponse(application);
    }

    /**
     * Search and filter applications belonging to the authenticated HR.
     *
     * Supports optional job ID, application status and search keyword.
     */
    @Transactional(readOnly = true)
    public List<JobApplicationResponse> searchApplicationsForHr(
            String hrEmail,
            Long jobId,
            String status,
            String searchTerm) {

        // Validate authenticated HR email.
        if (hrEmail == null || hrEmail.isBlank()) {
            throw new IllegalArgumentException(
                    "Authenticated HR email is required.");
        }

        // Validate job ID if provided.
        if (jobId != null && jobId <= 0) {
            throw new IllegalArgumentException(
                    "Job ID must be greater than zero.");
        }

        // Find the authenticated HR account.
        HrUser hrUser = hrUserRepository.findByEmail(hrEmail.trim());

        if (hrUser == null) {
            throw new IllegalArgumentException(
                    "HR account not found.");
        }

        // Normalize optional status.
        String normalizedStatus = "";

        if (status != null && !status.isBlank()) {
            normalizedStatus = status.trim().toUpperCase(Locale.ROOT);

            Set<String> allowedStatuses = Set.of(
                    "APPLIED",
                    "SHORTLISTED",
                    "INTERVIEW",
                    "SELECTED",
                    "REJECTED"
            );

            if (!allowedStatuses.contains(normalizedStatus)) {
                throw new IllegalArgumentException(
                        "Invalid application status.");
            }
        }

        // Normalize optional search keyword.
        String normalizedSearchTerm =
                (searchTerm == null) ? "" : searchTerm.trim();

        // Use zero when no job ID filter is provided.
        Long effectiveJobId = (jobId == null) ? 0L : jobId;

        // Fetch matching applications belonging only to this HR.
        List<JobApplication> applications =
                jobApplicationRepository.searchHrApplications(
                        hrUser.getId(),
                        effectiveJobId,
                        normalizedStatus,
                        normalizedSearchTerm
                );

        // Convert matching entities into HR response DTOs.
        return applications.stream()
                .map(this::mapToHrResponse)
                .collect(Collectors.toList());
    }

    /**
     * Fetch HR applications with pagination, filtering and sorting.
     *
     * Page numbers start from zero.
     */
    @Transactional(readOnly = true)
    public Page<JobApplicationResponse> getPaginatedApplicationsForHr(
            String hrEmail,
            Long jobId,
            String status,
            String searchTerm,
            int page,
            int size,
            String sortBy,
            String direction) {

        // Validate authenticated HR email.
        if (hrEmail == null || hrEmail.isBlank()) {
            throw new IllegalArgumentException(
                    "Authenticated HR email is required.");
        }

        // Validate page number.
        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative.");
        }

        // Validate page size.
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100.");
        }

        // Validate job ID if provided.
        if (jobId != null && jobId <= 0) {
            throw new IllegalArgumentException(
                    "Job ID must be greater than zero.");
        }

        // Find the authenticated HR account.
        HrUser hrUser = hrUserRepository.findByEmail(hrEmail.trim());

        if (hrUser == null) {
            throw new IllegalArgumentException(
                    "HR account not found.");
        }

        // Normalize and validate optional application status.
        String normalizedStatus = "";

        if (status != null && !status.isBlank()) {
            normalizedStatus = status.trim().toUpperCase(Locale.ROOT);

            Set<String> allowedStatuses = Set.of(
                    "APPLIED",
                    "SHORTLISTED",
                    "INTERVIEW",
                    "SELECTED",
                    "REJECTED"
            );

            if (!allowedStatuses.contains(normalizedStatus)) {
                throw new IllegalArgumentException(
                        "Invalid application status.");
            }
        }

        // Normalize optional search keyword.
        String normalizedSearchTerm =
                (searchTerm == null) ? "" : searchTerm.trim();

        // Use zero when no job ID filter is provided.
        Long effectiveJobId = (jobId == null) ? 0L : jobId;

        // Allow sorting only by supported application fields.
        Set<String> allowedSortFields = Set.of(
                "appliedAt",
                "atsScore",
                "applicationStatus"
        );

        String normalizedSortBy =
                (sortBy == null || sortBy.isBlank())
                        ? "appliedAt"
                        : sortBy.trim();

        if (!allowedSortFields.contains(normalizedSortBy)) {
            throw new IllegalArgumentException(
                    "Invalid sort field. Allowed fields: appliedAt, atsScore, applicationStatus.");
        }

        // Validate sorting direction.
        Sort.Direction sortDirection;

        try {
            sortDirection = Sort.Direction.fromString(
                    direction == null || direction.isBlank()
                            ? "DESC"
                            : direction.trim());
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "Invalid sort direction. Use ASC or DESC.");
        }

        // Create pageable request with sorting.
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, normalizedSortBy)
        );

        // Fetch filtered applications belonging only to this HR.
        Page<JobApplication> applications =
                jobApplicationRepository.searchHrApplicationsPaginated(
                        hrUser.getId(),
                        effectiveJobId,
                        normalizedStatus,
                        normalizedSearchTerm,
                        pageable
                );

        // Convert each application entity into an HR response DTO.
        return applications.map(this::mapToHrResponse);
    }

    /**
     * Update the status of an application belonging to the authenticated HR.
     *
     * Allowed transitions:
     * APPLIED -> SHORTLISTED / REJECTED
     * SHORTLISTED -> INTERVIEW / REJECTED
     * INTERVIEW -> SELECTED / REJECTED
     */
    @Transactional
    public JobApplicationResponse updateApplicationStatus(
            Long applicationId,
            String hrEmail,
            String newStatus) {

        // Validate input values.
        if (applicationId == null) {
            throw new IllegalArgumentException(
                    "Application ID is required.");
        }

        if (hrEmail == null || hrEmail.isBlank()) {
            throw new IllegalArgumentException(
                    "Authenticated HR email is required.");
        }

        if (newStatus == null || newStatus.isBlank()) {
            throw new IllegalArgumentException(
                    "New application status is required.");
        }

        // Normalize the requested status.
        String normalizedStatus =
                newStatus.trim().toUpperCase(Locale.ROOT);

        // Allow only supported HR application statuses.
        Set<String> allowedStatuses = Set.of(
                "SHORTLISTED",
                "INTERVIEW",
                "SELECTED",
                "REJECTED"
        );

        if (!allowedStatuses.contains(normalizedStatus)) {
            throw new IllegalArgumentException(
                    "Invalid status. Allowed statuses: SHORTLISTED, "
                    + "INTERVIEW, SELECTED, REJECTED.");
        }

        // Find the authenticated HR account.
        HrUser hrUser = hrUserRepository.findByEmail(hrEmail.trim());

        if (hrUser == null) {
            throw new IllegalArgumentException(
                    "HR account not found.");
        }

        // Find the application.
        JobApplication application = jobApplicationRepository
                .findById(applicationId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Job application not found."));

        // Verify that this application belongs to the HR's own job.
        Job job = application.getJob();

        if (job.getHrUser() == null
                || !job.getHrUser().getId().equals(hrUser.getId())) {
            throw new IllegalStateException(
                    "You are not authorized to update this application.");
        }

        // Get the current application status.
        String currentStatus = application.getApplicationStatus();

        // Validate the status transition.
        boolean validTransition = switch (currentStatus) {
            case "APPLIED" ->
                    normalizedStatus.equals("SHORTLISTED")
                    || normalizedStatus.equals("REJECTED");

            case "SHORTLISTED" ->
                    normalizedStatus.equals("INTERVIEW")
                    || normalizedStatus.equals("REJECTED");

            case "INTERVIEW" ->
                    normalizedStatus.equals("SELECTED")
                    || normalizedStatus.equals("REJECTED");

            default -> false;
        };

        if (!validTransition) {
            throw new IllegalStateException(
                    "Cannot change application status from "
                    + currentStatus + " to " + normalizedStatus + ".");
        }

        // Update and save the application status.
        application.setApplicationStatus(normalizedStatus);

        JobApplication updatedApplication =
                jobApplicationRepository.save(application);

        // Return the updated HR application details.
        return mapToHrResponse(updatedApplication);
    }

    /**
     * Convert JobApplication entity into HR response DTO.
     *
     * Includes candidate details, job details, resume information
     * and ATS evaluation.
     */
    private JobApplicationResponse mapToHrResponse(
            JobApplication application) {

        JobApplicationResponse response =
                new JobApplicationResponse();

        Candidate candidate = application.getCandidate();
        Job job = application.getJob();
        Resume resume = application.getResume();

        response.setId(application.getId());
        response.setCandidateId(candidate.getId());
        response.setCandidateName(candidate.getFullName());
        response.setCandidateEmail(candidate.getEmail());
        response.setCandidatePhone(candidate.getPhone());

        response.setJobId(job.getId());
        response.setJobTitle(job.getJobTitle());

        response.setResumeId(resume.getId());
        response.setResumeFileName(resume.getOriginalFileName());

        response.setApplicationStatus(
                application.getApplicationStatus());

        response.setAtsScore(application.getAtsScore());
        response.setMatchedSkills(application.getMatchedSkills());
        response.setMissingSkills(application.getMissingSkills());
        response.setAppliedAt(application.getAppliedAt());

        return response;
    }

    /**
     * Convert JobApplication entity into candidate-safe DTO.
     *
     * ATS score and skill evaluation are intentionally excluded.
     */
    private CandidateApplicationResponse mapToCandidateResponse(
            JobApplication application) {

        CandidateApplicationResponse response =
                new CandidateApplicationResponse();

        Job job = application.getJob();

        response.setApplicationId(application.getId());
        response.setJobId(job.getId());
        response.setJobTitle(job.getJobTitle());
        response.setDepartment(job.getDepartment());
        response.setLocation(job.getLocation());
        response.setEmploymentType(job.getEmploymentType());

        response.setApplicationStatus(
                application.getApplicationStatus());

        response.setAppliedAt(application.getAppliedAt());

        return response;
    }

    /**
     * Convert the skill list into a readable database string.
     */
    private String convertSkillsToString(List<String> skills) {

        if (skills == null || skills.isEmpty()) {
            return "";
        }

        return skills.stream()
                .filter(skill -> skill != null && !skill.isBlank())
                .collect(Collectors.joining(", "));
    }
}
