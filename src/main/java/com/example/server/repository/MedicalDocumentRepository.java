package com.example.server.repository;

import com.example.server.model.MedicalDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Repository interface for MedicalDocument entity.
 */
@Repository
public interface MedicalDocumentRepository extends MongoRepository<MedicalDocument, String> {

    /**
     * Find all medical documents by patient ID
     * @param patientId the patient ID
     * @return List of medical documents for the patient
     */
    List<MedicalDocument> findByPatientIdOrderByDateUploadDesc(String patientId);

    /**
     * Find all medical documents by doctor ID
     * @param medecinId the doctor ID
     * @return List of medical documents uploaded by the doctor
     */
    List<MedicalDocument> findByMedecinIdOrderByDateUploadDesc(String medecinId);

    /**
     * Find all medical documents by patient ID and doctor ID
     * @param patientId the patient ID
     * @param medecinId the doctor ID
     * @return List of medical documents for the patient uploaded by the doctor
     */
    List<MedicalDocument> findByPatientIdAndMedecinIdOrderByDateUploadDesc(String patientId, String medecinId);

    /**
     * Find medical documents by patient ID and type
     * @param patientId the patient ID
     * @param type the document type
     * @return List of medical documents of the specified type for the patient
     */
    List<MedicalDocument> findByPatientIdAndTypeOrderByDateUploadDesc(String patientId, String type);
}

