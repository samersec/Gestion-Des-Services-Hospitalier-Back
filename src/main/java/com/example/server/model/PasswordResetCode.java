package com.example.server.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Document(collection = "PasswordResetCode")
public class PasswordResetCode {
    @Id
    private String id;
    private String email;
    private String code; // 4-digit code
    private Date createdAt;
    private Date expiresAt; // 1 hour and 1 minute from creation
    private boolean used;

    public PasswordResetCode() {
        this.used = false;
        // Dates will be set explicitly when creating the object
    }

    public PasswordResetCode(String email, String code) {
        this();
        this.email = email;
        this.code = code;
        // Dates will be set explicitly when creating the object
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Date expiresAt) {
        this.expiresAt = expiresAt;
    }

    public boolean isUsed() {
        return used;
    }

    public void setUsed(boolean used) {
        this.used = used;
    }

    public boolean isExpired() {
        return new Date().after(expiresAt);
    }

    public boolean isValid() {
        return !used && !isExpired();
    }
}

