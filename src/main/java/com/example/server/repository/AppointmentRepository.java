package com.example.server.repository;

import com.example.server.model.Appointment;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepository extends MongoRepository<Appointment, String> {
    
    // Find appointments by patient ID
    List<Appointment> findByPatientId(String patientId);
    
    // Find appointments by medecin ID
    List<Appointment> findByMedecinId(String medecinId);
    
    // Find appointments by medecin ID ordered by date descending (for history)
    List<Appointment> findByMedecinIdOrderByDateDesc(String medecinId);
    
    // Check for conflict: find if medecin already has appointment at same date and heure
    Optional<Appointment> findByMedecinIdAndDateAndHeure(String medecinId, String date, String heure);
    
    // Find appointments by medecin ID and date
    List<Appointment> findByMedecinIdAndDate(String medecinId, String date);
    
    // Find appointments by patient ID ordered by date descending
    List<Appointment> findByPatientIdOrderByDateDesc(String patientId);
    
    // Find appointments by patient ID ordered by date and time ascending
    List<Appointment> findByPatientIdOrderByDateAscHeureAsc(String patientId);
}

