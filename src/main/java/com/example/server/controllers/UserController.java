package com.example.server.controllers;

import com.example.server.model.User;
import com.example.server.model.Patient;
import com.example.server.model.PasswordResetCode;
import com.example.server.repository.UserRepository;
import com.example.server.repository.PatientRepository;
import com.example.server.repository.PasswordResetCodeRepository;
import com.example.server.service.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.util.Optional;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.Date;

@CrossOrigin(origins = { "http://localhost:5174",
        "http://localhost:5173", "http://localhost:8080" }, allowedHeaders = "*", allowCredentials = "true")
@RestController
@RequestMapping("/api/users")
public class UserController {
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JavaMailSender emailSender;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private PasswordResetCodeRepository passwordResetCodeRepository;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User newUser) {
        Map<String, String> response = new HashMap<>();

        try {
            logger.info("Vérification de l'email: {}", newUser.getEmail());
            if (userRepository.findByEmail(newUser.getEmail()).isPresent()) {
                response.put("message", "Email déjà utilisé");
                response.put("type", "error");
                return ResponseEntity.badRequest().body(response);
            }

            // Hachage du mot de passe avant la sauvegarde
            String hashedPassword = passwordEncoder.encode(newUser.getPassword());
            logger.info("Mot de passe haché avec succès");
            newUser.setPassword(hashedPassword);

            // Set role as patient if not specified
            if (newUser.getRole() == null || newUser.getRole().isEmpty()) {
                newUser.setRole("patient");
            }

            logger.info("Sauvegarde du nouvel utilisateur");
            User savedUser = userRepository.save(newUser);
            logger.info("Utilisateur sauvegardé avec succès. ID: {}", savedUser.getId());

            // Create corresponding Patient record
            Patient patient = new Patient();
            patient.setName(savedUser.getPrenom() + " " + savedUser.getNom());
            patient.setDateOfBirth(savedUser.getDateNaissance());
            patient.setBloodGroup(savedUser.getGroupeSanguin());
            patient.setFicheId(savedUser.getId()); // Link to user ID
            patientRepository.save(patient);
            logger.info("Patient record created for user: {}", savedUser.getId());

            response.put("message", "Inscription réussie");
            response.put("type", "success");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur lors de l'inscription: {}", e.getMessage());
            response.put("message", "Erreur lors de l'inscription: " + e.getMessage());
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        Map<String, Object> response = new HashMap<>();
        try {
            logger.info("Tentative de connexion pour l'email: {}", loginRequest.getEmail());
            Optional<User> userOpt = userRepository.findByEmail(loginRequest.getEmail());

            if (userOpt.isPresent()) {
                User user = userOpt.get();
                logger.info("Utilisateur trouvé, vérification du mot de passe");

                boolean passwordMatches = passwordEncoder.matches(loginRequest.getPassword(), user.getPassword());
                logger.info("Résultat de la vérification du mot de passe: {}", passwordMatches);

                if (passwordMatches) {
                    logger.info("Connexion réussie pour l'utilisateur: {}", user.getEmail());
                    
                    // Generate JWT token
                    String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole());
                    logger.info("Token JWT généré pour l'utilisateur: {}", user.getEmail());
                    
                    Map<String, Object> userData = new HashMap<>();
                    userData.put("id", user.getId());
                    userData.put("email", user.getEmail());
                    userData.put("nom", user.getNom());
                    userData.put("prenom", user.getPrenom());
                    userData.put("role", user.getRole());

                    response.put("message", "Connexion réussie");
                    response.put("type", "success");
                    response.put("token", token);
                    response.put("user", userData);
                    return ResponseEntity.ok(response);
                }
                logger.warn("Mot de passe incorrect pour l'email: {}", loginRequest.getEmail());
                response.put("message", "Mot de passe incorrect");
                response.put("type", "error");
                return ResponseEntity.badRequest().body(response);
            }

            logger.warn("Aucun utilisateur trouvé avec l'email: {}", loginRequest.getEmail());
            response.put("message", "Aucun utilisateur trouvé avec cet email");
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("Erreur lors de la connexion: {}", e.getMessage(), e);
            response.put("message", "Erreur lors de la connexion: " + e.getMessage());
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> request) {
        logger.info("Received forgot password request");
        String email = request.get("email");
        Map<String, String> response = new HashMap<>();

        if (email == null || email.trim().isEmpty()) {
            logger.error("Email is null or empty");
            response.put("message", "L'email est requis");
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        }

        logger.info("Processing forgot password request for email: {}", email);

        try {
            Optional<User> userOpt = userRepository.findByEmail(email);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                
                // Generate 4-digit random code
                Random random = new Random();
                String code = String.format("%04d", random.nextInt(10000));
                
                // Invalidate any existing codes for this email
                passwordResetCodeRepository.findByEmail(email).forEach(existingCode -> {
                    existingCode.setUsed(true);
                    passwordResetCodeRepository.save(existingCode);
                });
                
                // Create new reset code
                PasswordResetCode resetCode = new PasswordResetCode();
                resetCode.setEmail(email);
                resetCode.setCode(code);
                Date now = new Date();
                resetCode.setCreatedAt(now);
                resetCode.setExpiresAt(new Date(now.getTime() + (61 * 60 * 1000))); // 61 minutes = 3660000 ms
                resetCode.setUsed(false);
                
                PasswordResetCode savedCode = passwordResetCodeRepository.save(resetCode);
                
                logger.info("Generated and saved reset code {} for email: {}, created at: {}, expires at: {}", 
                    savedCode.getCode(), savedCode.getEmail(), savedCode.getCreatedAt(), savedCode.getExpiresAt());

                // Préparer l'email
                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom("noreply@hospital.com");
                message.setTo(email);
                message.setSubject("Code de réinitialisation de mot de passe");
                message.setText(
                        "Bonjour " + user.getPrenom() + " " + user.getNom() + ",\n\n" +
                                "Vous avez demandé la réinitialisation de votre mot de passe.\n\n" +
                                "Votre code de vérification est : " + code + "\n\n" +
                                "Ce code est valide pendant 1 heure et 1 minute.\n\n" +
                                "Si vous n'avez pas demandé cette réinitialisation, ignorez cet email.\n\n" +
                                "Cordialement,\n" +
                                "L'équipe HôpitalApp");

                try {
                    logger.info("Attempting to send email to: {}", email);
                    emailSender.send(message);
                    logger.info("Email sent successfully to: {}", email);

                    response.put("message", "Un code de vérification a été envoyé à " + email);
                    response.put("type", "success");
                    return ResponseEntity.ok(response);
                } catch (Exception e) {
                    logger.error("Failed to send email: {}", e.getMessage());
                    // For development, return the code in the response
                    response.put("message", "Code généré (en développement): " + code);
                    response.put("code", code); // Only for development
                    response.put("type", "success");
                    return ResponseEntity.ok(response);
                }
            } else {
                logger.warn("No user found with email: {}", email);
                // For security reasons, don't reveal if the email exists or not
                response.put("message",
                        "Si cet email est associé à un compte, vous recevrez un code de vérification.");
                response.put("type", "success");
                return ResponseEntity.ok(response);
            }
        } catch (Exception e) {
            logger.error("Error processing forgot password request", e);
            response.put("message", "Une erreur est survenue. Veuillez réessayer plus tard.");
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/verify-reset-code")
    public ResponseEntity<?> verifyResetCode(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String code = request.get("code");
        Map<String, String> response = new HashMap<>();

        if (email == null || code == null || email.trim().isEmpty() || code.trim().isEmpty()) {
            response.put("message", "L'email et le code sont requis");
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        }

        logger.info("Verifying reset code for email: {}", email);

        try {
            Optional<PasswordResetCode> resetCodeOpt = passwordResetCodeRepository.findByEmailAndCode(email, code);
            
            if (resetCodeOpt.isPresent()) {
                PasswordResetCode resetCode = resetCodeOpt.get();
                
                if (resetCode.isUsed()) {
                    response.put("message", "Ce code a déjà été utilisé");
                    response.put("type", "error");
                    return ResponseEntity.badRequest().body(response);
                }
                
                if (resetCode.isExpired()) {
                    response.put("message", "Ce code a expiré. Veuillez demander un nouveau code.");
                    response.put("type", "error");
                    return ResponseEntity.badRequest().body(response);
                }
                
                // Code is valid
                response.put("message", "Code valide");
                response.put("type", "success");
                return ResponseEntity.ok(response);
            } else {
                response.put("message", "Code invalide");
                response.put("type", "error");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            logger.error("Error verifying reset code", e);
            response.put("message", "Une erreur est survenue");
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String code = request.get("code");
        String newPassword = request.get("password");
        Map<String, String> response = new HashMap<>();

        if (email == null || code == null || newPassword == null || 
            email.trim().isEmpty() || code.trim().isEmpty() || newPassword.trim().isEmpty()) {
            response.put("message", "L'email, le code et le nouveau mot de passe sont requis");
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        }

        logger.info("Tentative de réinitialisation du mot de passe pour email: {}", email);

        try {
            Optional<PasswordResetCode> resetCodeOpt = passwordResetCodeRepository.findByEmailAndCode(email, code);
            
            if (!resetCodeOpt.isPresent()) {
                response.put("message", "Code invalide");
                response.put("type", "error");
                return ResponseEntity.badRequest().body(response);
            }
            
            PasswordResetCode resetCode = resetCodeOpt.get();
            
            if (resetCode.isUsed()) {
                response.put("message", "Ce code a déjà été utilisé");
                response.put("type", "error");
                return ResponseEntity.badRequest().body(response);
            }
            
            if (resetCode.isExpired()) {
                response.put("message", "Ce code a expiré. Veuillez demander un nouveau code.");
                response.put("type", "error");
                return ResponseEntity.badRequest().body(response);
            }
            
            // Verify user exists
            Optional<User> userOpt = userRepository.findByEmail(email);
            if (!userOpt.isPresent()) {
                response.put("message", "Utilisateur introuvable");
                response.put("type", "error");
                return ResponseEntity.badRequest().body(response);
            }
            
            User user = userOpt.get();
            String hashedPassword = passwordEncoder.encode(newPassword);
            logger.info("Nouveau mot de passe haché créé pour l'utilisateur: {}", email);

            user.setPassword(hashedPassword);
            userRepository.save(user);
            
            // Mark code as used
            resetCode.setUsed(true);
            passwordResetCodeRepository.save(resetCode);

            logger.info("Mot de passe réinitialisé avec succès pour l'utilisateur: {}", email);
            response.put("message", "Mot de passe réinitialisé avec succès");
            response.put("type", "success");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur lors de la réinitialisation du mot de passe", e);
            response.put("message", "Une erreur est survenue lors de la réinitialisation du mot de passe");
            response.put("type", "error");
            return ResponseEntity.badRequest().body(response);
        }
    }

}

class LoginRequest {
    private String email;
    private String password;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String testConnection() {
        return "Mongo OK!";
    }
}