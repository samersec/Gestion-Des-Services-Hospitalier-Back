package com.example.server.repository;

import com.example.server.model.DoctorPatient;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorPatientRepository extends MongoRepository<DoctorPatient, String> {
    Optional<DoctorPatient> findByMedecinIdAndPatientId(String medecinId, String patientId);
    List<DoctorPatient> findByMedecinId(String medecinId);
}


