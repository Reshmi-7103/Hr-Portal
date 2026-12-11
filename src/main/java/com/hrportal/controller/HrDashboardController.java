
package com.hrportal.controller;

import java.io.IOException;
import java.nio.file.Path;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.hrportal.dto.HrProfileResponse;
import com.hrportal.service.HrDashboardService;
import com.hrportal.service.HrProfilePhotoService;

@RestController
@RequestMapping("/api/hr/dashboard")
@CrossOrigin(origins = "http://localhost:5173")
public class HrDashboardController {

    private final HrDashboardService hrDashboardService;
    private final HrProfilePhotoService hrProfilePhotoService;

    public HrDashboardController(
            HrDashboardService hrDashboardService,
            HrProfilePhotoService hrProfilePhotoService) {

        this.hrDashboardService = hrDashboardService;
        this.hrProfilePhotoService = hrProfilePhotoService;
    }

    @GetMapping("/profile")
    public ResponseEntity<HrProfileResponse> getMyProfile(
            Authentication authentication) {

        String email = authentication.getName();

        HrProfileResponse profile =
                hrDashboardService.getMyProfile(email);

        return ResponseEntity.ok(profile);
    }

    @PostMapping("/profile/photo")
    public ResponseEntity<String> uploadProfilePhoto(
            Authentication authentication,
            @RequestParam("file") MultipartFile file) {

        String email = authentication.getName();

        String photoUrl =
                hrDashboardService.uploadMyProfilePhoto(email, file);

        return ResponseEntity.ok(photoUrl);
    }

    @GetMapping("/profile/photo/{filename}")
    public ResponseEntity<Resource> getProfilePhoto(
            @PathVariable String filename) throws IOException {

        Path photoPath =
                hrProfilePhotoService.getProfilePhotoPath(filename);

        Resource resource =
                new UrlResource(photoPath.toUri());

        String extension = filename.substring(
                filename.lastIndexOf('.') + 1
        ).toLowerCase();

        MediaType mediaType = extension.equals("png")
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
