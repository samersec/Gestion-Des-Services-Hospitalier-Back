package com.example.server.service;

import com.example.server.model.Appointment;
import com.example.server.model.AppointmentNote;
import com.example.server.model.DoctorPatient;
import com.example.server.model.User;
import com.example.server.repository.AppointmentRepository;
import com.example.server.repository.DoctorPatientRepository;
import com.example.server.repository.UserRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class AppointmentService {
    private static final Logger logger = LoggerFactory.getLogger(AppointmentService.class);

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DoctorPatientRepository doctorPatientRepository;

    /**
     * Create an appointment by a patient
     * @param appointment - The appointment to create
     * @return Created appointment
     * @throws RuntimeException if validation fails
     */
    public Appointment createAppointmentByPatient(Appointment appointment) {
        logger.info("Creating appointment by patient: patientId={}, medecinId={}, date={}, heure={}", 
            appointment.getPatientId(), appointment.getMedecinId(), appointment.getDate(), appointment.getHeure());

        // Validate patient exists and has patient role
        validateUser(appointment.getPatientId(), "patient", "Patient");

        // Validate medecin exists and has medecin role
        validateUser(appointment.getMedecinId(), "medecin", "Médecin");

        // Check for conflict
        checkConflict(appointment.getMedecinId(), appointment.getDate(), appointment.getHeure(), null);

        // Set default status if not provided
        if (appointment.getStatut() == null || appointment.getStatut().isEmpty()) {
            appointment.setStatut("en_attente");
        }

        // Set creation date
        appointment.setDateCreation(new Date());
        appointment.setDateModification(new Date());

        Appointment savedAppointment = appointmentRepository.save(appointment);
        logger.info("Appointment created successfully with ID: {}", savedAppointment.getId());
        
        return savedAppointment;
    }

    /**
     * Create an appointment by a medecin for a selected patient
     * @param appointment - The appointment to create
     * @return Created appointment
     * @throws RuntimeException if validation fails
     */
    public Appointment createAppointmentByMedecin(Appointment appointment) {
        logger.info("Creating appointment by medecin: patientId={}, medecinId={}, date={}, heure={}", 
            appointment.getPatientId(), appointment.getMedecinId(), appointment.getDate(), appointment.getHeure());

        // Validate patient exists and has patient role
        validateUser(appointment.getPatientId(), "patient", "Patient");

        // Validate medecin exists and has medecin role
        validateUser(appointment.getMedecinId(), "medecin", "Médecin");

        // Check for conflict
        checkConflict(appointment.getMedecinId(), appointment.getDate(), appointment.getHeure(), null);

        // Set default status if not provided
        if (appointment.getStatut() == null || appointment.getStatut().isEmpty()) {
            appointment.setStatut("confirme"); // Medecin creates are usually confirmed
        }

        // Set creation date
        appointment.setDateCreation(new Date());
        appointment.setDateModification(new Date());

        Appointment savedAppointment = appointmentRepository.save(appointment);
        logger.info("Appointment created successfully by medecin with ID: {}", savedAppointment.getId());
        
        return savedAppointment;
    }

    /**
     * Get all appointments for a medecin
     * @param medecinId - The ID of the medecin
     * @return List of appointments
     */
    public List<Appointment> getAppointmentsByMedecin(String medecinId) {
        logger.info("Fetching appointments for medecin: {}", medecinId);
        List<Appointment> appointments = appointmentRepository.findByMedecinId(medecinId);
        logger.info("Found {} appointments for medecin {}", appointments.size(), medecinId);
        return appointments;
    }

    /**
     * Get appointment history for a medecin (ordered by date descending)
     * @param medecinId - The ID of the medecin
     * @return List of appointments ordered by date descending
     */
    public List<Appointment> getAppointmentHistoryByMedecin(String medecinId) {
        logger.info("Fetching appointment history for medecin: {}", medecinId);
        List<Appointment> appointments = appointmentRepository.findByMedecinIdOrderByDateDesc(medecinId);
        logger.info("Found {} appointments in history for medecin {}", appointments.size(), medecinId);
        return appointments;
    }

    /**
     * Get all appointments for a patient
     * @param patientId - The ID of the patient
     * @return List of appointments
     */
    public List<Appointment> getAppointmentsByPatient(String patientId) {
        logger.info("Fetching appointments for patient: {}", patientId);
        List<Appointment> appointments = appointmentRepository.findByPatientId(patientId);
        logger.info("Found {} appointments for patient {}", appointments.size(), patientId);
        return appointments;
    }

    /**
     * Update appointment status
     * @param appointmentId - The ID of the appointment
     * @param newStatut - The new status
     * @return Updated appointment
     * @throws RuntimeException if appointment not found
     */
    public Appointment updateAppointmentStatus(String appointmentId, String newStatut) {
        logger.info("Updating appointment status: appointmentId={}, newStatut={}", appointmentId, newStatut);

        Optional<Appointment> appointmentOpt = appointmentRepository.findById(appointmentId);
        if (appointmentOpt.isEmpty()) {
            logger.error("Appointment not found with ID: {}", appointmentId);
            throw new RuntimeException("Appointment not found with ID: " + appointmentId);
        }

        Appointment appointment = appointmentOpt.get();
        String oldStatus = appointment.getStatut();
        
        // Validate status value
        if (!isValidStatus(newStatut)) {
            logger.error("Invalid status: {}", newStatut);
            throw new RuntimeException("Invalid status: " + newStatut + ". Valid statuses are: en_attente, confirme, annule, termine");
        }

        appointment.setStatut(newStatut);
        appointment.setDateModification(new Date());

        Appointment updatedAppointment = appointmentRepository.save(appointment);
        logger.info("Appointment status updated successfully");

        // If the appointment has been marked as finished, ensure the patient is linked to the doctor
        if (!"termine".equals(oldStatus) && "termine".equals(newStatut)) {
            try {
                linkDoctorAndPatient(updatedAppointment.getMedecinId(), updatedAppointment.getPatientId());
            } catch (Exception e) {
                // Do not fail the status update if the link creation fails, just log it
                logger.error("Failed to link doctor and patient after appointment completion", e);
            }
        }
        
        return updatedAppointment;
    }

    /**
     * Update appointment details (date, time, motif, notes) if still pending (en_attente).
     */
    public Appointment updateAppointmentDetails(String appointmentId, Appointment updates) {
        logger.info("Updating appointment details: appointmentId={}", appointmentId);

        Optional<Appointment> appointmentOpt = appointmentRepository.findById(appointmentId);
        if (appointmentOpt.isEmpty()) {
            logger.error("Appointment not found with ID: {}", appointmentId);
            throw new RuntimeException("Appointment not found with ID: " + appointmentId);
        }

        Appointment appointment = appointmentOpt.get();

        if (!"en_attente".equals(appointment.getStatut())) {
            throw new RuntimeException("Seuls les rendez-vous en attente peuvent être modifiés");
        }

        boolean hasChanges = false;

        // Date & Heure updates require conflict checking
        if (updates.getDate() != null && !updates.getDate().isEmpty()
                && !updates.getDate().equals(appointment.getDate())) {
            appointment.setDate(updates.getDate());
            hasChanges = true;
        }

        if (updates.getHeure() != null && !updates.getHeure().isEmpty()
                && !updates.getHeure().equals(appointment.getHeure())) {
            appointment.setHeure(updates.getHeure());
            hasChanges = true;
        }

        if (updates.getMotif() != null && !updates.getMotif().isEmpty()
                && !updates.getMotif().equals(appointment.getMotif())) {
            appointment.setMotif(updates.getMotif());
            hasChanges = true;
        }

        if (updates.getNotes() != null && !updates.getNotes().equals(appointment.getNotes())) {
            appointment.setNotes(updates.getNotes());
            hasChanges = true;
        }

        if (!hasChanges) {
            logger.info("No changes detected for appointment {}", appointmentId);
            return appointment;
        }

        // Re-check conflicts if date or time changed
        checkConflict(appointment.getMedecinId(), appointment.getDate(), appointment.getHeure(), appointment.getId());

        appointment.setDateModification(new Date());
        Appointment saved = appointmentRepository.save(appointment);
        logger.info("Appointment details updated successfully");
        return saved;
    }

    /**
     * Ensure a DoctorPatient link exists between a doctor and a patient.
     * If it already exists, only the last consultation date is updated.
     */
    private void linkDoctorAndPatient(String medecinId, String patientId) {
        if (medecinId == null || medecinId.isEmpty() || patientId == null || patientId.isEmpty()) {
            return;
        }

        logger.info("Linking doctor {} with patient {} in DoctorPatient collection", medecinId, patientId);

        Date now = new Date();
        doctorPatientRepository.findByMedecinIdAndPatientId(medecinId, patientId)
                .ifPresentOrElse(existingLink -> {
                    existingLink.setLastConsultationDate(now);
                    doctorPatientRepository.save(existingLink);
                }, () -> {
                    DoctorPatient newLink = new DoctorPatient(medecinId, patientId);
                    newLink.setFirstConsultationDate(now);
                    newLink.setLastConsultationDate(now);
                    doctorPatientRepository.save(newLink);
                });
    }

    /**
     * Delete an appointment permanently.
     */
    public void deleteAppointment(String appointmentId) {
        logger.info("Deleting appointment with ID: {}", appointmentId);
        if (!appointmentRepository.existsById(appointmentId)) {
            throw new RuntimeException("Appointment not found with ID: " + appointmentId);
        }
        appointmentRepository.deleteById(appointmentId);
        logger.info("Appointment {} deleted successfully", appointmentId);
    }

    /**
     * Add a note to an appointment.
     */
    public AppointmentNote addNoteToAppointment(String appointmentId, AppointmentNote note) {
        logger.info("Adding note to appointment {}", appointmentId);

        if (note == null || note.getMessage() == null || note.getMessage().trim().isEmpty()) {
            throw new RuntimeException("Le message de la note est requis");
        }

        Optional<Appointment> appointmentOpt = appointmentRepository.findById(appointmentId);
        if (appointmentOpt.isEmpty()) {
            throw new RuntimeException("Appointment not found with ID: " + appointmentId);
        }

        Appointment appointment = appointmentOpt.get();
        List<AppointmentNote> notesHistory = appointment.getNotesHistory();

        // Regenerate note metadata if missing
        if (note.getId() == null || note.getId().isEmpty()) {
            note.setId(new ObjectId().toString());
        }
        if (note.getCreatedAt() == null) {
            note.setCreatedAt(new Date());
        }

        notesHistory.add(note);
        appointment.setNotesHistory(notesHistory);
        appointment.setDateModification(new Date());
        appointmentRepository.save(appointment);

        return note;
    }

    /**
     * Validate that a user exists and has the correct role
     * @param userId - The user ID to validate
     * @param expectedRole - The expected role
     * @param userType - The user type for error message
     * @throws RuntimeException if validation fails
     */
    private void validateUser(String userId, String expectedRole, String userType) {
        if (userId == null || userId.isEmpty()) {
            throw new RuntimeException(userType + " ID is required");
        }

        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            logger.error("{} not found with ID: {}", userType, userId);
            throw new RuntimeException(userType + " not found with ID: " + userId);
        }

        User user = userOpt.get();
        if (!expectedRole.equalsIgnoreCase(user.getRole())) {
            logger.error("User {} does not have role {}. Current role: {}", userId, expectedRole, user.getRole());
            throw new RuntimeException("User does not have the role: " + expectedRole);
        }

        if (user.isBlocked()) {
            logger.error("{} is blocked: {}", userType, userId);
            throw new RuntimeException(userType + " is blocked");
        }
    }

    /**
     * Check for appointment conflict (same medecin, date, and heure)
     * @param medecinId - The medecin ID
     * @param date - The appointment date
     * @param heure - The appointment time
     * @param excludeAppointmentId - Appointment ID to exclude from conflict check (for updates)
     * @throws RuntimeException if conflict exists
     */
    private void checkConflict(String medecinId, String date, String heure, String excludeAppointmentId) {
        Optional<Appointment> conflictOpt = appointmentRepository.findByMedecinIdAndDateAndHeure(medecinId, date, heure);
        
        if (conflictOpt.isPresent()) {
            Appointment conflict = conflictOpt.get();
            
            // If updating, exclude the current appointment from conflict check
            if (excludeAppointmentId != null && excludeAppointmentId.equals(conflict.getId())) {
                return; // No conflict, it's the same appointment
            }

            // Check if the conflicting appointment is not cancelled
            if (!"annule".equals(conflict.getStatut())) {
                logger.error("Conflict detected: Medecin {} already has an appointment on {} at {}", medecinId, date, heure);
                throw new RuntimeException("Le médecin a déjà un rendez-vous à cette date et heure");
            }
        }
    }

    /**
     * Validate appointment status value
     * @param statut - The status to validate
     * @return true if valid, false otherwise
     */
    private boolean isValidStatus(String statut) {
        return statut != null && (
            statut.equals("en_attente") ||
            statut.equals("confirme") ||
            statut.equals("annule") ||
            statut.equals("termine")
        );
    }

    /**
     * Get appointment by ID
     * @param appointmentId - The appointment ID
     * @return Appointment
     * @throws RuntimeException if not found
     */
    public Appointment getAppointmentById(String appointmentId) {
        logger.info("Fetching appointment with ID: {}", appointmentId);
        Optional<Appointment> appointmentOpt = appointmentRepository.findById(appointmentId);
        if (appointmentOpt.isEmpty()) {
            logger.error("Appointment not found with ID: {}", appointmentId);
            throw new RuntimeException("Appointment not found with ID: " + appointmentId);
        }
        return appointmentOpt.get();
    }

    /**
     * Get the next upcoming appointment for a patient
     * @param patientId - The ID of the patient
     * @return Optional Appointment (the next appointment, or empty if none)
     */
    public Optional<Appointment> getNextAppointmentByPatient(String patientId) {
        logger.info("Fetching next appointment for patient: {}", patientId);
        
        // Get all appointments for patient, ordered by date and time ascending
        List<Appointment> appointments = appointmentRepository.findByPatientIdOrderByDateAscHeureAsc(patientId);
        
        // Filter to get only upcoming appointments (not cancelled, not completed, date >= today)
        String today = java.time.LocalDate.now().toString();
        Optional<Appointment> nextAppointment = appointments.stream()
            .filter(apt -> {
                // Exclude cancelled and completed appointments
                String statut = apt.getStatut();
                if (statut == null || statut.equals("annule") || statut.equals("termine")) {
                    return false;
                }
                
                // Compare dates (YYYY-MM-DD format)
                String aptDate = apt.getDate();
                if (aptDate == null) return false;
                
                // If date is today, check if time hasn't passed
                if (aptDate.equals(today)) {
                    String aptHeure = apt.getHeure();
                    if (aptHeure == null) return true; // If no time, include it
                    
                    // Compare time with current time
                    try {
                        java.time.LocalTime aptTime = java.time.LocalTime.parse(aptHeure);
                        java.time.LocalTime now = java.time.LocalTime.now();
                        return aptTime.isAfter(now) || aptTime.equals(now);
                    } catch (Exception e) {
                        return true; // If parsing fails, include it
                    }
                }
                
                // Compare dates
                return aptDate.compareTo(today) >= 0;
            })
            .findFirst();
        
        if (nextAppointment.isPresent()) {
            logger.info("Found next appointment for patient {}: appointmentId={}, date={}, heure={}", 
                patientId, nextAppointment.get().getId(), nextAppointment.get().getDate(), nextAppointment.get().getHeure());
        } else {
            logger.info("No upcoming appointment found for patient: {}", patientId);
        }
        
        return nextAppointment;
    }
}