package com.example.server.config;

import com.example.server.model.User;
import com.example.server.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataSeeder.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        logger.info("========== Seeding Initial Data ==========");
        
        seedTestDoctors();
        
        logger.info("========== Data Seeding Complete ==========");
    }

    private void seedTestDoctors() {
        try {
            // Check if test doctor already exists
            if (userRepository.findByEmail("samer@gmail.com").isEmpty()) {
                logger.info("Creating test doctor account...");
                
                User testDoctor = new User(
                    "Dupont",                           // nom
                    "Jean",                             // prenom
                    "samer@gmail.com",                  // email
                    passwordEncoder.encode("1234"), // password (hashed)
                    "medecin",                          // role
                    "+50565255",                     // telephone
                    "2002-10-05",                       // dateNaissance
                    "O+"                                // groupeSanguin
                );
                
                userRepository.save(testDoctor);
                logger.info("✓ Test doctor created successfully");
                logger.info("  Email: samer@gmail.com");
                logger.info("  Password: 1234");
            } else {
                logger.info("✓ Test doctor account already exists");
            }
        } catch (Exception e) {
            logger.error("✗ Error seeding test doctor: {}", e.getMessage(), e);
        }
    }
}
