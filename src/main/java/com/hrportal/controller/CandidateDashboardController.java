
package com.hrportal.controller;

import java.nio.file.Path;
import java.util.Map;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.hrportal.dto.CandidateProfileResponse;
import com.hrportal.service.CandidateDashboardService;
import com.hrportal.service.HrProfilePhotoService;

@RestController
@RequestMapping("/api/candidates/dashboard")
@CrossOrigin(origins = "http://localhost:5173")
public class CandidateDashboardController {

    private final CandidateDashboardService candidateDashboardService;
    private final HrProfilePhotoService profilePhotoService;

    public CandidateDashboardController(
            CandidateDashboardService candidateDashboardService,
            HrProfilePhotoService profilePhotoService) {

        this.candidateDashboardService = candidateDashboardService;
        this.profilePhotoService = profilePhotoService;
    }

    // Get logged-in candidate profile
    @GetMapping("/profile")
    public ResponseEntity<CandidateProfileResponse> getMyProfile(
            Authentication authentication) {

        CandidateProfileResponse response =
                candidateDashboardService.getMyProfile(
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }

    // Upload or change profile photo
    @PostMapping("/profile/photo")
    public ResponseEntity<Map<String, String>> uploadProfilePhoto(
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {

        String photoUrl =
                candidateDashboardService.uploadMyProfilePhoto(
                        authentication.getName(),
                        file
                );

        return ResponseEntity.ok(
                Map.of(
                        "message", "Profile photo uploaded successfully.",
                        "profilePhotoUrl", photoUrl
                )
        );
    }

    // Display saved profile photo
    @GetMapping("/profile/photo/{filename}")
    public ResponseEntity<Resource> getProfilePhoto(
            @PathVariable String filename) throws Exception {

        Path photoPath =
                profilePhotoService.getProfilePhotoPath(filename);

        Resource resource = new UrlResource(photoPath.toUri());

        if (!resource.exists() || !resource.isReadable()) {
            return ResponseEntity.notFound().build();
        }

        MediaType mediaType = filename.toLowerCase().endsWith(".png")
                ? MediaType.IMAGE_PNG
                : MediaType.IMAGE_JPEG;

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + filename + "\""
                )
                .body(resource);
    }
}
