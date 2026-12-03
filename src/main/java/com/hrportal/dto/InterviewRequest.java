
package com.hrportal.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * DTO for receiving interview scheduling details from HR.
 */
public class InterviewRequest {

    // Application ID of the candidate selected for interview.
    private Long applicationId;

    // Scheduled interview date and time.
    private LocalDate interviewDate;
    private LocalTime interviewTime;

    // ONLINE or OFFLINE.
    private String interviewMode;

    // Meeting link for online interviews or venue for offline interviews.
    private String meetingLink;

    // Default constructor.
    public InterviewRequest() {
    }

    // Getters and setters.

    public Long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(Long applicationId) {
        this.applicationId = applicationId;
    }

    public LocalDate getInterviewDate() {
        return interviewDate;
    }

    public void setInterviewDate(LocalDate interviewDate) {
        this.interviewDate = interviewDate;
    }

    public LocalTime getInterviewTime() {
        return interviewTime;
    }

    public void setInterviewTime(LocalTime interviewTime) {
        this.interviewTime = interviewTime;
    }

    public String getInterviewMode() {
        return interviewMode;
    }

    public void setInterviewMode(String interviewMode) {
        this.interviewMode = interviewMode;
    }

    public String getMeetingLink() {
        return meetingLink;
    }

    public void setMeetingLink(String meetingLink) {
        this.meetingLink = meetingLink;
    }
}
