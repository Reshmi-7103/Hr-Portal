
package com.hrportal.dto;

/**
 * Response DTO containing extracted text from a candidate resume.
 */
public class ResumeTextResponse {

    private Long resumeId;
    private String originalFileName;
    private String extractedText;

    public ResumeTextResponse() {
    }

    public ResumeTextResponse(
            Long resumeId,
            String originalFileName,
            String extractedText) {

        this.resumeId = resumeId;
        this.originalFileName = originalFileName;
        this.extractedText = extractedText;
    }

    public Long getResumeId() {
        return resumeId;
    }

    public void setResumeId(Long resumeId) {
        this.resumeId = resumeId;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }

    public String getExtractedText() {
        return extractedText;
    }

    public void setExtractedText(String extractedText) {
        this.extractedText = extractedText;
    }
}
