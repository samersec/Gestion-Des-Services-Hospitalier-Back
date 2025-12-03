package com.example.server.service;

import com.example.server.model.MedicalDocument;
import com.example.server.repository.MedicalDocumentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Service layer for MedicalDocument entity.
 */
@Service
public class MedicalDocumentService {
    private static final Logger logger = LoggerFactory.getLogger(MedicalDocumentService.class);

    @Autowired
    private MedicalDocumentRepository medicalDocumentRepository;

    /**
     * Create a new medical document
     * @param document the medical document to create
     * @return the created medical document
     */
    public MedicalDocument createMedicalDocument(MedicalDocument document) {
        logger.info("Creating medical document for patient: {}, doctor: {}, type: {}", 
            document.getPatientId(), document.getMedecinId(), document.getType());
        MedicalDocument savedDocument = medicalDocumentRepository.save(document);
        logger.info("Medical document created successfully with ID: {}", savedDocument.getId());
        return savedDocument;
    }

    /**
     * Get all medical documents for a patient
     * @param patientId the patient ID
     * @return List of medical documents
     */
    public List<MedicalDocument> getMedicalDocumentsByPatient(String patientId) {
        logger.info("Fetching medical documents for patient: {}", patientId);
        List<MedicalDocument> documents = medicalDocumentRepository.findByPatientIdOrderByDateUploadDesc(patientId);
        logger.info("Found {} medical documents for patient {}", documents.size(), patientId);
        return documents;
    }

    /**
     * Get all medical documents uploaded by a doctor
     * @param medecinId the doctor ID
     * @return List of medical documents
     */
    public List<MedicalDocument> getMedicalDocumentsByMedecin(String medecinId) {
        logger.info("Fetching medical documents for doctor: {}", medecinId);
        List<MedicalDocument> documents = medicalDocumentRepository.findByMedecinIdOrderByDateUploadDesc(medecinId);
        logger.info("Found {} medical documents for doctor {}", documents.size(), medecinId);
        return documents;
    }

    /**
     * Get medical documents for a patient uploaded by a specific doctor
     * @param patientId the patient ID
     * @param medecinId the doctor ID
     * @return List of medical documents
     */
    public List<MedicalDocument> getMedicalDocumentsByPatientAndMedecin(String patientId, String medecinId) {
        logger.info("Fetching medical documents for patient: {} and doctor: {}", patientId, medecinId);
        List<MedicalDocument> documents = medicalDocumentRepository.findByPatientIdAndMedecinIdOrderByDateUploadDesc(patientId, medecinId);
        logger.info("Found {} medical documents", documents.size());
        return documents;
    }

    /**
     * Get medical document by ID
     * @param id the document ID
     * @return Optional containing the document if found
     */
    public MedicalDocument getMedicalDocumentById(String id) {
        logger.info("Fetching medical document with ID: {}", id);
        return medicalDocumentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Medical document not found with ID: " + id));
    }

    /**
     * Delete a medical document
     * @param id the document ID
     */
    public void deleteMedicalDocument(String id) {
        logger.info("Deleting medical document: {}", id);
        medicalDocumentRepository.deleteById(id);
        logger.info("Medical document deleted: {}", id);
    }
}

