
package com.hrportal.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hrportal.dto.InterviewRequest;
import com.hrportal.dto.InterviewResponse;
import com.hrportal.entity.Candidate;
import com.hrportal.entity.HrUser;
import com.hrportal.entity.Interview;
import com.hrportal.entity.Job;
import com.hrportal.entity.JobApplication;
import com.hrportal.repository.CandidateRepository;
import com.hrportal.repository.HrUserRepository;
import com.hrportal.repository.InterviewRepository;
import com.hrportal.repository.JobApplicationRepository;

/**
 * Service for managing candidate interviews.
 * Handles scheduling, viewing, rescheduling, cancellation and feedback.
 * Also creates notifications for candidates when interview details change.
 */
@Service
@Transactional
public class InterviewService {

    private final InterviewRepository interviewRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final HrUserRepository hrUserRepository;
    private final CandidateRepository candidateRepository;
    private final NotificationService notificationService;

    /**
     * Constructor injection for required repositories and services.
     */
    public InterviewService(
            InterviewRepository interviewRepository,
            JobApplicationRepository jobApplicationRepository,
            HrUserRepository hrUserRepository,
            CandidateRepository candidateRepository,
            NotificationService notificationService) {

        this.interviewRepository = interviewRepository;
        this.jobApplicationRepository = jobApplicationRepository;
        this.hrUserRepository = hrUserRepository;
        this.candidateRepository = candidateRepository;
        this.notificationService = notificationService;
    }

    /**
     * Schedule an interview for an application belonging to the HR.
     */
    public InterviewResponse scheduleInterview(
            String hrEmail,
            InterviewRequest request) {

        if (request == null || request.getApplicationId() == null) {
            throw new IllegalArgumentException(
                    "Valid application ID is required.");
        }

        validateInterviewDetails(
                request.getInterviewDate(),
                request.getInterviewTime(),
                request.getInterviewMode(),
                request.getMeetingLink());

        HrUser hrUser = getHrUserByEmail(hrEmail);

        if (!"APPROVED".equalsIgnoreCase(hrUser.getStatus())) {
            throw new IllegalStateException(
                    "Only approved HR users can schedule interviews.");
        }

        JobApplication application = jobApplicationRepository
                .findById(request.getApplicationId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Job application not found."));

        verifyHrOwnership(application, hrUser);

        if (!"SHORTLISTED".equalsIgnoreCase(
                application.getApplicationStatus())) {
            throw new IllegalStateException(
                    "Only shortlisted candidates can be scheduled for an interview.");
        }

        boolean alreadyScheduled =
                interviewRepository.existsByJobApplicationIdAndInterviewStatus(
                        application.getId(), "SCHEDULED");

        if (alreadyScheduled) {
            throw new IllegalStateException(
                    "An active interview is already scheduled for this application.");
        }

        // Create and save interview.
        Interview interview = new Interview();
        interview.setJobApplication(application);
        interview.setHrUser(hrUser);
        interview.setInterviewDate(request.getInterviewDate());
        interview.setInterviewTime(request.getInterviewTime());
        interview.setInterviewMode(
                request.getInterviewMode().trim().toUpperCase());
        interview.setMeetingLink(request.getMeetingLink().trim());
        interview.setInterviewStatus("SCHEDULED");

        Interview savedInterview = interviewRepository.save(interview);

        // Notify candidate about the scheduled interview.
        notifyCandidate(
                savedInterview,
                "Interview Scheduled",
                "Your interview has been scheduled for "
                        + savedInterview.getInterviewDate()
                        + " at "
                        + savedInterview.getInterviewTime()
                        + ". Mode: "
                        + savedInterview.getInterviewMode()
                        + ". Details: "
                        + savedInterview.getMeetingLink(),
                "INTERVIEW_SCHEDULED");

        return mapToResponse(savedInterview);
    }

    /**
     * Fetch all interviews scheduled by the authenticated HR.
     */
    @Transactional(readOnly = true)
    public List<InterviewResponse> getHrInterviews(String hrEmail) {

        HrUser hrUser = getHrUserByEmail(hrEmail);

        List<Interview> interviews =
                interviewRepository
                        .findByHrUserIdOrderByInterviewDateAscInterviewTimeAsc(
                                hrUser.getId());

        return interviews.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Fetch all interviews belonging to the authenticated candidate.
     */
    @Transactional(readOnly = true)
    public List<InterviewResponse> getCandidateInterviews(
            String candidateEmail) {

        Candidate candidate = getCandidateByEmail(candidateEmail);

        List<Interview> interviews =
                interviewRepository
                        .findByJobApplicationCandidateIdOrderByInterviewDateAscInterviewTimeAsc(
                                candidate.getId());

        return interviews.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Reschedule an interview.
     * Only the HR who owns the associated job can reschedule it.
     */
    public InterviewResponse rescheduleInterview(
            Long interviewId,
            String hrEmail,
            InterviewRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Interview details are required.");
        }

        validateInterviewDetails(
                request.getInterviewDate(),
                request.getInterviewTime(),
                request.getInterviewMode(),
                request.getMeetingLink());

        HrUser hrUser = getHrUserByEmail(hrEmail);
        Interview interview = getInterviewById(interviewId);

        verifyHrOwnership(interview.getJobApplication(), hrUser);

        if (!"SCHEDULED".equalsIgnoreCase(
                interview.getInterviewStatus())) {
            throw new IllegalStateException(
                    "Only scheduled interviews can be rescheduled.");
        }

        // Update interview schedule.
        interview.setInterviewDate(request.getInterviewDate());
        interview.setInterviewTime(request.getInterviewTime());
        interview.setInterviewMode(
                request.getInterviewMode().trim().toUpperCase());
        interview.setMeetingLink(request.getMeetingLink().trim());

        Interview updatedInterview = interviewRepository.save(interview);

        // Notify candidate about the updated interview schedule.
        notifyCandidate(
                updatedInterview,
                "Interview Rescheduled",
                "Your interview has been rescheduled to "
                        + updatedInterview.getInterviewDate()
                        + " at "
                        + updatedInterview.getInterviewTime()
                        + ". Mode: "
                        + updatedInterview.getInterviewMode()
                        + ". Updated details: "
                        + updatedInterview.getMeetingLink(),
                "INTERVIEW_RESCHEDULED");

        return mapToResponse(updatedInterview);
    }

    /**
     * Cancel an interview.
     * Only the HR who owns the associated job can cancel it.
     */
    public InterviewResponse cancelInterview(
            Long interviewId,
            String hrEmail) {

        HrUser hrUser = getHrUserByEmail(hrEmail);
        Interview interview = getInterviewById(interviewId);

        verifyHrOwnership(interview.getJobApplication(), hrUser);

        if (!"SCHEDULED".equalsIgnoreCase(
                interview.getInterviewStatus())) {
            throw new IllegalStateException(
                    "Only scheduled interviews can be cancelled.");
        }

        interview.setInterviewStatus("CANCELLED");

        Interview cancelledInterview = interviewRepository.save(interview);

        // Notify candidate about interview cancellation.
        notifyCandidate(
                cancelledInterview,
                "Interview Cancelled",
                "Your interview scheduled for "
                        + cancelledInterview.getInterviewDate()
                        + " at "
                        + cancelledInterview.getInterviewTime()
                        + " has been cancelled.",
                "INTERVIEW_CANCELLED");

        return mapToResponse(cancelledInterview);
    }

    /**
     * Complete an interview and save HR feedback.
     */
    public InterviewResponse completeInterview(
            Long interviewId,
            String hrEmail,
            String feedback) {

        if (feedback == null || feedback.isBlank()) {
            throw new IllegalArgumentException(
                    "Interview feedback is required.");
        }

        HrUser hrUser = getHrUserByEmail(hrEmail);
        Interview interview = getInterviewById(interviewId);

        verifyHrOwnership(interview.getJobApplication(), hrUser);

        if (!"SCHEDULED".equalsIgnoreCase(
                interview.getInterviewStatus())) {
            throw new IllegalStateException(
                    "Only scheduled interviews can be completed.");
        }

        interview.setFeedback(feedback.trim());
        interview.setInterviewStatus("COMPLETED");

        Interview completedInterview = interviewRepository.save(interview);

        // Notify candidate that the interview has been completed.
        notifyCandidate(
                completedInterview,
                "Interview Completed",
                "Your interview scheduled for "
                        + completedInterview.getInterviewDate()
                        + " has been marked as completed. HR feedback: "
                        + completedInterview.getFeedback(),
                "INTERVIEW_COMPLETED");

        return mapToResponse(completedInterview);
    }

    /**
     * Create a notification for the candidate associated with an interview.
     */
    private void notifyCandidate(
            Interview interview,
            String title,
            String message,
            String notificationType) {

        String candidateEmail =
                interview.getJobApplication().getCandidate().getEmail();

        notificationService.createNotification(
                candidateEmail,
                "CANDIDATE",
                title,
                message,
                notificationType);
    }

    /**
     * Find an HR account using email.
     */
    private HrUser getHrUserByEmail(String hrEmail) {

        if (hrEmail == null || hrEmail.isBlank()) {
            throw new IllegalArgumentException(
                    "Authenticated HR email is required.");
        }

        HrUser hrUser = hrUserRepository.findByEmail(hrEmail.trim());

        if (hrUser == null) {
            throw new IllegalArgumentException(
                    "HR account not found.");
        }

        return hrUser;
    }

    /**
     * Find a candidate account using email.
     */
    private Candidate getCandidateByEmail(String candidateEmail) {

        if (candidateEmail == null || candidateEmail.isBlank()) {
            throw new IllegalArgumentException(
                    "Authenticated candidate email is required.");
        }

        Candidate candidate = candidateRepository
                .findByEmail(candidateEmail.trim())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Candidate account not found."));

        if (!"ACTIVE".equalsIgnoreCase(candidate.getAccountStatus())) {
            throw new IllegalStateException(
                    "Your candidate account is not active.");
        }

        return candidate;
    }

    /**
     * Find an interview using its ID.
     */
    private Interview getInterviewById(Long interviewId) {

        if (interviewId == null || interviewId <= 0) {
            throw new IllegalArgumentException(
                    "Valid interview ID is required.");
        }

        return interviewRepository.findById(interviewId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Interview not found."));
    }

    /**
     * Verify that the authenticated HR owns the job.
     */
    private void verifyHrOwnership(
            JobApplication application,
            HrUser hrUser) {

        Job job = application.getJob();

        if (job.getHrUser() == null
                || !job.getHrUser().getId().equals(hrUser.getId())) {
            throw new IllegalStateException(
                    "You are not authorized to manage this interview.");
        }
    }

    /**
     * Validate interview scheduling details.
     */
    private void validateInterviewDetails(
            LocalDate interviewDate,
            LocalTime interviewTime,
            String interviewMode,
            String meetingLink) {

        if (interviewDate == null || interviewTime == null) {
            throw new IllegalArgumentException(
                    "Interview date and time are required.");
        }

        if (interviewDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Interview date cannot be in the past.");
        }

        if (interviewMode == null
                || (!"ONLINE".equalsIgnoreCase(interviewMode.trim())
                && !"OFFLINE".equalsIgnoreCase(interviewMode.trim()))) {
            throw new IllegalArgumentException(
                    "Interview mode must be ONLINE or OFFLINE.");
        }

        if (meetingLink == null || meetingLink.isBlank()) {
            throw new IllegalArgumentException(
                    "Meeting link or interview venue is required.");
        }
    }

    /**
     * Convert Interview entity into response DTO.
     */
    private InterviewResponse mapToResponse(Interview interview) {

        InterviewResponse response = new InterviewResponse();

        JobApplication application = interview.getJobApplication();
        Candidate candidate = application.getCandidate();
        HrUser hrUser = interview.getHrUser();

        response.setInterviewId(interview.getId());
        response.setApplicationId(application.getId());
        response.setCandidateId(candidate.getId());
        response.setCandidateName(candidate.getFullName());
        response.setCandidateEmail(candidate.getEmail());
        response.setHrId(hrUser.getId());
        response.setHrName(hrUser.getName());
        response.setInterviewDate(interview.getInterviewDate());
        response.setInterviewTime(interview.getInterviewTime());
        response.setInterviewMode(interview.getInterviewMode());
        response.setMeetingLink(interview.getMeetingLink());
        response.setInterviewStatus(interview.getInterviewStatus());
        response.setFeedback(interview.getFeedback());
        response.setCreatedAt(interview.getCreatedAt());

        return response;
    }
}
