package com.example.server.model;

import org.bson.types.ObjectId;

import java.util.Date;

public class AppointmentNote {
    private String id;
    private String authorId;
    private String authorRole; // patient or medecin
    private String message;
    private Date createdAt;

    public AppointmentNote() {
        this.id = new ObjectId().toString();
        this.createdAt = new Date();
    }

    public AppointmentNote(String authorId, String authorRole, String message) {
        this.id = new ObjectId().toString();
        this.authorId = authorId;
        this.authorRole = authorRole;
        this.message = message;
        this.createdAt = new Date();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getAuthorId() {
        return authorId;
    }

    public void setAuthorId(String authorId) {
        this.authorId = authorId;
    }

    public String getAuthorRole() {
        return authorRole;
    }

    public void setAuthorRole(String authorRole) {
        this.authorRole = authorRole;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}


