package com.example.server.controllers;

import com.example.server.model.Notification;
import com.example.server.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for Notification management.
 * Base path: /api/notifications
 */
@CrossOrigin(origins = { "http://localhost:5174", "http://localhost:5173", "http://localhost:8080" }, 
             allowedHeaders = "*", allowCredentials = "true")
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private static final Logger logger = LoggerFactory.getLogger(NotificationController.class);

    @Autowired
    private NotificationService notificationService;

    /**
     * GET /api/notifications/user/{userId}
     * Get all notifications for a user
     * @param userId the user ID
     * @return ResponseEntity containing list of notifications
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getNotificationsByUser(@PathVariable String userId) {
        logger.info("Received request to fetch notifications for user: {}", userId);
        try {
            List<Notification> notifications = notificationService.getNotificationsByUser(userId);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Notifications retrieved successfully");
            response.put("type", "success");
            response.put("count", notifications.size());
            response.put("data", notifications);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error retrieving notifications", e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error retrieving notifications: " + e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * GET /api/notifications/user/{userId}/unread
     * Get unread notifications for a user
     * @param userId the user ID
     * @return ResponseEntity containing list of unread notifications
     */
    @GetMapping("/user/{userId}/unread")
    public ResponseEntity<?> getUnreadNotificationsByUser(@PathVariable String userId) {
        logger.info("Received request to fetch unread notifications for user: {}", userId);
        try {
            List<Notification> notifications = notificationService.getUnreadNotificationsByUser(userId);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Unread notifications retrieved successfully");
            response.put("type", "success");
            response.put("count", notifications.size());
            response.put("data", notifications);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error retrieving unread notifications", e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error retrieving notifications: " + e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * GET /api/notifications/user/{userId}/unread/count
     * Get count of unread notifications for a user
     * @param userId the user ID
     * @return ResponseEntity containing the count
     */
    @GetMapping("/user/{userId}/unread/count")
    public ResponseEntity<?> getUnreadCount(@PathVariable String userId) {
        logger.info("Received request to get unread notification count for user: {}", userId);
        try {
            long count = notificationService.getUnreadCount(userId);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Unread count retrieved successfully");
            response.put("type", "success");
            response.put("count", count);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error retrieving unread count", e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error retrieving count: " + e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * PUT /api/notifications/{id}/read
     * Mark a notification as read
     * @param id the notification ID
     * @return ResponseEntity containing the updated notification
     */
    @PutMapping("/{id}/read")
    public ResponseEntity<?> markAsRead(@PathVariable String id) {
        logger.info("Received request to mark notification as read: {}", id);
        try {
            Notification updatedNotification = notificationService.markAsRead(id);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Notification marked as read");
            response.put("type", "success");
            response.put("data", updatedNotification);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            logger.error("Error marking notification as read: {}", e.getMessage());
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        } catch (Exception e) {
            logger.error("Error marking notification as read", e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error marking notification as read: " + e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * PUT /api/notifications/user/{userId}/read-all
     * Mark all notifications as read for a user
     * @param userId the user ID
     * @return ResponseEntity with success message
     */
    @PutMapping("/user/{userId}/read-all")
    public ResponseEntity<?> markAllAsRead(@PathVariable String userId) {
        logger.info("Received request to mark all notifications as read for user: {}", userId);
        try {
            notificationService.markAllAsRead(userId);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "All notifications marked as read");
            response.put("type", "success");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error marking all notifications as read", e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error marking notifications as read: " + e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * DELETE /api/notifications/{id}
     * Delete a notification
     * @param id the notification ID
     * @return ResponseEntity with success message
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteNotification(@PathVariable String id) {
        logger.info("Received request to delete notification: {}", id);
        try {
            notificationService.deleteNotification(id);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Notification deleted successfully");
            response.put("type", "success");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error deleting notification", e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error deleting notification: " + e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}

