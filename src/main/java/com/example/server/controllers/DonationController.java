package com.example.server.controllers;

import com.example.server.model.Donation;
import com.example.server.service.DonationService;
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
@RequestMapping("/api/donations")
public class DonationController {
    private static final Logger logger = LoggerFactory.getLogger(DonationController.class);

    @Autowired
    private DonationService donationService;

    /**
     * Create a new donation
     * POST /api/donations
     */
    @PostMapping
    public ResponseEntity<?> createDonation(@RequestBody Donation donation) {
        Map<String, Object> response = new HashMap<>();
        try {
            logger.info("Creating donation: donateurId={}, type={}", 
                donation.getDonateurId(), donation.getType());
            
            Donation createdDonation = donationService.createDonation(donation);
            
            response.put("message", "Don enregistré avec succès. Merci pour votre générosité !");
            response.put("type", "success");
            response.put("donation", createdDonation);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            logger.error("Error creating donation: {}", e.getMessage());
            response.put("message", e.getMessage());
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("Unexpected error creating donation", e);
            response.put("message", "Erreur lors de l'enregistrement du don: " + e.getMessage());
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get all donations by donateur ID
     * GET /api/donations/donateur/{donateurId}
     */
    @GetMapping("/donateur/{donateurId}")
    public ResponseEntity<?> getDonationsByDonateur(@PathVariable String donateurId) {
        Map<String, Object> response = new HashMap<>();
        try {
            logger.info("Fetching donations for donateur: {}", donateurId);
            
            List<Donation> donations = donationService.getDonationsByDonateur(donateurId);
            
            response.put("message", "Dons récupérés avec succès");
            response.put("type", "success");
            response.put("data", donations);
            response.put("count", donations.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error fetching donations for donateur: {}", e.getMessage(), e);
            response.put("message", "Erreur lors de la récupération des dons: " + e.getMessage());
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get all donations (admin only)
     * GET /api/donations
     */
    @GetMapping
    public ResponseEntity<?> getAllDonations() {
        Map<String, Object> response = new HashMap<>();
        try {
            logger.info("Fetching all donations");
            
            List<Donation> donations = donationService.getAllDonations();
            
            response.put("message", "Tous les dons récupérés avec succès");
            response.put("type", "success");
            response.put("data", donations);
            response.put("count", donations.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error fetching all donations: {}", e.getMessage(), e);
            response.put("message", "Erreur lors de la récupération des dons: " + e.getMessage());
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get donation by ID
     * GET /api/donations/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getDonationById(@PathVariable String id) {
        Map<String, Object> response = new HashMap<>();
        try {
            logger.info("Fetching donation by ID: {}", id);
            
            return donationService.getDonationById(id)
                .map(donation -> {
                    response.put("message", "Don récupéré avec succès");
                    response.put("type", "success");
                    response.put("donation", donation);
                    return ResponseEntity.ok(response);
                })
                .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            logger.error("Error fetching donation by ID: {}", e.getMessage(), e);
            response.put("message", "Erreur lors de la récupération du don: " + e.getMessage());
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Update donation status
     * PUT /api/donations/{id}/status
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateDonationStatus(@PathVariable String id, @RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            String statut = request.get("statut");
            if (statut == null || statut.isEmpty()) {
                response.put("message", "Le statut est requis");
                response.put("type", "error");
                return ResponseEntity.badRequest().body(response);
            }

            logger.info("Updating donation status: id={}, statut={}", id, statut);
            
            Donation updatedDonation = donationService.updateDonationStatus(id, statut);
            
            response.put("message", "Statut du don mis à jour avec succès");
            response.put("type", "success");
            response.put("donation", updatedDonation);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            logger.error("Error updating donation status: {}", e.getMessage());
            response.put("message", e.getMessage());
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("Unexpected error updating donation status", e);
            response.put("message", "Erreur lors de la mise à jour du statut: " + e.getMessage());
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Delete a donation
     * DELETE /api/donations/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDonation(@PathVariable String id) {
        Map<String, Object> response = new HashMap<>();
        try {
            logger.info("Deleting donation: {}", id);
            
            donationService.deleteDonation(id);
            
            response.put("message", "Don supprimé avec succès");
            response.put("type", "success");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            logger.error("Error deleting donation: {}", e.getMessage());
            response.put("message", e.getMessage());
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("Unexpected error deleting donation", e);
            response.put("message", "Erreur lors de la suppression du don: " + e.getMessage());
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        }
    }
}

