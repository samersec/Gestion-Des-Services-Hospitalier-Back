package com.example.server.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.Date;

/**
 * Notification entity for user notifications.
 * Stored in MongoDB collection "notifications"
 */
@Document(collection = "notifications")
public class Notification {
    @Id
    private String id;
    private String userId; // User who should receive the notification
    private String type; // "order_created", "order_validated", "order_rejected", etc.
    private String title;
    private String message;
    private String relatedEntityId; // ID of related entity (e.g., order ID)
    private String relatedEntityType; // "order", "appointment", etc.
    private Boolean read;
    private Date createdAt;

    // Constructor
    public Notification() {
        this.read = false;
        this.createdAt = new Date();
    }

    public Notification(String userId, String type, String title, String message, String relatedEntityId, String relatedEntityType) {
        this.userId = userId;
        this.type = type;
        this.title = title;
        this.message = message;
        this.relatedEntityId = relatedEntityId;
        this.relatedEntityType = relatedEntityType;
        this.read = false;
        this.createdAt = new Date();
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getRelatedEntityId() {
        return relatedEntityId;
    }

    public void setRelatedEntityId(String relatedEntityId) {
        this.relatedEntityId = relatedEntityId;
    }

    public String getRelatedEntityType() {
        return relatedEntityType;
    }

    public void setRelatedEntityType(String relatedEntityType) {
        this.relatedEntityType = relatedEntityType;
    }

    public Boolean getRead() {
        return read;
    }

    public void setRead(Boolean read) {
        this.read = read;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Notification{" +
                "id='" + id + '\'' +
                ", userId='" + userId + '\'' +
                ", type='" + type + '\'' +
                ", title='" + title + '\'' +
                ", message='" + message + '\'' +
                ", relatedEntityId='" + relatedEntityId + '\'' +
                ", relatedEntityType='" + relatedEntityType + '\'' +
                ", read=" + read +
                ", createdAt=" + createdAt +
                '}';
    }
}

