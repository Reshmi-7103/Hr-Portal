
package com.hrportal.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.hrportal.entity.Candidate;
import com.hrportal.entity.Job;

@Service
public class ApplicationEmailService {

    private static final Logger logger =
            LoggerFactory.getLogger(ApplicationEmailService.class);

    private final JavaMailSender mailSender;

    public ApplicationEmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // Email sent when a candidate successfully applies for a job.
    public void sendApplicationConfirmation(Candidate candidate, Job job) {

        String subject = "HR Portal - Application Submitted Successfully";

        String body =
                "Hello " + candidate.getFullName() + ",\n\n"
                + "Your job application has been submitted successfully!\n\n"
                + "Job Details:\n"
                + "Job Title: " + job.getJobTitle() + "\n"
                + "Department: " + job.getDepartment() + "\n"
                + "Location: " + job.getLocation() + "\n\n"
                + "Your application status is: APPLIED\n\n"
                + "You can log in to HR Portal to track your application status.\n\n"
                + "Thank you for applying!\n\n"
                + "Regards,\nHR Portal Team";

        sendEmail(candidate.getEmail(), subject, body);
    }

    // Email sent whenever HR updates the application status.
    public void sendApplicationStatusUpdate(
            Candidate candidate,
            Job job,
            String newStatus) {

        String subject = "HR Portal - Application Status Update";

        String body =
                "Hello " + candidate.getFullName() + ",\n\n"
                + "There is an update regarding your job application.\n\n"
                + "Job Title: " + job.getJobTitle() + "\n"
                + "Department: " + job.getDepartment() + "\n"
                + "Current Application Status: " + newStatus + "\n\n"
                + "Please log in to HR Portal to view your application details.\n\n"
                + "Regards,\nHR Portal Team";

        sendEmail(candidate.getEmail(), subject, body);
    }

    private void sendEmail(String recipient, String subject, String body) {

        try {
            SimpleMailMessage message = new SimpleMailMessage();

            message.setTo(recipient);
            message.setSubject(subject);
            message.setText(body);

            mailSender.send(message);

        } catch (MailException exception) {
            // Email failure should not cancel a successfully saved application.
            logger.error(
                    "Unable to send application email to {}: {}",
                    recipient,
                    exception.getMessage()
            );
        }
    }
}
