
package com.hrportal.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * Response DTO containing ATS matching results
 * between a candidate's resume and a selected job.
 */
public class AtsMatchResponse {

    // Basic resume and job information.
    private Long resumeId;
    private Long jobId;
    private String jobTitle;

    // Skills comparison results.
    private List<String> matchedSkills = new ArrayList<>();
    private List<String> missingSkills = new ArrayList<>();

    // Total required skills and matched skills count.
    private Integer totalRequiredSkills;
    private Integer totalMatchedSkills;

    // Overall ATS matching percentage.
    private Double matchPercentage;

    public AtsMatchResponse() {
    }

    public AtsMatchResponse(
            Long resumeId,
            Long jobId,
            String jobTitle,
            List<String> matchedSkills,
            List<String> missingSkills,
            Integer totalRequiredSkills,
            Integer totalMatchedSkills,
            Double matchPercentage) {

        this.resumeId = resumeId;
        this.jobId = jobId;
        this.jobTitle = jobTitle;

        this.matchedSkills = matchedSkills != null
                ? new ArrayList<>(matchedSkills)
                : new ArrayList<>();

        this.missingSkills = missingSkills != null
                ? new ArrayList<>(missingSkills)
                : new ArrayList<>();

        this.totalRequiredSkills = totalRequiredSkills;
        this.totalMatchedSkills = totalMatchedSkills;
        this.matchPercentage = matchPercentage;
    }

    public Long getResumeId() {
        return resumeId;
    }

    public void setResumeId(Long resumeId) {
        this.resumeId = resumeId;
    }

    public Long getJobId() {
        return jobId;
    }

    public void setJobId(Long jobId) {
        this.jobId = jobId;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public List<String> getMatchedSkills() {
        return matchedSkills;
    }

    public void setMatchedSkills(List<String> matchedSkills) {
        this.matchedSkills = matchedSkills;
    }

    public List<String> getMissingSkills() {
        return missingSkills;
    }

    public void setMissingSkills(List<String> missingSkills) {
        this.missingSkills = missingSkills;
    }

    public Integer getTotalRequiredSkills() {
        return totalRequiredSkills;
    }

    public void setTotalRequiredSkills(Integer totalRequiredSkills) {
        this.totalRequiredSkills = totalRequiredSkills;
    }

    public Integer getTotalMatchedSkills() {
        return totalMatchedSkills;
    }

    public void setTotalMatchedSkills(Integer totalMatchedSkills) {
        this.totalMatchedSkills = totalMatchedSkills;
    }

    public Double getMatchPercentage() {
        return matchPercentage;
    }

    public void setMatchPercentage(Double matchPercentage) {
        this.matchPercentage = matchPercentage;
    }
}
