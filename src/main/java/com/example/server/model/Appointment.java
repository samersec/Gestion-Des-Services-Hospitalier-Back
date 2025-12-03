package com.example.server.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Document(collection = "Appointment")
public class Appointment {
    @Id
    private String id;
    private String patientId;
    private String medecinId;
    private String date; // Format: YYYY-MM-DD
    private String heure; // Format: HH:mm
    private String motif;
    private String statut; // en_attente, confirme, annule, termine
    // Legacy single note
    private String notes;
    // Collection of notes
    private List<AppointmentNote> notesHistory;
    private Date dateCreation;
    private Date dateModification;

    // Constructor
    public Appointment() {
        this.statut = "en_attente";
        this.dateCreation = new Date();
        this.dateModification = new Date();
        this.notesHistory = new ArrayList<>();
    }

    public Appointment(String patientId, String medecinId, String date, String heure, String motif) {
        this.patientId = patientId;
        this.medecinId = medecinId;
        this.date = date;
        this.heure = heure;
        this.motif = motif;
        this.statut = "en_attente";
        this.dateCreation = new Date();
        this.dateModification = new Date();
        this.notesHistory = new ArrayList<>();
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public String getMedecinId() {
        return medecinId;
    }

    public void setMedecinId(String medecinId) {
        this.medecinId = medecinId;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getHeure() {
        return heure;
    }

    public void setHeure(String heure) {
        this.heure = heure;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
        this.dateModification = new Date();
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public List<AppointmentNote> getNotesHistory() {
        if (notesHistory == null) {
            notesHistory = new ArrayList<>();
        }
        return notesHistory;
    }

    public void setNotesHistory(List<AppointmentNote> notesHistory) {
        this.notesHistory = notesHistory;
    }

    public Date getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(Date dateCreation) {
        this.dateCreation = dateCreation;
    }

    public Date getDateModification() {
        return dateModification;
    }

    public void setDateModification(Date dateModification) {
        this.dateModification = dateModification;
    }
}

