package com.example.server.service;

import com.example.server.model.Notification;
import com.example.server.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Service layer for Notification entity.
 */
@Service
public class NotificationService {
    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    @Autowired
    private NotificationRepository notificationRepository;

    /**
     * Create a new notification
     * @param notification the notification to create
     * @return the created notification
     */
    public Notification createNotification(Notification notification) {
        logger.info("Creating notification for user: {}, type: {}", notification.getUserId(), notification.getType());
        Notification savedNotification = notificationRepository.save(notification);
        logger.info("Notification created successfully with ID: {}", savedNotification.getId());
        return savedNotification;
    }

    /**
     * Get all notifications for a user
     * @param userId the user ID
     * @return List of notifications
     */
    public List<Notification> getNotificationsByUser(String userId) {
        logger.info("Fetching notifications for user: {}", userId);
        List<Notification> notifications = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
        logger.info("Found {} notifications for user {}", notifications.size(), userId);
        return notifications;
    }

    /**
     * Get unread notifications for a user
     * @param userId the user ID
     * @return List of unread notifications
     */
    public List<Notification> getUnreadNotificationsByUser(String userId) {
        logger.info("Fetching unread notifications for user: {}", userId);
        List<Notification> notifications = notificationRepository.findByUserIdAndReadFalseOrderByCreatedAtDesc(userId);
        logger.info("Found {} unread notifications for user {}", notifications.size(), userId);
        return notifications;
    }

    /**
     * Mark notification as read
     * @param notificationId the notification ID
     * @return the updated notification
     * @throws RuntimeException if notification not found
     */
    public Notification markAsRead(String notificationId) {
        logger.info("Marking notification as read: {}", notificationId);
        Notification notification = notificationRepository.findById(notificationId)
            .orElseThrow(() -> new RuntimeException("Notification not found with ID: " + notificationId));
        
        notification.setRead(true);
        Notification updatedNotification = notificationRepository.save(notification);
        logger.info("Notification marked as read: {}", notificationId);
        return updatedNotification;
    }

    /**
     * Mark all notifications as read for a user
     * @param userId the user ID
     */
    public void markAllAsRead(String userId) {
        logger.info("Marking all notifications as read for user: {}", userId);
        List<Notification> unreadNotifications = notificationRepository.findByUserIdAndReadFalseOrderByCreatedAtDesc(userId);
        for (Notification notification : unreadNotifications) {
            notification.setRead(true);
            notificationRepository.save(notification);
        }
        logger.info("Marked {} notifications as read for user {}", unreadNotifications.size(), userId);
    }

    /**
     * Get count of unread notifications for a user
     * @param userId the user ID
     * @return Count of unread notifications
     */
    public long getUnreadCount(String userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    /**
     * Delete a notification
     * @param notificationId the notification ID
     */
    public void deleteNotification(String notificationId) {
        logger.info("Deleting notification: {}", notificationId);
        notificationRepository.deleteById(notificationId);
        logger.info("Notification deleted: {}", notificationId);
    }
}

