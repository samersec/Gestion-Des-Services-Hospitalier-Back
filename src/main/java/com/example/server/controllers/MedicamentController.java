package com.example.server.controllers;

import com.example.server.model.Medicament;
import com.example.server.service.MedicamentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * REST Controller for Medicament management.
 * All endpoints require ROLE_PHARMACIST authentication.
 * Base path: /api/medicaments
 */
@CrossOrigin(origins = { "http://localhost:5174", "http://localhost:5173", "http://localhost:8080" }, 
             allowedHeaders = "*", allowCredentials = "true")
@RestController
@RequestMapping("/api/medicaments")
public class MedicamentController {
    private static final Logger logger = LoggerFactory.getLogger(MedicamentController.class);

    @Autowired
    private MedicamentService medicamentService;

    /**
     * GET /api/medicaments
     * Retrieve all medicaments in the inventory
     * @return ResponseEntity containing list of all medicaments
     */
    @GetMapping
    public ResponseEntity<?> getAllMedicaments() {
        logger.info("Received request to fetch all medicaments");
        try {
            List<Medicament> medicaments = medicamentService.getAllMedicaments();
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Medicaments retrieved successfully");
            response.put("type", "success");
            response.put("count", medicaments.size());
            response.put("data", medicaments);
            logger.info("Successfully retrieved {} medicaments", medicaments.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error retrieving medicaments", e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error retrieving medicaments: " + e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * GET /api/medicaments/{id}
     * Retrieve a specific medicament by ID
     * @param id the medicament ID
     * @return ResponseEntity containing the medicament or error message
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getMedicamentById(@PathVariable String id) {
        logger.info("Received request to fetch medicament with ID: {}", id);
        try {
            Optional<Medicament> medicament = medicamentService.getMedicamentById(id);
            if (medicament.isPresent()) {
                Map<String, Object> response = new HashMap<>();
                response.put("message", "Medicament retrieved successfully");
                response.put("type", "success");
                response.put("data", medicament.get());
                return ResponseEntity.ok(response);
            } else {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("message", "Medicament not found with ID: " + id);
                errorResponse.put("type", "error");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
            }
        } catch (Exception e) {
            logger.error("Error retrieving medicament with ID: {}", id, e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error retrieving medicament: " + e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * GET /api/medicaments/search?name=...
     * Search medicaments by name (case-insensitive, partial match)
     * @param name the medication name to search for
     * @return ResponseEntity containing search results
     */
    @GetMapping("/search")
    public ResponseEntity<?> searchMedicaments(@RequestParam String name) {
        logger.info("Received request to search medicaments by name: {}", name);
        try {
            if (name == null || name.trim().isEmpty()) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("message", "Search name parameter is required");
                errorResponse.put("type", "error");
                return ResponseEntity.badRequest().body(errorResponse);
            }

            List<Medicament> results = medicamentService.searchMedicamentByName(name);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Search completed successfully");
            response.put("type", "success");
            response.put("searchQuery", name);
            response.put("count", results.size());
            response.put("data", results);
            logger.info("Search completed: found {} medicaments matching '{}'", results.size(), name);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error searching medicaments", e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error searching medicaments: " + e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * GET /api/medicaments/category/{category}
     * Get medicaments by category - PHARMACIST/DOCTOR ONLY
     * @param category the category to filter by
     * @return ResponseEntity containing filtered medicaments
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<?> getMedicamentsByCategory(@PathVariable String category) {
        logger.info("Received request to fetch medicaments by category: {}", category);
        try {
            List<Medicament> medicaments = medicamentService.getMedicamentsByCategory(category);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Medicaments retrieved successfully");
            response.put("type", "success");
            response.put("category", category);
            response.put("count", medicaments.size());
            response.put("data", medicaments);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error retrieving medicaments by category", e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error retrieving medicaments: " + e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * GET /api/medicaments/low-stock/{threshold}
     * Get medicaments with low stock - PHARMACIST/DOCTOR ONLY
     * @param threshold the maximum quantity to consider as low stock
     * @return ResponseEntity containing low stock medicaments
     */
    @GetMapping("/low-stock/{threshold}")
    public ResponseEntity<?> getLowStockMedicaments(@PathVariable Integer threshold) {
        logger.info("Received request to fetch low stock medicaments with threshold: {}", threshold);
        try {
            List<Medicament> medicaments = medicamentService.getLowStockMedicaments(threshold);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Low stock medicaments retrieved successfully");
            response.put("type", "success");
            response.put("threshold", threshold);
            response.put("count", medicaments.size());
            response.put("data", medicaments);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error retrieving low stock medicaments", e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error retrieving medicaments: " + e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * POST /api/medicaments
     * Create a new medicament
     * Requires ROLE_PHARMACIST
     * @param medicament the medicament to create
     * @return ResponseEntity containing the created medicament
     */
    @PostMapping
    public ResponseEntity<?> createMedicament(@RequestBody Medicament medicament) {
        logger.info("Received request to create new medicament: {}", medicament.getName());
        try {
            if (medicament.getName() == null || medicament.getName().trim().isEmpty()) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("message", "Medicament name is required");
                errorResponse.put("type", "error");
                return ResponseEntity.badRequest().body(errorResponse);
            }

            if (medicament.getQuantity() == null || medicament.getQuantity() < 0) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("message", "Valid quantity is required (must be >= 0)");
                errorResponse.put("type", "error");
                return ResponseEntity.badRequest().body(errorResponse);
            }

            Medicament createdMedicament = medicamentService.createMedicament(medicament);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Medicament created successfully");
            response.put("type", "success");
            response.put("data", createdMedicament);
            logger.info("Medicament created successfully with ID: {}", createdMedicament.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            logger.error("Error creating medicament", e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error creating medicament: " + e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * PUT /api/medicaments/{id}
     * Update an existing medicament
     * Requires ROLE_PHARMACIST
     * @param id the medicament ID
     * @param medicamentDetails the updated medicament details
     * @return ResponseEntity containing the updated medicament
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateMedicament(@PathVariable String id, @RequestBody Medicament medicamentDetails) {
        logger.info("Received request to update medicament with ID: {}", id);
        try {
            Medicament updatedMedicament = medicamentService.updateMedicament(id, medicamentDetails);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Medicament updated successfully");
            response.put("type", "success");
            response.put("data", updatedMedicament);
            logger.info("Medicament updated successfully with ID: {}", id);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            logger.error("Medicament not found with ID: {}", id);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        } catch (Exception e) {
            logger.error("Error updating medicament", e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error updating medicament: " + e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * PUT /api/medicaments/{id}/quantity
     * Update only the quantity of a medicament
     * Requires ROLE_PHARMACIST
     * @param id the medicament ID
     * @param quantityUpdate map containing "quantity" field
     * @return ResponseEntity containing the updated medicament
     */
    @PutMapping("/{id}/quantity")
    public ResponseEntity<?> updateQuantity(@PathVariable String id, @RequestBody Map<String, Integer> quantityUpdate) {
        logger.info("Received request to update quantity for medicament with ID: {}", id);
        try {
            Integer newQuantity = quantityUpdate.get("quantity");
            if (newQuantity == null || newQuantity < 0) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("message", "Valid quantity is required (must be >= 0)");
                errorResponse.put("type", "error");
                return ResponseEntity.badRequest().body(errorResponse);
            }

            Medicament updatedMedicament = medicamentService.updateQuantity(id, newQuantity);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Quantity updated successfully");
            response.put("type", "success");
            response.put("data", updatedMedicament);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            logger.error("Medicament not found with ID: {}", id);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        } catch (Exception e) {
            logger.error("Error updating quantity", e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error updating quantity: " + e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * DELETE /api/medicaments/{id}
     * Archive a medicament (soft delete)
     * Requires ROLE_PHARMACIST or ROLE_DOCTOR
     * @param id the medicament ID
     * @return ResponseEntity with success message
     */
    @PutMapping("/{id}/archive")
    public ResponseEntity<?> archiveMedicament(@PathVariable String id) {
        logger.info("Received request to archive medicament with ID: {}", id);
        try {
            Medicament archivedMedicament = medicamentService.archiveMedicament(id);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Medicament archived successfully");
            response.put("type", "success");
            response.put("data", archivedMedicament);
            logger.info("Medicament archived successfully with ID: {}", id);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            logger.error("Medicament not found with ID: {}", id);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        } catch (Exception e) {
            logger.error("Error archiving medicament", e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error archiving medicament: " + e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * PUT /api/medicaments/{id}/restore
     * Restore an archived medicament
     * Requires ROLE_PHARMACIST or ROLE_DOCTOR
     * @param id the medicament ID
     * @return ResponseEntity with restored medicament
     */
    @PutMapping("/{id}/restore")
    public ResponseEntity<?> restoreMedicament(@PathVariable String id) {
        logger.info("Received request to restore medicament with ID: {}", id);
        try {
            Medicament restoredMedicament = medicamentService.restoreMedicament(id);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Medicament restored successfully");
            response.put("type", "success");
            response.put("data", restoredMedicament);
            logger.info("Medicament restored successfully with ID: {}", id);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            logger.error("Medicament not found with ID: {}", id);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        } catch (Exception e) {
            logger.error("Error restoring medicament", e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error restoring medicament: " + e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * GET /api/medicaments/archived/list
     * Get all archived medicaments - PHARMACIST/DOCTOR ONLY
     * @return ResponseEntity containing list of archived medicaments
     */
    @GetMapping("/archived/list")
    public ResponseEntity<?> getArchivedMedicaments() {
        logger.info("Received request to fetch archived medicaments");
        try {
            List<Medicament> medicaments = medicamentService.getArchivedMedicaments();
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Archived medicaments retrieved successfully");
            response.put("type", "success");
            response.put("count", medicaments.size());
            response.put("data", medicaments);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error retrieving archived medicaments", e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error retrieving archived medicaments: " + e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * GET /api/medicaments/inventory/count
     * Get total count of medicaments in inventory
     * @return ResponseEntity containing the count
     */
    @GetMapping("/inventory/count")
    public ResponseEntity<?> getMedicamentCount() {
        logger.info("Received request to get medicament count");
        try {
            long count = medicamentService.countMedicaments();
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Medicament count retrieved successfully");
            response.put("type", "success");
            response.put("total", count);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error retrieving medicament count", e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error retrieving count: " + e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}
