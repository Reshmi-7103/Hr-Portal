
package com.hrportal.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.hrportal.dto.ResumeResponse;
import com.hrportal.entity.Candidate;
import com.hrportal.entity.Resume;
import com.hrportal.repository.CandidateRepository;
import com.hrportal.repository.ResumeRepository;

/**
 * Service responsible for candidate resume upload,
 * version history and secure resume download.
 */
@Service
public class ResumeUploadService {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    private final CandidateRepository candidateRepository;
    private final ResumeRepository resumeRepository;
    private final Path storageDirectory;

    public ResumeUploadService(
            CandidateRepository candidateRepository,
            ResumeRepository resumeRepository,
            @Value("${app.resume.storage-path}") String storagePath) {

        this.candidateRepository = candidateRepository;
        this.resumeRepository = resumeRepository;

        this.storageDirectory = Paths.get(storagePath)
                .toAbsolutePath()
                .normalize();
    }

    /**
     * Uploads a PDF resume for the authenticated candidate.
     */
    @Transactional
    public Resume uploadResume(String email, MultipartFile file) {

        // Validate candidate email.
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Candidate email is required.");
        }

        // Validate uploaded file.
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please select a PDF resume to upload.");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                    "Resume file size cannot exceed 5 MB.");
        }

        // Validate PDF file extension.
        String originalFileName = file.getOriginalFilename();

        if (originalFileName == null
                || !originalFileName.toLowerCase().endsWith(".pdf")) {

            throw new IllegalArgumentException(
                    "Only PDF resume files are allowed.");
        }

        // Validate actual PDF file signature.
        try (InputStream inputStream = file.getInputStream()) {

            byte[] signature = inputStream.readNBytes(5);

            if (signature.length != 5
                    || !new String(signature, StandardCharsets.US_ASCII)
                            .equals("%PDF-")) {

                throw new IllegalArgumentException(
                        "The uploaded file is not a valid PDF.");
            }

        } catch (IOException exception) {

            throw new IllegalStateException(
                    "Unable to read the uploaded resume file.",
                    exception);
        }

        // Find authenticated candidate.
        Candidate candidate = findCandidate(email);

        // Calculate the next resume version.
        int nextVersion = resumeRepository
                .findTopByCandidateIdOrderByVersionDesc(candidate.getId())
                .map(resume -> resume.getVersion() + 1)
                .orElse(1);

        // Generate a unique server-side filename.
        String storedFileName = UUID.randomUUID() + ".pdf";

        Path destination = storageDirectory
                .resolve(storedFileName)
                .normalize();

        // Ensure the file stays inside the configured directory.
        if (!destination.startsWith(storageDirectory)) {
            throw new IllegalStateException(
                    "Invalid resume storage location.");
        }

        boolean fileStored = false;

        try {

            // Create storage directory if it does not exist.
            Files.createDirectories(storageDirectory);

            // Store the PDF using a properly closed input stream.
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, destination);
            }

            fileStored = true;

            // Mark previous resumes as inactive.
            List<Resume> previousResumes =
                    resumeRepository
                            .findByCandidateIdOrderByUploadedAtDesc(
                                    candidate.getId());

            for (Resume previousResume : previousResumes) {
                previousResume.setActive(false);
            }

            resumeRepository.saveAll(previousResumes);

            // Create new resume metadata.
            Resume resume = new Resume();

            resume.setCandidate(candidate);
            resume.setOriginalFileName(
                    sanitizeFileName(originalFileName));
            resume.setStoredFileName(storedFileName);
            resume.setContentType("application/pdf");
            resume.setFileSize(file.getSize());
            resume.setVersion(nextVersion);
            resume.setActive(true);

            // Save resume metadata in PostgreSQL.
            return resumeRepository.save(resume);

        } catch (IOException exception) {

            // Delete stored file if upload processing fails.
            deleteStoredFile(destination, fileStored);

            throw new IllegalStateException(
                    "Unable to store the resume file.",
                    exception);

        } catch (RuntimeException exception) {

            // Clean up file if database processing fails.
            deleteStoredFile(destination, fileStored);

            throw exception;
        }
    }

    /**
     * Returns all resume versions belonging to the authenticated candidate.
     */
    @Transactional(readOnly = true)
    public List<ResumeResponse> getMyResumes(String email) {

        System.out.println("========== RESUME DEBUG START ==========");
        System.out.println("Email received: " + email);

        Candidate candidate = findCandidate(email);

        System.out.println("Candidate found: " + candidate.getId());

        List<Resume> resumes = resumeRepository
                .findByCandidateIdOrderByUploadedAtDesc(candidate.getId());

        System.out.println("Total resumes: " + resumes.size());

        List<ResumeResponse> response = resumes.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        System.out.println("Resume response created successfully");
        System.out.println("========== RESUME DEBUG END ==========");

        return response;
    }

    /**
     * Downloads a resume only after verifying candidate ownership.
     */
    @Transactional(readOnly = true)
    public Resource downloadResume(String email, Long resumeId) {

        if (resumeId == null) {
            throw new IllegalArgumentException(
                    "Resume ID is required.");
        }

        Candidate candidate = findCandidate(email);

        // Fetch only a resume belonging to this candidate.
        Resume resume = resumeRepository
                .findByIdAndCandidateId(resumeId, candidate.getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Resume not found for this candidate."));

        // Resolve the stored file safely.
        Path filePath = storageDirectory
                .resolve(resume.getStoredFileName())
                .normalize();

        if (!filePath.startsWith(storageDirectory)
                || !Files.isRegularFile(filePath)) {

            throw new IllegalStateException(
                    "Resume file is not available on the server.");
        }

        return new FileSystemResource(filePath);
    }

    /**
     * Converts Resume entity into a safe response DTO.
     */
    private ResumeResponse mapToResponse(Resume resume) {

        ResumeResponse response = new ResumeResponse();

        response.setId(resume.getId());
        response.setOriginalFileName(resume.getOriginalFileName());
        response.setFileSize(resume.getFileSize());
        response.setVersion(resume.getVersion());
        response.setActive(resume.getActive());
        response.setUploadedAt(resume.getUploadedAt());

        return response;
    }

    /**
     * Finds a candidate using normalized email.
     */
    private Candidate findCandidate(String email) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Candidate email is required.");
        }

        return candidateRepository
                .findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Candidate account not found."));
    }

    /**
     * Removes directory information from the original filename.
     */
    private String sanitizeFileName(String originalFileName) {

        String normalizedFileName =
                originalFileName.replace("\\", "/");

        return normalizedFileName.substring(
                normalizedFileName.lastIndexOf("/") + 1);
    }

    /**
     * Deletes a newly stored file when processing fails.
     */
    private void deleteStoredFile(Path filePath, boolean fileStored) {

        if (fileStored) {
            try {
                Files.deleteIfExists(filePath);
            } catch (IOException exception) {
                // Preserve the original upload error.
            }
        }
    }
}
