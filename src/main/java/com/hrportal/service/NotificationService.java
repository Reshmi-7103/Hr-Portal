
package com.hrportal.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hrportal.dto.NotificationResponse;
import com.hrportal.entity.Notification;
import com.hrportal.repository.NotificationRepository;

/**
 * Service for creating and managing user notifications.
 */
@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    /**
     * Constructor injection for notification repository.
     */
    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    /**
     * Creates and saves a notification for a recipient.
     */
    public NotificationResponse createNotification(
            String recipientEmail,
            String recipientRole,
            String title,
            String message,
            String notificationType) {

        if (recipientEmail == null || recipientEmail.isBlank()) {
            throw new IllegalArgumentException("Recipient email is required.");
        }

        if (recipientRole == null || recipientRole.isBlank()) {
            throw new IllegalArgumentException("Recipient role is required.");
        }

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Notification title is required.");
        }

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Notification message is required.");
        }

        if (notificationType == null || notificationType.isBlank()) {
            throw new IllegalArgumentException("Notification type is required.");
        }

        Notification notification = new Notification();

        notification.setRecipientEmail(recipientEmail.trim().toLowerCase());
        notification.setRecipientRole(recipientRole.trim().toUpperCase());
        notification.setTitle(title.trim());
        notification.setMessage(message.trim());
        notification.setNotificationType(notificationType.trim().toUpperCase());
        notification.setRead(false);

        Notification savedNotification = notificationRepository.save(notification);

        return mapToResponse(savedNotification);
    }

    /**
     * Returns all notifications belonging to the logged-in user.
     */
    @Transactional(readOnly = true)
    public List<NotificationResponse> getMyNotifications(String recipientEmail) {

        validateRecipientEmail(recipientEmail);

        return notificationRepository
                .findByRecipientEmailOrderByCreatedAtDesc(
                        recipientEmail.trim().toLowerCase())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Returns unread notifications belonging to the logged-in user.
     */
    @Transactional(readOnly = true)
    public List<NotificationResponse> getUnreadNotifications(String recipientEmail) {

        validateRecipientEmail(recipientEmail);

        return notificationRepository
                .findByRecipientEmailAndIsReadFalseOrderByCreatedAtDesc(
                        recipientEmail.trim().toLowerCase())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Returns the unread notification count for the logged-in user.
     */
    @Transactional(readOnly = true)
    public long getUnreadCount(String recipientEmail) {

        validateRecipientEmail(recipientEmail);

        return notificationRepository.countByRecipientEmailAndIsReadFalse(
                recipientEmail.trim().toLowerCase());
    }

    /**
     * Marks a notification as read after verifying its ownership.
     */
    @Transactional
    public NotificationResponse markAsRead(
            Long notificationId,
            String recipientEmail) {

        validateRecipientEmail(recipientEmail);

        if (notificationId == null || notificationId <= 0) {
            throw new IllegalArgumentException("Valid notification ID is required.");
        }

        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Notification not found."));

        if (!notification.getRecipientEmail()
                .equalsIgnoreCase(recipientEmail.trim())) {
            throw new IllegalStateException(
                    "You are not authorized to access this notification.");
        }

        notification.setRead(true);

        Notification updatedNotification =
                notificationRepository.save(notification);

        return mapToResponse(updatedNotification);
    }

    /**
     * Deletes a notification after verifying its ownership.
     */
    @Transactional
    public void deleteNotification(Long notificationId, String recipientEmail) {

        validateRecipientEmail(recipientEmail);

        if (notificationId == null || notificationId <= 0) {
            throw new IllegalArgumentException("Valid notification ID is required.");
        }

        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Notification not found."));

        if (!notification.getRecipientEmail()
                .equalsIgnoreCase(recipientEmail.trim())) {
            throw new IllegalStateException(
                    "You are not authorized to delete this notification.");
        }

        notificationRepository.delete(notification);
    }

    /**
     * Validates the authenticated recipient email.
     */
    private void validateRecipientEmail(String recipientEmail) {

        if (recipientEmail == null || recipientEmail.isBlank()) {
            throw new IllegalArgumentException("Recipient email is required.");
        }
    }

    /**
     * Converts a notification entity into a response DTO.
     */
    private NotificationResponse mapToResponse(Notification notification) {

        NotificationResponse response = new NotificationResponse();

        response.setId(notification.getId());
        response.setTitle(notification.getTitle());
        response.setMessage(notification.getMessage());
        response.setNotificationType(notification.getNotificationType());
        response.setRead(notification.isRead());
        response.setCreatedAt(notification.getCreatedAt());

        return response;
    }
}
