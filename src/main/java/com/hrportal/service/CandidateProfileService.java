
package com.hrportal.service;

import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hrportal.dto.CandidateProfileResponse;
import com.hrportal.dto.CandidateProfileUpdateRequest;
import com.hrportal.entity.Candidate;
import com.hrportal.repository.CandidateRepository;

/**
 * Service responsible for viewing and updating candidate profiles.
 */
@Service
public class CandidateProfileService {

    private final CandidateRepository candidateRepository;

    public CandidateProfileService(
            CandidateRepository candidateRepository) {

        this.candidateRepository = candidateRepository;
    }

    /**
     * Retrieves the profile of the currently authenticated candidate.
     */
    @Transactional(readOnly = true)
    public CandidateProfileResponse getMyProfile(String email) {

        // Validate email
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Candidate email is required.");
        }

        // Find candidate using authenticated email
        Candidate candidate = candidateRepository
                .findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Candidate profile not found."));

        return mapToProfileResponse(candidate);
    }

    /**
     * Updates the personal and educational details of a candidate.
     */
    @Transactional
    public CandidateProfileResponse updateMyProfile(
            String email,
            CandidateProfileUpdateRequest request) {

        // Validate request
        if (request == null) {
            throw new IllegalArgumentException(
                    "Profile update details are required.");
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Candidate email is required.");
        }

        // Find authenticated candidate
        Candidate candidate = candidateRepository
                .findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Candidate profile not found."));

        // Validate date of birth
        if (request.getDateOfBirth() != null
                && request.getDateOfBirth().isAfter(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "Date of birth cannot be in the future.");
        }

        // Validate passing year
        if (request.getPassingYear() != null
                && request.getPassingYear() > LocalDate.now().getYear()) {

            throw new IllegalArgumentException(
                    "Passing year cannot be in the future.");
        }

        // Update personal details only when values are provided
        if (request.getFullName() != null
                && !request.getFullName().isBlank()) {

            candidate.setFullName(request.getFullName().trim());
        }

        if (request.getPhone() != null) {
            candidate.setPhone(request.getPhone().trim());
        }

        if (request.getDateOfBirth() != null) {
            candidate.setDateOfBirth(request.getDateOfBirth());
        }

        if (request.getAddress() != null) {
            candidate.setAddress(request.getAddress().trim());
        }

        if (request.getCity() != null) {
            candidate.setCity(request.getCity().trim());
        }

        // Update educational details
        if (request.getHighestQualification() != null) {
            candidate.setHighestQualification(
                    request.getHighestQualification().trim());
        }

        if (request.getCollegeName() != null) {
            candidate.setCollegeName(
                    request.getCollegeName().trim());
        }

        if (request.getPassingYear() != null) {
            candidate.setPassingYear(request.getPassingYear());
        }

        // Update skills and experience
        if (request.getSkills() != null) {
            candidate.setSkills(request.getSkills().trim());
        }

        if (request.getExperienceLevel() != null) {
            candidate.setExperienceLevel(
                    request.getExperienceLevel().trim());
        }

        // Save updated candidate details
        Candidate updatedCandidate = candidateRepository.save(candidate);

        return mapToProfileResponse(updatedCandidate);
    }

    /**
     * Converts Candidate entity into a safe profile response.
     * Password and other sensitive authentication details are excluded.
     */
    private CandidateProfileResponse mapToProfileResponse(
            Candidate candidate) {

        CandidateProfileResponse response =
                new CandidateProfileResponse();

        response.setId(candidate.getId());
        response.setFullName(candidate.getFullName());
        response.setEmail(candidate.getEmail());
        response.setPhone(candidate.getPhone());
        response.setDateOfBirth(candidate.getDateOfBirth());
        response.setAddress(candidate.getAddress());
        response.setCity(candidate.getCity());
        response.setHighestQualification(
                candidate.getHighestQualification());
        response.setCollegeName(candidate.getCollegeName());
        response.setPassingYear(candidate.getPassingYear());
        response.setSkills(candidate.getSkills());
        response.setExperienceLevel(candidate.getExperienceLevel());
        response.setAccountStatus(candidate.getAccountStatus());

        // Resume URL will be populated after resume management is implemented
        response.setResumeUrl(null);

        return response;
    }
}
