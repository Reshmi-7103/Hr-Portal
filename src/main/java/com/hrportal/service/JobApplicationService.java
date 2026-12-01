
package com.hrportal.service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hrportal.dto.AtsMatchResponse;
import com.hrportal.dto.CandidateApplicationResponse;
import com.hrportal.entity.Candidate;
import com.hrportal.entity.Job;
import com.hrportal.entity.JobApplication;
import com.hrportal.entity.Resume;
import com.hrportal.repository.CandidateRepository;
import com.hrportal.repository.JobApplicationRepository;
import com.hrportal.repository.JobRepository;
import com.hrportal.repository.ResumeRepository;

/**
 * Service for managing candidate job applications.
 *
 * Handles application submission, validation, duplicate prevention,
 * ATS evaluation and candidate application history.
 */
@Service
public class JobApplicationService {

    private final JobApplicationRepository jobApplicationRepository;
    private final CandidateRepository candidateRepository;
    private final JobRepository jobRepository;
    private final ResumeRepository resumeRepository;
    private final AtsMatchingService atsMatchingService;

    /**
     * Constructor-based dependency injection.
     */
    public JobApplicationService(
            JobApplicationRepository jobApplicationRepository,
            CandidateRepository candidateRepository,
            JobRepository jobRepository,
            ResumeRepository resumeRepository,
            AtsMatchingService atsMatchingService) {

        this.jobApplicationRepository = jobApplicationRepository;
        this.candidateRepository = candidateRepository;
        this.jobRepository = jobRepository;
        this.resumeRepository = resumeRepository;
        this.atsMatchingService = atsMatchingService;
    }

    /**
     * Submit a job application for the authenticated candidate.
     *
     * @param candidateEmail authenticated candidate email
     * @param jobId selected job ID
     * @param resumeId selected resume ID
     * @return candidate-safe application response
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
     *
     * @param candidateEmail authenticated candidate email
     * @return candidate's applications, newest first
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
