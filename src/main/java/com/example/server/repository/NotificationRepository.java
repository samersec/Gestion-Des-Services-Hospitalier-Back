package com.example.server.repository;

import com.example.server.model.Notification;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Repository interface for Notification entity.
 */
@Repository
public interface NotificationRepository extends MongoRepository<Notification, String> {

    /**
     * Find all notifications by user ID, ordered by creation date descending
     * @param userId the user ID
     * @return List of notifications for the user
     */
    List<Notification> findByUserIdOrderByCreatedAtDesc(String userId);

    /**
     * Find unread notifications by user ID
     * @param userId the user ID
     * @return List of unread notifications
     */
    List<Notification> findByUserIdAndReadFalseOrderByCreatedAtDesc(String userId);

    /**
     * Count unread notifications by user ID
     * @param userId the user ID
     * @return Count of unread notifications
     */
    long countByUserIdAndReadFalse(String userId);
}

