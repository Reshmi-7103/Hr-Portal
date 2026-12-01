
package com.hrportal.service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hrportal.dto.AtsMatchResponse;
import com.hrportal.entity.Job;
import com.hrportal.repository.JobRepository;

/**
 * Service responsible for matching candidate resume skills
 * with the technical skills required for a selected job.
 */
@Service
public class AtsMatchingService {

    private final ResumeTextExtractionService resumeTextExtractionService;
    private final ResumeSkillExtractionService resumeSkillExtractionService;
    private final JobRepository jobRepository;

    // Constructor injection for required services and repository.
    public AtsMatchingService(
            ResumeTextExtractionService resumeTextExtractionService,
            ResumeSkillExtractionService resumeSkillExtractionService,
            JobRepository jobRepository) {

        this.resumeTextExtractionService = resumeTextExtractionService;
        this.resumeSkillExtractionService = resumeSkillExtractionService;
        this.jobRepository = jobRepository;
    }

    /**
     * Compares the authenticated candidate's resume skills
     * with the required skills of the selected job.
     */
    @Transactional(readOnly = true)
    public AtsMatchResponse calculateMatch(
            String candidateEmail,
            Long resumeId,
            Long jobId) {

        // Validate input values.
        if (candidateEmail == null || candidateEmail.isBlank()) {
            throw new IllegalArgumentException(
                    "Candidate email is required.");
        }

        if (resumeId == null) {
            throw new IllegalArgumentException(
                    "Resume ID is required.");
        }

        if (jobId == null) {
            throw new IllegalArgumentException(
                    "Job ID is required.");
        }

        // Fetch the selected job.
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Job not found."));

        // Extract text only from the authenticated candidate's resume.
        String resumeText = resumeTextExtractionService
                .extractResumeText(candidateEmail, resumeId);

        // Identify technical skills from the extracted resume text.
        List<String> candidateSkills =
                resumeSkillExtractionService.extractSkills(resumeText);

        // Get skills required by HR for the selected job.
        List<String> requiredSkills = job.getRequiredSkills();

        if (requiredSkills == null) {
            requiredSkills = new ArrayList<>();
        }

        // Normalize candidate skills for case-insensitive comparison.
        Set<String> normalizedCandidateSkills = candidateSkills.stream()
                .filter(skill -> skill != null && !skill.isBlank())
                .map(this::normalizeSkill)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        // Store matched and missing skills separately.
        List<String> matchedSkills = new ArrayList<>();
        List<String> missingSkills = new ArrayList<>();

        // Avoid counting duplicate required skills more than once.
        Set<String> processedRequiredSkills = new LinkedHashSet<>();

        for (String requiredSkill : requiredSkills) {

            if (requiredSkill == null || requiredSkill.isBlank()) {
                continue;
            }

            String normalizedRequiredSkill =
                    normalizeSkill(requiredSkill);

            if (!processedRequiredSkills.add(normalizedRequiredSkill)) {
                continue;
            }

            if (normalizedCandidateSkills.contains(normalizedRequiredSkill)) {
                matchedSkills.add(requiredSkill.trim());
            } else {
                missingSkills.add(requiredSkill.trim());
            }
        }

        // Calculate ATS match percentage.
        int totalRequiredSkills = matchedSkills.size() + missingSkills.size();
        int totalMatchedSkills = matchedSkills.size();

        double matchPercentage = 0.0;

        if (totalRequiredSkills > 0) {
            matchPercentage = Math.round(
                    (totalMatchedSkills * 10000.0) / totalRequiredSkills
            ) / 100.0;
        }

        // Return the complete ATS matching result.
        return new AtsMatchResponse(
                resumeId,
                job.getId(),
                job.getJobTitle(),
                matchedSkills,
                missingSkills,
                totalRequiredSkills,
                totalMatchedSkills,
                matchPercentage
        );
    }

    /**
     * Converts a skill into a consistent format
     * for case-insensitive comparison.
     */
    private String normalizeSkill(String skill) {
        return skill.trim().toLowerCase(Locale.ROOT);
    }
}
