package com.example.server.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.Date;

/**
 * Order entity representing a medication order from a doctor to the pharmacy.
 * Stored in MongoDB collection "orders"
 */
@Document(collection = "orders")
public class Order {
    @Id
    private String id;
    private String medecinId;
    private String medicationId;
    private String patientId; // Patient for whom the order is made (optional, can be null)
    private Integer quantite;
    private String date; // Format: YYYY-MM-DD
    private String statut; // en_attente, validee, refusee, livree, annulee
    private String urgence; // normale, urgente
    private Date dateCreation;
    private Date dateModification;

    // Constructor
    public Order() {
        this.statut = "en_attente";
        this.urgence = "normale";
        this.dateCreation = new Date();
        this.dateModification = new Date();
    }

    public Order(String medecinId, String medicationId, Integer quantite, String date, String urgence) {
        this.medecinId = medecinId;
        this.medicationId = medicationId;
        this.quantite = quantite;
        this.date = date;
        this.urgence = urgence;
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

    public String getMedecinId() {
        return medecinId;
    }

    public void setMedecinId(String medecinId) {
        this.medecinId = medecinId;
    }

    public String getMedicationId() {
        return medicationId;
    }

    public void setMedicationId(String medicationId) {
        this.medicationId = medicationId;
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public Integer getQuantite() {
        return quantite;
    }

    public void setQuantite(Integer quantite) {
        this.quantite = quantite;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
        this.dateModification = new Date();
    }

    public String getUrgence() {
        return urgence;
    }

    public void setUrgence(String urgence) {
        this.urgence = urgence;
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

    @Override
    public String toString() {
        return "Order{" +
                "id='" + id + '\'' +
                ", medecinId='" + medecinId + '\'' +
                ", medicationId='" + medicationId + '\'' +
                ", patientId='" + patientId + '\'' +
                ", quantite=" + quantite +
                ", date='" + date + '\'' +
                ", statut='" + statut + '\'' +
                ", urgence='" + urgence + '\'' +
                ", dateCreation=" + dateCreation +
                ", dateModification=" + dateModification +
                '}';
    }
}

