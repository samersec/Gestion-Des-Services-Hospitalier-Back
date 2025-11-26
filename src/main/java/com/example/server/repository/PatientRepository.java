package com.example.server.repository;
import java.util.Optional;

import com.example.server.model.Patient;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PatientRepository extends MongoRepository<Patient, String> {
    Optional<Patient> findById(String id);
}
