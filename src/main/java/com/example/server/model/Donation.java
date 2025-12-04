package com.example.server.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Document(collection = "Donation")
public class Donation {
    @Id
    private String id;
    private String donateurId;
    private String type; // argent, materiel, sang
    private Double montant; // For financial donations
    private String description; // For material donations
    private String date; // For blood donations - preferred date (YYYY-MM-DD)
    private String heure; // For blood donations - preferred time (HH:mm)
    private String statut; // en_attente, acceptee, traitee, refuse
    private Date dateCreation;
    private Date dateModification;

    // Constructor
    public Donation() {
        this.statut = "en_attente";
        this.dateCreation = new Date();
        this.dateModification = new Date();
    }

    public Donation(String donateurId, String type) {
        this.donateurId = donateurId;
        this.type = type;
        this.statut = "en_attente";
        this.dateCreation = new Date();
        this.dateModification = new Date();
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDonateurId() {
        return donateurId;
    }

    public void setDonateurId(String donateurId) {
        this.donateurId = donateurId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Double getMontant() {
        return montant;
    }

    public void setMontant(Double montant) {
        this.montant = montant;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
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

