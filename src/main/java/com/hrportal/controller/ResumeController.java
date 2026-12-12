
package com.hrportal.controller;

import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.hrportal.dto.ResumeResponse;
import com.hrportal.dto.ResumeTextResponse;
import com.hrportal.dto.ResumeSkillsResponse;
import com.hrportal.entity.Resume;
import com.hrportal.service.ResumeSkillExtractionService;
import com.hrportal.service.ResumeTextExtractionService;
import com.hrportal.service.ResumeUploadService;

/**
 * Controller responsible for candidate resume operations.
 */
@RestController
@RequestMapping("/api/candidates/resumes")
@CrossOrigin(origins = "http://localhost:5173")
public class ResumeController {

    private final ResumeUploadService resumeUploadService;
    private final ResumeTextExtractionService resumeTextExtractionService;
    private final ResumeSkillExtractionService resumeSkillExtractionService;

    public ResumeController(
            ResumeUploadService resumeUploadService,
            ResumeTextExtractionService resumeTextExtractionService,
            ResumeSkillExtractionService resumeSkillExtractionService) {

        this.resumeUploadService = resumeUploadService;
        this.resumeTextExtractionService = resumeTextExtractionService;
        this.resumeSkillExtractionService = resumeSkillExtractionService;
    }

    /**
     * Uploads a PDF resume for the authenticated candidate.
     */
    @PostMapping("/upload")
    public ResponseEntity<ResumeResponse> uploadResume(
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {

        String email = authentication.getName();

        Resume resume = resumeUploadService.uploadResume(email, file);

        ResumeResponse response = new ResumeResponse();

        response.setId(resume.getId());
        response.setOriginalFileName(resume.getOriginalFileName());
        response.setFileSize(resume.getFileSize());
        response.setVersion(resume.getVersion());
        response.setActive(resume.getActive());
        response.setUploadedAt(resume.getUploadedAt());

        return ResponseEntity.ok(response);
    }

    /**
     * Returns the complete resume history of the authenticated candidate.
     * Supports both /resumes and /resumes/
     */
    @GetMapping({"", "/"})
    public ResponseEntity<List<ResumeResponse>> getMyResumes(
            Authentication authentication) {

        System.out.println("========== RESUME CONTROLLER HIT ==========");

        String email = authentication.getName();

        List<ResumeResponse> resumes =
                resumeUploadService.getMyResumes(email);

        return ResponseEntity.ok(resumes);
    }

    /**
     * Downloads a resume after verifying candidate ownership.
     */
    @GetMapping("/{resumeId}/download")
    public ResponseEntity<Resource> downloadResume(
            @PathVariable Long resumeId,
            Authentication authentication) {

        String email = authentication.getName();

        Resource resource =
                resumeUploadService.downloadResume(email, resumeId);

        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(MediaType.APPLICATION_PDF);

        headers.setContentDisposition(
                ContentDisposition.attachment()
                        .filename(resource.getFilename())
                        .build());

        return ResponseEntity.ok()
                .headers(headers)
                .body(resource);
    }

    /**
     * Extracts readable text from the candidate's PDF resume.
     */
    @GetMapping("/{resumeId}/extract-text")
    public ResponseEntity<ResumeTextResponse> extractResumeText(
            @PathVariable Long resumeId,
            Authentication authentication) {

        String email = authentication.getName();

        String extractedText =
                resumeTextExtractionService.extractResumeText(
                        email, resumeId);

        ResumeTextResponse response = new ResumeTextResponse();

        response.setResumeId(resumeId);
        response.setExtractedText(extractedText);

        return ResponseEntity.ok(response);
    }

    /**
     * Identifies technical skills from the candidate's PDF resume.
     */
    @GetMapping("/{resumeId}/extract-skills")
    public ResponseEntity<ResumeSkillsResponse> extractResumeSkills(
            @PathVariable Long resumeId,
            Authentication authentication) {

        String email = authentication.getName();

        String resumeText =
                resumeTextExtractionService.extractResumeText(
                        email, resumeId);

        List<String> skills =
                resumeSkillExtractionService.extractSkills(resumeText);

        ResumeSkillsResponse response =
                new ResumeSkillsResponse(resumeId, skills);

        return ResponseEntity.ok(response);
    }
}
