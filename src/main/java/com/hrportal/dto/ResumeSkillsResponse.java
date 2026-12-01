
package com.hrportal.dto;

import java.util.List;

/**
 * Response DTO containing technical skills identified
 * from a candidate's resume.
 */
public class ResumeSkillsResponse {

    private Long resumeId;
    private List<String> extractedSkills;

    public ResumeSkillsResponse() {
    }

    public ResumeSkillsResponse(
            Long resumeId,
            List<String> extractedSkills) {

        this.resumeId = resumeId;
        this.extractedSkills = extractedSkills;
    }

    public Long getResumeId() {
        return resumeId;
    }

    public void setResumeId(Long resumeId) {
        this.resumeId = resumeId;
    }

    public List<String> getExtractedSkills() {
        return extractedSkills;
    }

    public void setExtractedSkills(List<String> extractedSkills) {
        this.extractedSkills = extractedSkills;
    }
}
