package com.example.server.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Date;

/**
 * Medical Document entity for patient medical records.
 * Stored in MongoDB collection "medical_documents"
 */
@Document(collection = "medical_documents")
public class MedicalDocument {
    @Id
    private String id;

    @NotBlank
    private String titre;

    @NotBlank
    private String type; // ordonnance, analyse, rapport, autre

    @NotBlank
    private String urlFichier; // Path to the file

    @NotNull
    private Date dateUpload;

    @Indexed
    @NotBlank
    private String patientId; // Patient who owns this document

    @Indexed
    @NotBlank
    private String medecinId; // Doctor who uploaded this document

    private String description; // Optional description

    // Constructor
    public MedicalDocument() {
        this.dateUpload = new Date();
    }

    public MedicalDocument(String titre, String type, String urlFichier, String patientId, String medecinId, String description) {
        this.titre = titre;
        this.type = type;
        this.urlFichier = urlFichier;
        this.patientId = patientId;
        this.medecinId = medecinId;
        this.description = description;
        this.dateUpload = new Date();
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getUrlFichier() {
        return urlFichier;
    }

    public void setUrlFichier(String urlFichier) {
        this.urlFichier = urlFichier;
    }

    public Date getDateUpload() {
        return dateUpload;
    }

    public void setDateUpload(Date dateUpload) {
        this.dateUpload = dateUpload;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "MedicalDocument{" +
                "id='" + id + '\'' +
                ", titre='" + titre + '\'' +
                ", type='" + type + '\'' +
                ", urlFichier='" + urlFichier + '\'' +
                ", dateUpload=" + dateUpload +
                ", patientId='" + patientId + '\'' +
                ", medecinId='" + medecinId + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}

