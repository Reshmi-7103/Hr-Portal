
package com.hrportal.service;

import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.hrportal.dto.CandidateProfileResponse;
import com.hrportal.dto.CandidateProfileUpdateRequest;
import com.hrportal.entity.Candidate;
import com.hrportal.repository.CandidateRepository;

@Service
public class CandidateDashboardService {

    private final CandidateRepository candidateRepository;
    private final HrProfilePhotoService profilePhotoService;

    public CandidateDashboardService(
            CandidateRepository candidateRepository,
            HrProfilePhotoService profilePhotoService) {

        this.candidateRepository = candidateRepository;
        this.profilePhotoService = profilePhotoService;
    }

    // Fetch logged-in candidate profile
    @Transactional(readOnly = true)
    public CandidateProfileResponse getMyProfile(String email) {

        Candidate candidate = getActiveCandidate(email);

        return mapToProfileResponse(candidate);
    }

    // Update candidate profile details
    @Transactional
    public CandidateProfileResponse updateMyProfile(
            String email,
            CandidateProfileUpdateRequest request) {

        Candidate candidate = getActiveCandidate(email);

        if (request == null) {
            throw new IllegalArgumentException(
                    "Profile update details are required.");
        }

        if (request.getFullName() == null
                || request.getFullName().isBlank()) {
            throw new IllegalArgumentException(
                    "Full name is required.");
        }

        if (request.getPhone() == null
                || !request.getPhone().trim().matches("\\d{10}")) {
            throw new IllegalArgumentException(
                    "Phone number must contain exactly 10 digits.");
        }

        if (request.getDateOfBirth() != null
                && !request.getDateOfBirth().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Date of birth must be in the past.");
        }

        if (request.getPassingYear() != null
                && (request.getPassingYear() < 1950
                || request.getPassingYear() > LocalDate.now().getYear() + 5)) {
            throw new IllegalArgumentException(
                    "Please enter a valid passing year.");
        }

        candidate.setFullName(request.getFullName().trim());
        candidate.setPhone(request.getPhone().trim());
        candidate.setDateOfBirth(request.getDateOfBirth());
        candidate.setAddress(cleanValue(request.getAddress()));
        candidate.setCity(cleanValue(request.getCity()));
        candidate.setHighestQualification(
                cleanValue(request.getHighestQualification()));
        candidate.setCollegeName(cleanValue(request.getCollegeName()));
        candidate.setPassingYear(request.getPassingYear());
        candidate.setSkills(cleanValue(request.getSkills()));
        candidate.setExperienceLevel(
                cleanValue(request.getExperienceLevel()));

        Candidate updatedCandidate = candidateRepository.save(candidate);

        return mapToProfileResponse(updatedCandidate);
    }

    // Upload or change candidate profile photo
    public String uploadMyProfilePhoto(String email, MultipartFile file) {

        Candidate candidate = getActiveCandidate(email);

        String filename = profilePhotoService.uploadProfilePhoto(file);

        String photoUrl =
                "/api/candidates/dashboard/profile/photo/" + filename;

        candidate.setProfilePhotoUrl(photoUrl);

        candidateRepository.save(candidate);

        return photoUrl;
    }

    // Map entity to profile response
    private CandidateProfileResponse mapToProfileResponse(
            Candidate candidate) {

        return new CandidateProfileResponse(
                candidate.getId(),
                candidate.getFullName(),
                candidate.getEmail(),
                candidate.getPhone(),
                candidate.getDateOfBirth(),
                candidate.getAddress(),
                candidate.getCity(),
                candidate.getHighestQualification(),
                candidate.getCollegeName(),
                candidate.getPassingYear(),
                candidate.getSkills(),
                candidate.getExperienceLevel(),
                candidate.getAccountStatus(),
                null,
                candidate.getCreatedAt(),
                candidate.getProfilePhotoUrl()
        );
    }

    private String cleanValue(String value) {
        return value == null || value.isBlank()
                ? null
                : value.trim();
    }

    // Find candidate and verify account status
    private Candidate getActiveCandidate(String email) {

        Candidate candidate = candidateRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Candidate account not found."));

        if (!"ACTIVE".equalsIgnoreCase(candidate.getAccountStatus())) {
            throw new RuntimeException(
                    "Your candidate account is not active.");
        }

        return candidate;
    }
}
