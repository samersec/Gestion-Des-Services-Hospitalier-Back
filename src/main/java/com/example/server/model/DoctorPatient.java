package com.example.server.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Document(collection = "DoctorPatient")
public class DoctorPatient {

    @Id
    private String id;

    private String medecinId;
    private String patientId;
    private Date firstConsultationDate;
    private Date lastConsultationDate;

    public DoctorPatient() {
    }

    public DoctorPatient(String medecinId, String patientId) {
        this.medecinId = medecinId;
        this.patientId = patientId;
        Date now = new Date();
        this.firstConsultationDate = now;
        this.lastConsultationDate = now;
    }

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

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public Date getFirstConsultationDate() {
        return firstConsultationDate;
    }

    public void setFirstConsultationDate(Date firstConsultationDate) {
        this.firstConsultationDate = firstConsultationDate;
    }

    public Date getLastConsultationDate() {
        return lastConsultationDate;
    }

    public void setLastConsultationDate(Date lastConsultationDate) {
        this.lastConsultationDate = lastConsultationDate;
    }
}


