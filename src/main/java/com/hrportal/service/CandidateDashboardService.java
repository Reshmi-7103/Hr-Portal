
package com.hrportal.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.hrportal.dto.CandidateProfileResponse;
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
    public CandidateProfileResponse getMyProfile(String email) {

        Candidate candidate = getActiveCandidate(email);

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

    // Find candidate and verify account status
    private Candidate getActiveCandidate(String email) {

        Candidate candidate = candidateRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Candidate account not found."));

        if (!"ACTIVE".equalsIgnoreCase(candidate.getAccountStatus())) {
            throw new RuntimeException("Your candidate account is not active.");
        }

        return candidate;
    }
}
