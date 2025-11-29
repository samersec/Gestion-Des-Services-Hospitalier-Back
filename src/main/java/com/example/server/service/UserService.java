package com.example.server.service;

import com.example.server.dto.UserDTO;
import com.example.server.model.User;
import com.example.server.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    @Autowired
    private UserRepository userRepository;

    /**
     * Get all users with their roles and status
     * @return List of UserDTOs containing all users
     */
    public List<UserDTO> getAllUsers() {
        logger.info("Fetching all users from database");
        List<User> users = userRepository.findAll();
        logger.info("Found {} users", users.size());
        
        return users.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get all users filtered by role
     * @param role - The role to filter by (patient, medecin, pharmacien)
     * @return List of UserDTOs with the specified role
     */
    public List<UserDTO> getUsersByRole(String role) {
        logger.info("Fetching all users with role: {}", role);
        List<User> users = userRepository.findByRole(role);
        logger.info("Found {} users with role: {}", users.size(), role);
        
        return users.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Block a user account (disable login)
     * @param userId - The ID of the user to block
     * @return UserDTO of the blocked user
     * @throws RuntimeException if user not found
     */
    public UserDTO blockUser(String userId) {
        logger.info("Attempting to block user with ID: {}", userId);
        
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            logger.error("User not found with ID: {}", userId);
            throw new RuntimeException("User not found with ID: " + userId);
        }

        User user = userOpt.get();
        user.setBlocked(true);
        User updatedUser = userRepository.save(user);
        logger.info("User blocked successfully. ID: {}", userId);
        
        return convertToDTO(updatedUser);
    }

    /**
     * Unblock a user account
     * @param userId - The ID of the user to unblock
     * @return UserDTO of the unblocked user
     * @throws RuntimeException if user not found
     */
    public UserDTO unblockUser(String userId) {
        logger.info("Attempting to unblock user with ID: {}", userId);
        
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            logger.error("User not found with ID: {}", userId);
            throw new RuntimeException("User not found with ID: " + userId);
        }

        User user = userOpt.get();
        user.setBlocked(false);
        User updatedUser = userRepository.save(user);
        logger.info("User unblocked successfully. ID: {}", userId);
        
        return convertToDTO(updatedUser);
    }

    /**
     * Archive a user account (soft delete - preserves data)
     * @param userId - The ID of the user to archive
     * @return UserDTO of the archived user
     * @throws RuntimeException if user not found
     */
    public UserDTO archiveUser(String userId) {
        logger.info("Attempting to archive user with ID: {}", userId);
        
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            logger.error("User not found with ID: {}", userId);
            throw new RuntimeException("User not found with ID: " + userId);
        }

        User user = userOpt.get();
        user.setArchived(true);
        User updatedUser = userRepository.save(user);
        logger.info("User archived successfully. ID: {}", userId);
        
        return convertToDTO(updatedUser);
    }

    /**
     * Restore an archived user account
     * @param userId - The ID of the user to restore
     * @return UserDTO of the restored user
     * @throws RuntimeException if user not found
     */
    public UserDTO restoreUser(String userId) {
        logger.info("Attempting to restore user with ID: {}", userId);
        
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            logger.error("User not found with ID: {}", userId);
            throw new RuntimeException("User not found with ID: " + userId);
        }

        User user = userOpt.get();
        user.setArchived(false);
        User updatedUser = userRepository.save(user);
        logger.info("User restored successfully. ID: {}", userId);
        
        return convertToDTO(updatedUser);
    }

    /**
     * Get a single user by ID
     * @param userId - The ID of the user to retrieve
     * @return UserDTO of the user
     * @throws RuntimeException if user not found
     */
    public UserDTO getUserById(String userId) {
        logger.info("Fetching user with ID: {}", userId);
        
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            logger.error("User not found with ID: {}", userId);
            throw new RuntimeException("User not found with ID: " + userId);
        }

        return convertToDTO(userOpt.get());
    }

    /**
     * Get all archived users
     * @return List of UserDTOs containing archived users
     */
    public List<UserDTO> getArchivedUsers() {
        logger.info("Fetching all archived users");
        List<User> users = userRepository.findByIsArchived(true);
        logger.info("Found {} archived users", users.size());
        
        return users.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get all blocked users
     * @return List of UserDTOs containing blocked users
     */
    public List<UserDTO> getBlockedUsers() {
        logger.info("Fetching all blocked users");
        List<User> users = userRepository.findByIsBlocked(true);
        logger.info("Found {} blocked users", users.size());
        
        return users.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Convert User entity to UserDTO
     * @param user - The user entity to convert
     * @return UserDTO representation of the user
     */
    private UserDTO convertToDTO(User user) {
        return new UserDTO(
                user.getId(),
                user.getNom(),
                user.getPrenom(),
                user.getEmail(),
                user.getRole(),
                user.getTelephone(),
                user.getDateNaissance(),
                user.getGroupeSanguin(),
                user.isBlocked(),
                user.isArchived()
        );
    }
}
