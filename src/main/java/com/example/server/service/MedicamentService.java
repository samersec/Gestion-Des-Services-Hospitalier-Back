package com.example.server.service;

import com.example.server.model.Medicament;
import com.example.server.repository.MedicamentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service layer for Medicament entity.
 * Handles all business logic for medication management.
 */
@Service
public class MedicamentService {
    private static final Logger logger = LoggerFactory.getLogger(MedicamentService.class);

    @Autowired
    private MedicamentRepository medicamentRepository;

    /**
     * Retrieve all medicaments from the database
     * @return List of all medicaments
     */
    public List<Medicament> getAllMedicaments() {
        logger.info("Fetching all medicaments from database");
        List<Medicament> medicaments = medicamentRepository.findAll();
        logger.info("Found {} medicaments", medicaments.size());
        return medicaments;
    }

    /**
     * Retrieve a medicament by its ID
     * @param id the medicament ID
     * @return Optional containing the medicament if found
     */
    public Optional<Medicament> getMedicamentById(String id) {
        logger.info("Fetching medicament with ID: {}", id);
        Optional<Medicament> medicament = medicamentRepository.findById(id);
        if (medicament.isPresent()) {
            logger.info("Medicament found: {}", medicament.get().getName());
        } else {
            logger.warn("Medicament not found with ID: {}", id);
        }
        return medicament;
    }

    /**
     * Search medicaments by name (case-insensitive, partial match)
     * @param name the medication name to search for
     * @return List of medicaments matching the search criteria
     */
    public List<Medicament> searchMedicamentByName(String name) {
        logger.info("Searching medicaments by name: {}", name);
        List<Medicament> results = medicamentRepository.findByNameIgnoreCaseContaining(name);
        logger.info("Found {} medicaments matching name: {}", results.size(), name);
        return results;
    }

    /**
     * Find medicaments by category
     * @param category the category to filter by
     * @return List of medicaments in the specified category
     */
    public List<Medicament> getMedicamentsByCategory(String category) {
        logger.info("Fetching medicaments by category: {}", category);
        List<Medicament> medicaments = medicamentRepository.findByNameIgnoreCaseContaining(category);
        logger.info("Found {} medicaments matching category keyword: {}", medicaments.size(), category);
        return medicaments;
    }

    /**
     * Create a new medicament
     * @param medicament the medicament to create
     * @return the created medicament with generated ID
     */
    public Medicament createMedicament(Medicament medicament) {
        logger.info("Creating new medicament: {}", medicament.getName());
        medicament.setCreatedAt(LocalDateTime.now());
        medicament.setUpdatedAt(LocalDateTime.now());
        Medicament savedMedicament = medicamentRepository.save(medicament);
        logger.info("Medicament created successfully with ID: {}", savedMedicament.getId());
        return savedMedicament;
    }

    /**
     * Update an existing medicament
     * @param id the medicament ID
     * @param medicamentDetails the updated medicament details
     * @return the updated medicament
     * @throws RuntimeException if medicament not found
     */
    public Medicament updateMedicament(String id, Medicament medicamentDetails) {
        logger.info("Updating medicament with ID: {}", id);
        
        Optional<Medicament> medicamentOpt = medicamentRepository.findById(id);
        if (medicamentOpt.isEmpty()) {
            logger.error("Medicament not found with ID: {}", id);
            throw new RuntimeException("Medicament not found with ID: " + id);
        }

        Medicament medicament = medicamentOpt.get();
        
        if (medicamentDetails.getName() != null && !medicamentDetails.getName().isEmpty()) {
            medicament.setName(medicamentDetails.getName());
        }
        if (medicamentDetails.getQuantity() != null) {
            medicament.setQuantity(medicamentDetails.getQuantity());
        }
        if (medicamentDetails.getDescription() != null && !medicamentDetails.getDescription().isEmpty()) {
            medicament.setDescription(medicamentDetails.getDescription());
        }
        if (medicamentDetails.getPrice() != null) {
            medicament.setPrice(medicamentDetails.getPrice());
        }
        if (medicamentDetails.getAlertThreshold() != null) {
            medicament.setAlertThreshold(medicamentDetails.getAlertThreshold());
        }
        
        medicament.setUpdatedAt(LocalDateTime.now());
        Medicament updatedMedicament = medicamentRepository.save(medicament);
        logger.info("Medicament updated successfully with ID: {}", id);
        return updatedMedicament;
    }

    /**
     * Delete a medicament by its ID
     * @param id the medicament ID
     * @throws RuntimeException if medicament not found
     */
    public void deleteMedicament(String id) {
        logger.info("Deleting medicament with ID: {}", id);
        
        Optional<Medicament> medicamentOpt = medicamentRepository.findById(id);
        if (medicamentOpt.isEmpty()) {
            logger.error("Medicament not found with ID: {}", id);
            throw new RuntimeException("Medicament not found with ID: " + id);
        }

        medicamentRepository.deleteById(id);
        logger.info("Medicament deleted successfully with ID: {}", id);
    }

    /**
     * Get medicaments with low stock
     * @param threshold the maximum quantity to consider as low stock
     * @return List of medicaments with quantity <= threshold
     */
    public List<Medicament> getLowStockMedicaments(Integer threshold) {
        logger.info("Fetching low stock medicaments with threshold: {}", threshold);
        List<Medicament> lowStockMedicaments = medicamentRepository.findByQuantityLessThanEqual(threshold);
        logger.info("Found {} medicaments with low stock", lowStockMedicaments.size());
        return lowStockMedicaments;
    }

    /**
     * Get all medicaments sorted by quantity (ascending)
     * @return List of medicaments sorted by quantity
     */
    public List<Medicament> getMedicamentsSortedByQuantity() {
        logger.info("Fetching medicaments sorted by quantity");
        return medicamentRepository.findAllByOrderByQuantityAsc();
    }

    /**
     * Update medicament quantity
     * @param id the medicament ID
     * @param newQuantity the new quantity value
     * @return the updated medicament
     * @throws RuntimeException if medicament not found
     */
    public Medicament updateQuantity(String id, Integer newQuantity) {
        logger.info("Updating quantity for medicament with ID: {}", id);
        
        Optional<Medicament> medicamentOpt = medicamentRepository.findById(id);
        if (medicamentOpt.isEmpty()) {
            logger.error("Medicament not found with ID: {}", id);
            throw new RuntimeException("Medicament not found with ID: " + id);
        }

        Medicament medicament = medicamentOpt.get();
        medicament.setQuantity(newQuantity);
        medicament.setUpdatedAt(LocalDateTime.now());
        Medicament updatedMedicament = medicamentRepository.save(medicament);
        logger.info("Quantity updated to {} for medicament with ID: {}", newQuantity, id);
        return updatedMedicament;
    }

    /**
     * Count total medicaments in inventory
     * @return total count of medicaments
     */
    public long countMedicaments() {
        long count = medicamentRepository.count();
        logger.info("Total medicaments in inventory: {}", count);
        return count;
    }

    /**
     * Delete all medicaments (use with caution!)
     */
    public void deleteAllMedicaments() {
        logger.warn("Deleting all medicaments - this is a destructive operation!");
        medicamentRepository.deleteAll();
        logger.warn("All medicaments have been deleted");
    }

    /**
     * Archive a medicament (soft delete)
     * @param id the medicament ID
     * @return the archived medicament
     * @throws RuntimeException if medicament not found
     */
    public Medicament archiveMedicament(String id) {
        logger.info("Archiving medicament with ID: {}", id);
        
        Optional<Medicament> medicamentOpt = medicamentRepository.findById(id);
        if (medicamentOpt.isEmpty()) {
            logger.error("Medicament not found with ID: {}", id);
            throw new RuntimeException("Medicament not found with ID: " + id);
        }

        Medicament medicament = medicamentOpt.get();
        medicament.setArchived(true);
        medicament.setUpdatedAt(LocalDateTime.now());
        Medicament archivedMedicament = medicamentRepository.save(medicament);
        logger.info("Medicament archived successfully with ID: {}", id);
        return archivedMedicament;
    }

    /**
     * Restore an archived medicament
     * @param id the medicament ID
     * @return the restored medicament
     * @throws RuntimeException if medicament not found
     */
    public Medicament restoreMedicament(String id) {
        logger.info("Restoring medicament with ID: {}", id);
        
        Optional<Medicament> medicamentOpt = medicamentRepository.findById(id);
        if (medicamentOpt.isEmpty()) {
            logger.error("Medicament not found with ID: {}", id);
            throw new RuntimeException("Medicament not found with ID: " + id);
        }

        Medicament medicament = medicamentOpt.get();
        medicament.setArchived(false);
        medicament.setUpdatedAt(LocalDateTime.now());
        Medicament restoredMedicament = medicamentRepository.save(medicament);
        logger.info("Medicament restored successfully with ID: {}", id);
        return restoredMedicament;
    }

    /**
     * Get all archived medicaments
     * @return List of archived medicaments
     */
    public List<Medicament> getArchivedMedicaments() {
        logger.info("Fetching archived medicaments");
        List<Medicament> archivedMedicaments = medicamentRepository.findByArchivedTrue();
        logger.info("Found {} archived medicaments", archivedMedicaments.size());
        return archivedMedicaments;
    }
}
