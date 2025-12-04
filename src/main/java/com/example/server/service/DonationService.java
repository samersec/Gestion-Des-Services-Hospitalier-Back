package com.example.server.service;

import com.example.server.model.Donation;
import com.example.server.model.User;
import com.example.server.repository.DonationRepository;
import com.example.server.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class DonationService {
    private static final Logger logger = LoggerFactory.getLogger(DonationService.class);

    @Autowired
    private DonationRepository donationRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Create a new donation
     * @param donation - The donation to create
     * @return Created donation
     * @throws RuntimeException if validation fails
     */
    public Donation createDonation(Donation donation) {
        logger.info("Creating donation: donateurId={}, type={}", 
            donation.getDonateurId(), donation.getType());

        // Validate donateur exists and has donateur role
        validateUser(donation.getDonateurId(), "donnateur", "Donateur");

        // Validate donation type
        if (donation.getType() == null || donation.getType().isEmpty()) {
            throw new RuntimeException("Le type de don est requis");
        }

        if (!donation.getType().equals("argent") && 
            !donation.getType().equals("materiel") && 
            !donation.getType().equals("sang")) {
            throw new RuntimeException("Type de don invalide. Types acceptés: argent, materiel, sang");
        }

        // Validate type-specific fields
        if (donation.getType().equals("argent")) {
            if (donation.getMontant() == null || donation.getMontant() <= 0) {
                throw new RuntimeException("Le montant est requis pour un don financier");
            }
        } else if (donation.getType().equals("materiel")) {
            if (donation.getDescription() == null || donation.getDescription().trim().isEmpty()) {
                throw new RuntimeException("La description est requise pour un don matériel");
            }
        } else if (donation.getType().equals("sang")) {
            if (donation.getDate() == null || donation.getDate().trim().isEmpty()) {
                throw new RuntimeException("La date est requise pour un don de sang");
            }
            if (donation.getHeure() == null || donation.getHeure().trim().isEmpty()) {
                throw new RuntimeException("L'heure est requise pour un don de sang");
            }
        }

        // Set default status if not provided
        if (donation.getStatut() == null || donation.getStatut().isEmpty()) {
            donation.setStatut("en_attente");
        }

        // Set creation date
        donation.setDateCreation(new Date());
        donation.setDateModification(new Date());

        return donationRepository.save(donation);
    }

    /**
     * Get all donations by donateur ID
     * @param donateurId - The donateur ID
     * @return List of donations
     */
    public List<Donation> getDonationsByDonateur(String donateurId) {
        logger.info("Fetching donations for donateur: {}", donateurId);
        return donationRepository.findByDonateurIdOrderByDateCreationDesc(donateurId);
    }

    /**
     * Get all donations
     * @return List of all donations
     */
    public List<Donation> getAllDonations() {
        logger.info("Fetching all donations");
        return donationRepository.findAll();
    }

    /**
     * Get donation by ID
     * @param id - The donation ID
     * @return Optional donation
     */
    public Optional<Donation> getDonationById(String id) {
        logger.info("Fetching donation by ID: {}", id);
        return donationRepository.findById(id);
    }

    /**
     * Update donation status
     * @param id - The donation ID
     * @param statut - The new status
     * @return Updated donation
     * @throws RuntimeException if donation not found
     */
    public Donation updateDonationStatus(String id, String statut) {
        logger.info("Updating donation status: id={}, statut={}", id, statut);
        
        Optional<Donation> donationOpt = donationRepository.findById(id);
        if (donationOpt.isEmpty()) {
            throw new RuntimeException("Donation introuvable");
        }

        Donation donation = donationOpt.get();
        donation.setStatut(statut);
        donation.setDateModification(new Date());

        return donationRepository.save(donation);
    }

    /**
     * Delete a donation
     * @param id - The donation ID
     * @throws RuntimeException if donation not found
     */
    public void deleteDonation(String id) {
        logger.info("Deleting donation: {}", id);
        
        if (!donationRepository.existsById(id)) {
            throw new RuntimeException("Donation introuvable");
        }

        donationRepository.deleteById(id);
    }

    /**
     * Validate user exists and has correct role
     */
    private void validateUser(String userId, String expectedRole, String roleLabel) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            throw new RuntimeException(roleLabel + " introuvable");
        }
        User user = userOpt.get();
        if (!expectedRole.equals(user.getRole())) {
            throw new RuntimeException("L'utilisateur n'est pas un " + roleLabel.toLowerCase());
        }
    }
}

