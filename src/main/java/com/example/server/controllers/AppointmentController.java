package com.example.server.controllers;

import com.example.server.model.Appointment;
import com.example.server.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = { "http://localhost:5174",
        "http://localhost:5173", "http://localhost:8080" }, allowedHeaders = "*", allowCredentials = "true")
@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {
    private static final Logger logger = LoggerFactory.getLogger(AppointmentController.class);

    @Autowired
    private AppointmentService appointmentService;

    /**
     * Create an appointment by a patient
     * POST /api/appointments
     */
    @PostMapping
    public ResponseEntity<?> createAppointmentByPatient(@RequestBody Appointment appointment) {
        Map<String, Object> response = new HashMap<>();
        try {
            logger.info("Creating appointment by patient: patientId={}, medecinId={}", 
                appointment.getPatientId(), appointment.getMedecinId());
            
            Appointment createdAppointment = appointmentService.createAppointmentByPatient(appointment);
            
            response.put("message", "Rendez-vous créé avec succès");
            response.put("type", "success");
            response.put("appointment", createdAppointment);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            logger.error("Error creating appointment: {}", e.getMessage());
            response.put("message", e.getMessage());
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("Unexpected error creating appointment", e);
            response.put("message", "Erreur lors de la création du rendez-vous: " + e.getMessage());
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Create an appointment by a medecin for a selected patient
     * POST /api/appointments/medecin
     */
    @PostMapping("/medecin")
    public ResponseEntity<?> createAppointmentByMedecin(@RequestBody Appointment appointment) {
        Map<String, Object> response = new HashMap<>();
        try {
            logger.info("Creating appointment by medecin: patientId={}, medecinId={}", 
                appointment.getPatientId(), appointment.getMedecinId());
            
            Appointment createdAppointment = appointmentService.createAppointmentByMedecin(appointment);
            
            response.put("message", "Rendez-vous créé avec succès");
            response.put("type", "success");
            response.put("appointment", createdAppointment);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            logger.error("Error creating appointment by medecin: {}", e.getMessage());
            response.put("message", e.getMessage());
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("Unexpected error creating appointment by medecin", e);
            response.put("message", "Erreur lors de la création du rendez-vous: " + e.getMessage());
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get all appointments for a medecin
     * GET /api/appointments/medecin/{medecinId}
     */
    @GetMapping("/medecin/{medecinId}")
    public ResponseEntity<?> getAppointmentsByMedecin(@PathVariable String medecinId) {
        Map<String, Object> response = new HashMap<>();
        try {
            logger.info("Fetching appointments for medecin: {}", medecinId);
            
            List<Appointment> appointments = appointmentService.getAppointmentsByMedecin(medecinId);
            
            response.put("message", "Rendez-vous récupérés avec succès");
            response.put("type", "success");
            response.put("appointments", appointments);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error fetching appointments for medecin: {}", e.getMessage(), e);
            response.put("message", "Erreur lors de la récupération des rendez-vous: " + e.getMessage());
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get appointment history for a medecin (ordered by date descending)
     * GET /api/appointments/medecin/{medecinId}/historique
     */
    @GetMapping("/medecin/{medecinId}/historique")
    public ResponseEntity<?> getAppointmentHistoryByMedecin(@PathVariable String medecinId) {
        Map<String, Object> response = new HashMap<>();
        try {
            logger.info("Fetching appointment history for medecin: {}", medecinId);
            
            List<Appointment> appointments = appointmentService.getAppointmentHistoryByMedecin(medecinId);
            
            response.put("message", "Historique récupéré avec succès");
            response.put("type", "success");
            response.put("appointments", appointments);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error fetching appointment history for medecin: {}", e.getMessage(), e);
            response.put("message", "Erreur lors de la récupération de l'historique: " + e.getMessage());
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get all appointments for a patient
     * GET /api/appointments/patient/{patientId}
     */
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<?> getAppointmentsByPatient(@PathVariable String patientId) {
        Map<String, Object> response = new HashMap<>();
        try {
            logger.info("Fetching appointments for patient: {}", patientId);
            
            List<Appointment> appointments = appointmentService.getAppointmentsByPatient(patientId);
            
            response.put("message", "Rendez-vous récupérés avec succès");
            response.put("type", "success");
            response.put("appointments", appointments);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error fetching appointments for patient: {}", e.getMessage(), e);
            response.put("message", "Erreur lors de la récupération des rendez-vous: " + e.getMessage());
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Update appointment status
     * PUT /api/appointments/{id}/statut
     */
    @PutMapping("/{id}/statut")
    public ResponseEntity<?> updateAppointmentStatus(
            @PathVariable String id,
            @RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            String newStatut = request.get("statut");
            if (newStatut == null || newStatut.isEmpty()) {
                response.put("message", "Le statut est requis");
                response.put("type", "error");
                return ResponseEntity.badRequest().body(response);
            }

            logger.info("Updating appointment status: appointmentId={}, newStatut={}", id, newStatut);
            
            Appointment updatedAppointment = appointmentService.updateAppointmentStatus(id, newStatut);
            
            response.put("message", "Statut mis à jour avec succès");
            response.put("type", "success");
            response.put("appointment", updatedAppointment);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            logger.error("Error updating appointment status: {}", e.getMessage());
            response.put("message", e.getMessage());
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("Unexpected error updating appointment status", e);
            response.put("message", "Erreur lors de la mise à jour du statut: " + e.getMessage());
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Update appointment details (date, heure, motif, notes) for appointments still pending.
     * PUT /api/appointments/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateAppointmentDetails(
            @PathVariable String id,
            @RequestBody Appointment updatedData) {
        Map<String, Object> response = new HashMap<>();
        try {
            logger.info("Updating appointment details for ID: {}", id);

            Appointment updatedAppointment = appointmentService.updateAppointmentDetails(id, updatedData);

            response.put("message", "Rendez-vous mis à jour avec succès");
            response.put("type", "success");
            response.put("appointment", updatedAppointment);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            logger.error("Error updating appointment details: {}", e.getMessage());
            response.put("message", e.getMessage());
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("Unexpected error updating appointment details", e);
            response.put("message", "Erreur lors de la mise à jour du rendez-vous: " + e.getMessage());
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get appointment by ID
     * GET /api/appointments/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getAppointmentById(@PathVariable String id) {
        Map<String, Object> response = new HashMap<>();
        try {
            logger.info("Fetching appointment with ID: {}", id);
            
            Appointment appointment = appointmentService.getAppointmentById(id);
            
            response.put("message", "Rendez-vous récupéré avec succès");
            response.put("type", "success");
            response.put("appointment", appointment);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            logger.error("Error fetching appointment: {}", e.getMessage());
            response.put("message", e.getMessage());
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("Unexpected error fetching appointment", e);
            response.put("message", "Erreur lors de la récupération du rendez-vous: " + e.getMessage());
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get the next upcoming appointment for a patient
     * GET /api/appointments/patient/{patientId}/next
     */
    @GetMapping("/patient/{patientId}/next")
    public ResponseEntity<?> getNextAppointmentByPatient(@PathVariable String patientId) {
        Map<String, Object> response = new HashMap<>();
        try {
            logger.info("Fetching next appointment for patient: {}", patientId);
            
            java.util.Optional<Appointment> nextAppointment = appointmentService.getNextAppointmentByPatient(patientId);
            
            if (nextAppointment.isPresent()) {
                response.put("message", "Prochain rendez-vous récupéré avec succès");
                response.put("type", "success");
                response.put("appointment", nextAppointment.get());
            } else {
                response.put("message", "Aucun rendez-vous à venir");
                response.put("type", "success");
                response.put("appointment", null);
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error fetching next appointment for patient: {}", e.getMessage(), e);
            response.put("message", "Erreur lors de la récupération du prochain rendez-vous: " + e.getMessage());
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Delete appointment
     * DELETE /api/appointments/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAppointment(@PathVariable String id) {
        Map<String, Object> response = new HashMap<>();
        try {
            logger.info("Deleting appointment with ID: {}", id);
            appointmentService.deleteAppointment(id);
            response.put("message", "Rendez-vous supprimé avec succès");
            response.put("type", "success");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            logger.error("Error deleting appointment: {}", e.getMessage());
            response.put("message", e.getMessage());
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("Unexpected error deleting appointment", e);
            response.put("message", "Erreur lors de la suppression du rendez-vous: " + e.getMessage());
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Add a note to an appointment
     * POST /api/appointments/{id}/notes
     */
    @PostMapping("/{id}/notes")
    public ResponseEntity<?> addAppointmentNote(
            @PathVariable String id,
            @RequestBody AppointmentNoteRequest request) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (request.getMessage() == null || request.getMessage().trim().isEmpty()) {
                response.put("message", "Le message est requis");
                response.put("type", "error");
                return ResponseEntity.badRequest().body(response);
            }

            if (request.getAuthorRole() == null ||
                (!request.getAuthorRole().equalsIgnoreCase("patient") &&
                    !request.getAuthorRole().equalsIgnoreCase("medecin"))) {
                response.put("message", "Le rôle de l'auteur doit être patient ou medecin");
                response.put("type", "error");
                return ResponseEntity.badRequest().body(response);
            }

            com.example.server.model.AppointmentNote note = new com.example.server.model.AppointmentNote();
            note.setAuthorId(request.getAuthorId());
            note.setAuthorRole(request.getAuthorRole().toLowerCase());
            note.setMessage(request.getMessage().trim());

            com.example.server.model.AppointmentNote savedNote = appointmentService.addNoteToAppointment(id, note);

            response.put("message", "Note ajoutée avec succès");
            response.put("type", "success");
            response.put("note", savedNote);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            logger.error("Error adding note to appointment: {}", e.getMessage());
            response.put("message", e.getMessage());
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("Unexpected error adding note to appointment", e);
            response.put("message", "Erreur lors de l'ajout de la note: " + e.getMessage());
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        }
    }

    static class AppointmentNoteRequest {
        private String message;
        private String authorId;
        private String authorRole;

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public String getAuthorId() {
            return authorId;
        }

        public void setAuthorId(String authorId) {
            this.authorId = authorId;
        }

        public String getAuthorRole() {
            return authorRole;
        }

        public void setAuthorRole(String authorRole) {
            this.authorRole = authorRole;
        }
    }
}