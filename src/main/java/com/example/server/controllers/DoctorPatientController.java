package com.example.server.controllers;

import com.example.server.model.DoctorPatient;
import com.example.server.model.User;
import com.example.server.repository.DoctorPatientRepository;
import com.example.server.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@CrossOrigin(origins = { "http://localhost:5174",
        "http://localhost:5173", "http://localhost:8080" }, allowedHeaders = "*", allowCredentials = "true")
@RestController
@RequestMapping("/api/medecins")
public class DoctorPatientController {

    private static final Logger logger = LoggerFactory.getLogger(DoctorPatientController.class);

    @Autowired
    private DoctorPatientRepository doctorPatientRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Get the list of patients for a given doctor (based on completed appointments).
     * GET /api/medecins/{medecinId}/patients
     */
    @GetMapping("/{medecinId}/patients")
    public ResponseEntity<?> getPatientsForMedecin(@PathVariable String medecinId) {
        Map<String, Object> response = new HashMap<>();
        try {
            logger.info("Fetching patients for medecin: {}", medecinId);

            List<DoctorPatient> links = doctorPatientRepository.findByMedecinId(medecinId);
            if (links.isEmpty()) {
                response.put("message", "Aucun patient trouvé pour ce médecin");
                response.put("type", "success");
                response.put("patients", Collections.emptyList());
                return ResponseEntity.ok(response);
            }

            List<String> patientIds = links.stream()
                    .map(DoctorPatient::getPatientId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.toList());

            Iterable<User> patientsIterable = userRepository.findAllById(patientIds);
            List<User> patients = new ArrayList<>();
            patientsIterable.forEach(patients::add);

            response.put("message", "Patients récupérés avec succès");
            response.put("type", "success");
            response.put("patients", patients);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error fetching patients for medecin {}", medecinId, e);
            response.put("message", "Erreur lors de la récupération des patients: " + e.getMessage());
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        }
    }
}


