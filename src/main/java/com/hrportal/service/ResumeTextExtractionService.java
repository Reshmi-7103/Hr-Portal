
package com.hrportal.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hrportal.entity.Candidate;
import com.hrportal.entity.Resume;
import com.hrportal.repository.CandidateRepository;
import com.hrportal.repository.ResumeRepository;

/**
 * Service responsible for extracting text from candidate PDF resumes.
 */
@Service
public class ResumeTextExtractionService {

    private final CandidateRepository candidateRepository;
    private final ResumeRepository resumeRepository;
    private final Path storageDirectory;

    public ResumeTextExtractionService(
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
     * Extracts text from a resume belonging to the authenticated candidate.
     */
    @Transactional(readOnly = true)
    public String extractResumeText(String email, Long resumeId) {

        // Validate candidate email.
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Candidate email is required.");
        }

        // Validate resume ID.
        if (resumeId == null) {
            throw new IllegalArgumentException(
                    "Resume ID is required.");
        }

        // Find candidate using authenticated email.
        Candidate candidate = candidateRepository
                .findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Candidate account not found."));

        // Verify that the resume belongs to this candidate.
        Resume resume = resumeRepository
                .findByIdAndCandidateId(resumeId, candidate.getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Resume not found for this candidate."));

        // Resolve the stored PDF file safely.
        Path filePath = storageDirectory
                .resolve(resume.getStoredFileName())
                .normalize();

        if (!filePath.startsWith(storageDirectory)
                || !Files.isRegularFile(filePath)) {

            throw new IllegalStateException(
                    "Resume file is not available on the server.");
        }

        // Extract text from the PDF document.
        try (PDDocument document =
                Loader.loadPDF(filePath.toFile())) {

            PDFTextStripper textStripper = new PDFTextStripper();

            String extractedText = textStripper.getText(document);

            // Validate extracted content.
            if (extractedText == null || extractedText.isBlank()) {
                throw new IllegalArgumentException(
                        "No readable text found in the PDF resume. "
                        + "The PDF may contain only scanned images.");
            }

            return extractedText.trim();

        } catch (IOException exception) {

            throw new IllegalStateException(
                    "Unable to extract text from the PDF resume.",
                    exception);
        }
    }
}
