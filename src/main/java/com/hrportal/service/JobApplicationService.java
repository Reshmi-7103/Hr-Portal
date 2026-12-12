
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

@Service
public class JobApplicationService {

    private final JobApplicationRepository jobApplicationRepository;
    private final CandidateRepository candidateRepository;
    private final JobRepository jobRepository;
    private final ResumeRepository resumeRepository;
    private final HrUserRepository hrUserRepository;
    private final AtsMatchingService atsMatchingService;
    private final ApplicationEmailService applicationEmailService;

    public JobApplicationService(
            JobApplicationRepository jobApplicationRepository,
            CandidateRepository candidateRepository,
            JobRepository jobRepository,
            ResumeRepository resumeRepository,
            HrUserRepository hrUserRepository,
            AtsMatchingService atsMatchingService,
            ApplicationEmailService applicationEmailService) {

        this.jobApplicationRepository = jobApplicationRepository;
        this.candidateRepository = candidateRepository;
        this.jobRepository = jobRepository;
        this.resumeRepository = resumeRepository;
        this.hrUserRepository = hrUserRepository;
        this.atsMatchingService = atsMatchingService;
        this.applicationEmailService = applicationEmailService;
    }

    // Candidate applies for a job
    @Transactional
    public CandidateApplicationResponse applyForJob(
            String candidateEmail,
            Long jobId,
            Long resumeId) {

        if (candidateEmail == null || candidateEmail.isBlank()) {
            throw new IllegalArgumentException("Candidate email is required.");
        }

        if (jobId == null || resumeId == null) {
            throw new IllegalArgumentException(
                    "Job ID and Resume ID are required.");
        }

        Candidate candidate = candidateRepository
                .findByEmail(candidateEmail.trim())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Candidate account not found."));

        if (!"ACTIVE".equalsIgnoreCase(candidate.getAccountStatus())) {
            throw new IllegalStateException(
                    "Your candidate account is not active.");
        }

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Job not found."));

        if (!"OPEN".equalsIgnoreCase(job.getStatus())) {
            throw new IllegalStateException(
                    "This job is not accepting applications.");
        }

        if (job.getApplicationDeadline() != null
                && job.getApplicationDeadline().isBefore(LocalDate.now())) {
            throw new IllegalStateException(
                    "The application deadline has passed.");
        }

        boolean alreadyApplied = jobApplicationRepository
                .existsByCandidateIdAndJobId(candidate.getId(), job.getId());

        if (alreadyApplied) {
            throw new IllegalStateException(
                    "You have already applied for this job.");
        }

        Resume resume = resumeRepository
                .findByIdAndCandidateId(resumeId, candidate.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Resume not found or does not belong to you."));

        AtsMatchResponse atsResult = atsMatchingService.calculateMatch(
                candidate.getEmail(),
                resume.getId(),
                job.getId()
        );

        JobApplication application = new JobApplication();
        application.setCandidate(candidate);
        application.setJob(job);
        application.setResume(resume);

        application.setAtsScore(atsResult.getMatchPercentage());
        application.setMatchedSkills(
                convertSkillsToString(atsResult.getMatchedSkills()));
        application.setMissingSkills(
                convertSkillsToString(atsResult.getMissingSkills()));

        application.setApplicationStatus("APPLIED");

        JobApplication savedApplication =
                jobApplicationRepository.save(application);

        // Send confirmation email to candidate
        applicationEmailService.sendApplicationConfirmation(
                candidate, job);

        return mapToCandidateResponse(savedApplication);
    }

    // Candidate application history
    @Transactional(readOnly = true)
    public List<CandidateApplicationResponse> getMyApplications(
            String candidateEmail) {

        if (candidateEmail == null || candidateEmail.isBlank()) {
            throw new IllegalArgumentException(
                    "Candidate email is required.");
        }

        Candidate candidate = candidateRepository
                .findByEmail(candidateEmail.trim())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Candidate account not found."));

        List<JobApplication> applications =
                jobApplicationRepository
                        .findByCandidateIdOrderByAppliedAtDesc(
                                candidate.getId());

        return applications.stream()
                .map(this::mapToCandidateResponse)
                .collect(Collectors.toList());
    }

    // Get applications belonging to logged-in HR
    @Transactional(readOnly = true)
    public List<JobApplicationResponse> getApplicationsForHr(
            String hrEmail) {

        if (hrEmail == null || hrEmail.isBlank()) {
            throw new IllegalArgumentException(
                    "Authenticated HR email is required.");
        }

        HrUser hrUser = hrUserRepository.findByEmail(hrEmail.trim());

        if (hrUser == null) {
            throw new IllegalArgumentException("HR account not found.");
        }

        List<JobApplication> applications =
                jobApplicationRepository
                        .findByJob_HrUser_IdOrderByAppliedAtDesc(
                                hrUser.getId());

        return applications.stream()
                .map(this::mapToHrResponse)
                .collect(Collectors.toList());
    }

    // Get one application after verifying HR ownership
    @Transactional(readOnly = true)
    public JobApplicationResponse getApplicationDetailsForHr(
            Long applicationId,
            String hrEmail) {

        if (applicationId == null || applicationId <= 0) {
            throw new IllegalArgumentException(
                    "Valid application ID is required.");
        }

        if (hrEmail == null || hrEmail.isBlank()) {
            throw new IllegalArgumentException(
                    "Authenticated HR email is required.");
        }

        HrUser hrUser = hrUserRepository.findByEmail(hrEmail.trim());

        if (hrUser == null) {
            throw new IllegalArgumentException("HR account not found.");
        }

        JobApplication application = jobApplicationRepository
                .findById(applicationId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Job application not found."));

        Job job = application.getJob();

        if (job.getHrUser() == null
                || !job.getHrUser().getId().equals(hrUser.getId())) {
            throw new IllegalStateException(
                    "You are not authorized to view this application.");
        }

        return mapToHrResponse(application);
    }

    // Search and filter HR applications
    @Transactional(readOnly = true)
    public List<JobApplicationResponse> searchApplicationsForHr(
            String hrEmail,
            Long jobId,
            String status,
            String searchTerm) {

        if (hrEmail == null || hrEmail.isBlank()) {
            throw new IllegalArgumentException(
                    "Authenticated HR email is required.");
        }

        if (jobId != null && jobId <= 0) {
            throw new IllegalArgumentException(
                    "Job ID must be greater than zero.");
        }

        HrUser hrUser = hrUserRepository.findByEmail(hrEmail.trim());

        if (hrUser == null) {
            throw new IllegalArgumentException("HR account not found.");
        }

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

        String normalizedSearchTerm =
                (searchTerm == null) ? "" : searchTerm.trim();

        Long effectiveJobId = (jobId == null) ? 0L : jobId;

        List<JobApplication> applications =
                jobApplicationRepository.searchHrApplications(
                        hrUser.getId(),
                        effectiveJobId,
                        normalizedStatus,
                        normalizedSearchTerm
                );

        return applications.stream()
                .map(this::mapToHrResponse)
                .collect(Collectors.toList());
    }

    // Paginated HR applications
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

        if (hrEmail == null || hrEmail.isBlank()) {
            throw new IllegalArgumentException(
                    "Authenticated HR email is required.");
        }

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative.");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100.");
        }

        if (jobId != null && jobId <= 0) {
            throw new IllegalArgumentException(
                    "Job ID must be greater than zero.");
        }

        HrUser hrUser = hrUserRepository.findByEmail(hrEmail.trim());

        if (hrUser == null) {
            throw new IllegalArgumentException("HR account not found.");
        }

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

        String normalizedSearchTerm =
                (searchTerm == null) ? "" : searchTerm.trim();

        Long effectiveJobId = (jobId == null) ? 0L : jobId;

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

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, normalizedSortBy)
        );

        Page<JobApplication> applications =
                jobApplicationRepository.searchHrApplicationsPaginated(
                        hrUser.getId(),
                        effectiveJobId,
                        normalizedStatus,
                        normalizedSearchTerm,
                        pageable
                );

        return applications.map(this::mapToHrResponse);
    }

    // HR updates application status
    @Transactional
    public JobApplicationResponse updateApplicationStatus(
            Long applicationId,
            String hrEmail,
            String newStatus) {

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

        String normalizedStatus =
                newStatus.trim().toUpperCase(Locale.ROOT);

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

        HrUser hrUser = hrUserRepository.findByEmail(hrEmail.trim());

        if (hrUser == null) {
            throw new IllegalArgumentException("HR account not found.");
        }

        JobApplication application = jobApplicationRepository
                .findById(applicationId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Job application not found."));

        Job job = application.getJob();

        if (job.getHrUser() == null
                || !job.getHrUser().getId().equals(hrUser.getId())) {
            throw new IllegalStateException(
                    "You are not authorized to update this application.");
        }

        String currentStatus = application.getApplicationStatus();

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

        application.setApplicationStatus(normalizedStatus);

        JobApplication updatedApplication =
                jobApplicationRepository.save(application);

        // Notify candidate about the updated status
        applicationEmailService.sendApplicationStatusUpdate(
                application.getCandidate(),
                job,
                normalizedStatus
        );

        return mapToHrResponse(updatedApplication);
    }

    // Convert application entity into HR response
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

    // Convert application entity into candidate response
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

    // Convert skills into a readable string
    private String convertSkillsToString(List<String> skills) {

        if (skills == null || skills.isEmpty()) {
            return "";
        }

        return skills.stream()
                .filter(skill -> skill != null && !skill.isBlank())
                .collect(Collectors.joining(", "));
    }
}
