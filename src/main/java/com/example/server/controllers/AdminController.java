package com.example.server.controllers;

import com.example.server.dto.UserDTO;
import com.example.server.model.User;
import com.example.server.model.Patient;
import com.example.server.repository.UserRepository;
import com.example.server.repository.PatientRepository;
import com.example.server.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = { "http://localhost:5174", "http://localhost:5173", "http://localhost:8080" }, allowedHeaders = "*", allowCredentials = "true")
@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Get all users in the system with their roles and status
     * GET /api/admin/users
     * @return List of all users
     */
    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        logger.info("Admin request: Get all users");
        Map<String, Object> response = new HashMap<>();
        try {
            List<UserDTO> users = userService.getAllUsers();
            response.put("success", true);
            response.put("message", "Users retrieved successfully");
            response.put("data", users);
            response.put("total", users.size());
            logger.info("Successfully retrieved {} users", users.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error retrieving users: {}", e.getMessage());
            response.put("success", false);
            response.put("message", "Error retrieving users: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Create a new user account by admin
     * POST /api/admin/users
     * Body: {
     *   "nom", "prenom", "email", "password", "role",
     *   "telephone", "dateNaissance", "groupeSanguin"
     * }
     */
    @PostMapping("/users")
    public ResponseEntity<?> createUserByAdmin(@RequestBody User newUser) {
        logger.info("Admin request: Create new user with email: {}", newUser.getEmail());
        Map<String, Object> response = new HashMap<>();
        try {
            if (newUser.getEmail() == null || newUser.getEmail().trim().isEmpty()
                    || newUser.getPassword() == null || newUser.getPassword().trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Email et mot de passe sont requis");
                return ResponseEntity.badRequest().body(response);
            }

            if (userRepository.findByEmail(newUser.getEmail()).isPresent()) {
                response.put("success", false);
                response.put("message", "Email déjà utilisé");
                return ResponseEntity.badRequest().body(response);
            }

            // Hash password
            String hashedPassword = passwordEncoder.encode(newUser.getPassword());
            newUser.setPassword(hashedPassword);

            // If no role provided, default to patient
            if (newUser.getRole() == null || newUser.getRole().trim().isEmpty()) {
                newUser.setRole("patient");
            }

            // Save user
            User savedUser = userRepository.save(newUser);
            logger.info("User created by admin. ID: {}, role: {}", savedUser.getId(), savedUser.getRole());

            // If role is patient, create corresponding Patient record (same as registration)
            if ("patient".equalsIgnoreCase(savedUser.getRole())) {
                Patient patient = new Patient();
                patient.setName(savedUser.getPrenom() + " " + savedUser.getNom());
                patient.setDateOfBirth(savedUser.getDateNaissance());
                patient.setBloodGroup(savedUser.getGroupeSanguin());
                patient.setFicheId(savedUser.getId());
                patientRepository.save(patient);
                logger.info("Patient record created for user: {}", savedUser.getId());
            }

            UserDTO dto = new UserDTO(
                    savedUser.getId(),
                    savedUser.getNom(),
                    savedUser.getPrenom(),
                    savedUser.getEmail(),
                    savedUser.getRole(),
                    savedUser.getTelephone(),
                    savedUser.getDateNaissance(),
                    savedUser.getGroupeSanguin(),
                    savedUser.isBlocked(),
                    savedUser.isArchived()
            );

            response.put("success", true);
            response.put("message", "User created successfully");
            response.put("data", dto);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error creating user by admin: {}", e.getMessage(), e);
            response.put("success", false);
            response.put("message", "Error creating user: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get users filtered by role
     * GET /api/admin/users/role/{role}
     * @param role - The role to filter by (patient, medecin, pharmacien)
     * @return List of users with the specified role
     */
    @GetMapping("/users/role/{role}")
    public ResponseEntity<?> getUsersByRole(@PathVariable String role) {
        logger.info("Admin request: Get users by role: {}", role);
        Map<String, Object> response = new HashMap<>();
        try {
            List<UserDTO> users = userService.getUsersByRole(role);
            response.put("success", true);
            response.put("message", "Users with role '" + role + "' retrieved successfully");
            response.put("data", users);
            response.put("total", users.size());
            response.put("role", role);
            logger.info("Successfully retrieved {} users with role {}", users.size(), role);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error retrieving users by role: {}", e.getMessage());
            response.put("success", false);
            response.put("message", "Error retrieving users: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get a single user by ID
     * GET /api/admin/users/{userId}
     * @param userId - The ID of the user to retrieve
     * @return User details
     */
    @GetMapping("/users/{userId}")
    public ResponseEntity<?> getUserById(@PathVariable String userId) {
        logger.info("Admin request: Get user by ID: {}", userId);
        Map<String, Object> response = new HashMap<>();
        try {
            UserDTO user = userService.getUserById(userId);
            response.put("success", true);
            response.put("message", "User retrieved successfully");
            response.put("data", user);
            logger.info("Successfully retrieved user: {}", userId);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            logger.warn("User not found: {}", userId);
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("Error retrieving user: {}", e.getMessage());
            response.put("success", false);
            response.put("message", "Error retrieving user: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Block a user account (prevent login)
     * PUT /api/admin/users/{userId}/block
     * @param userId - The ID of the user to block
     * @return Updated user details
     */
    @PutMapping("/users/{userId}/block")
    public ResponseEntity<?> blockUser(@PathVariable String userId) {
        logger.info("Admin request: Block user with ID: {}", userId);
        Map<String, Object> response = new HashMap<>();
        try {
            UserDTO user = userService.blockUser(userId);
            response.put("success", true);
            response.put("message", "User blocked successfully");
            response.put("data", user);
            logger.info("Successfully blocked user: {}", userId);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            logger.warn("User not found when blocking: {}", userId);
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("Error blocking user: {}", e.getMessage());
            response.put("success", false);
            response.put("message", "Error blocking user: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Unblock a user account
     * PUT /api/admin/users/{userId}/unblock
     * @param userId - The ID of the user to unblock
     * @return Updated user details
     */
    @PutMapping("/users/{userId}/unblock")
    public ResponseEntity<?> unblockUser(@PathVariable String userId) {
        logger.info("Admin request: Unblock user with ID: {}", userId);
        Map<String, Object> response = new HashMap<>();
        try {
            UserDTO user = userService.unblockUser(userId);
            response.put("success", true);
            response.put("message", "User unblocked successfully");
            response.put("data", user);
            logger.info("Successfully unblocked user: {}", userId);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            logger.warn("User not found when unblocking: {}", userId);
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("Error unblocking user: {}", e.getMessage());
            response.put("success", false);
            response.put("message", "Error unblocking user: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Archive a user account (soft delete - preserves data)
     * PUT /api/admin/users/{userId}/archive
     * @param userId - The ID of the user to archive
     * @return Updated user details
     */
    @PutMapping("/users/{userId}/archive")
    public ResponseEntity<?> archiveUser(@PathVariable String userId) {
        logger.info("Admin request: Archive user with ID: {}", userId);
        Map<String, Object> response = new HashMap<>();
        try {
            UserDTO user = userService.archiveUser(userId);
            response.put("success", true);
            response.put("message", "User archived successfully");
            response.put("data", user);
            logger.info("Successfully archived user: {}", userId);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            logger.warn("User not found when archiving: {}", userId);
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("Error archiving user: {}", e.getMessage());
            response.put("success", false);
            response.put("message", "Error archiving user: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Restore an archived user account
     * PUT /api/admin/users/{userId}/restore
     * @param userId - The ID of the user to restore
     * @return Updated user details
     */
    @PutMapping("/users/{userId}/restore")
    public ResponseEntity<?> restoreUser(@PathVariable String userId) {
        logger.info("Admin request: Restore user with ID: {}", userId);
        Map<String, Object> response = new HashMap<>();
        try {
            UserDTO user = userService.restoreUser(userId);
            response.put("success", true);
            response.put("message", "User restored successfully");
            response.put("data", user);
            logger.info("Successfully restored user: {}", userId);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            logger.warn("User not found when restoring: {}", userId);
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("Error restoring user: {}", e.getMessage());
            response.put("success", false);
            response.put("message", "Error restoring user: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get all archived users
     * GET /api/admin/users/status/archived
     * @return List of archived users
     */
    @GetMapping("/users/status/archived")
    public ResponseEntity<?> getArchivedUsers() {
        logger.info("Admin request: Get all archived users");
        Map<String, Object> response = new HashMap<>();
        try {
            List<UserDTO> users = userService.getArchivedUsers();
            response.put("success", true);
            response.put("message", "Archived users retrieved successfully");
            response.put("data", users);
            response.put("total", users.size());
            logger.info("Successfully retrieved {} archived users", users.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error retrieving archived users: {}", e.getMessage());
            response.put("success", false);
            response.put("message", "Error retrieving archived users: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get all blocked users
     * GET /api/admin/users/status/blocked
     * @return List of blocked users
     */
    @GetMapping("/users/status/blocked")
    public ResponseEntity<?> getBlockedUsers() {
        logger.info("Admin request: Get all blocked users");
        Map<String, Object> response = new HashMap<>();
        try {
            List<UserDTO> users = userService.getBlockedUsers();
            response.put("success", true);
            response.put("message", "Blocked users retrieved successfully");
            response.put("data", users);
            response.put("total", users.size());
            logger.info("Successfully retrieved {} blocked users", users.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error retrieving blocked users: {}", e.getMessage());
            response.put("success", false);
            response.put("message", "Error retrieving blocked users: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get dashboard statistics
     * GET /api/admin/statistics
     * @return Statistics about all users
     */
    @GetMapping("/statistics")
    public ResponseEntity<?> getUserStatistics() {
        logger.info("Admin request: Get user statistics");
        Map<String, Object> response = new HashMap<>();
        try {
            List<UserDTO> allUsers = userService.getAllUsers();
            List<UserDTO> patients = userService.getUsersByRole("patient");
            List<UserDTO> medecins = userService.getUsersByRole("medecin");
            List<UserDTO> pharmaciens = userService.getUsersByRole("pharmacien");
            List<UserDTO> blockedUsers = userService.getBlockedUsers();
            List<UserDTO> archivedUsers = userService.getArchivedUsers();

            response.put("success", true);
            response.put("message", "Statistics retrieved successfully");
            response.put("totalUsers", allUsers.size());
            response.put("patients", patients.size());
            response.put("medecins", medecins.size());
            response.put("pharmaciens", pharmaciens.size());
            response.put("blockedUsers", blockedUsers.size());
            response.put("archivedUsers", archivedUsers.size());

            logger.info("Statistics retrieved: {} total users", allUsers.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error retrieving statistics: {}", e.getMessage());
            response.put("success", false);
            response.put("message", "Error retrieving statistics: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
