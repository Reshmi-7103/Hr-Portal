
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

import com.hrportal.dto.EmployeeDashboardResponse;
import com.hrportal.service.EmployeeDashboardService;
import com.hrportal.service.HrProfilePhotoService;

@RestController
@RequestMapping("/api/employee/dashboard")
@CrossOrigin(origins = "http://localhost:5173")
public class EmployeeDashboardController {

    private final EmployeeDashboardService employeeDashboardService;
    private final HrProfilePhotoService hrProfilePhotoService;

    public EmployeeDashboardController(
            EmployeeDashboardService employeeDashboardService,
            HrProfilePhotoService hrProfilePhotoService) {

        this.employeeDashboardService = employeeDashboardService;
        this.hrProfilePhotoService = hrProfilePhotoService;
    }

    @GetMapping("/profile")
    public ResponseEntity<EmployeeDashboardResponse> getMyProfile(
            Authentication authentication) {

        String email = authentication.getName();

        EmployeeDashboardResponse response =
                employeeDashboardService.getMyProfile(email);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/profile/photo")
    public ResponseEntity<String> uploadProfilePhoto(
            Authentication authentication,
            @RequestParam("file") MultipartFile file) {

        String email = authentication.getName();

        String photoUrl =
                employeeDashboardService.uploadMyProfilePhoto(email, file);

        return ResponseEntity.ok(photoUrl);
    }

    @GetMapping("/profile/photo/{filename}")
    public ResponseEntity<Resource> getProfilePhoto(
            @PathVariable String filename) throws IOException {

        Path photoPath =
                hrProfilePhotoService.getProfilePhotoPath(filename);

        Resource resource = new UrlResource(photoPath.toUri());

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
