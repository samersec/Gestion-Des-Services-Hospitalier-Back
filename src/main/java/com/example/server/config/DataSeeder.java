package com.example.server.config;

import com.example.server.model.User;
import com.example.server.model.Medicament;
import com.example.server.repository.UserRepository;
import com.example.server.repository.MedicamentRepository;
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
    private MedicamentRepository medicamentRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        logger.info("========== Seeding Initial Data ==========");
        
        // Clear existing data on first run (comment out after first run if you want to keep data)
        // userRepository.deleteAll();
        // logger.info("✓ Cleared existing users");
        
        seedDefaultTestUsers();
        seedDefaultMedicaments();
        
        logger.info("========== Data Seeding Complete ==========");
    }

    private void seedDefaultTestUsers() {
        try {
            // Create 4 default test users
            createUserIfNotExists("admin@hospital.com", "Admin", "Super", "admin", "Admin@1234", "0600000001", "1990-01-01", "O+");
            createUserIfNotExists("patient@hospital.com", "Dupont", "Jean", "patient", "Patient@1234", "0612345678", "1990-05-15", "A+");
            createUserIfNotExists("medecin@hospital.com", "Martin", "Dr. Pierre", "medecin", "Medecin@1234", "0687654321", "1985-03-20", "B+");
            createUserIfNotExists("pharmacien@hospital.com", "Bernard", "Marie", "pharmacien", "Pharmacien@1234", "0698765432", "1988-07-10", "AB+");
            
            logger.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            logger.info("Default Test Users Ready!");
            logger.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        } catch (Exception e) {
            logger.error("✗ Error seeding default users: {}", e.getMessage(), e);
        }
    }

    private void createUserIfNotExists(String email, String nom, String prenom, String role, String password, String telephone, String dateNaissance, String groupeSanguin) {
        try {
            if (userRepository.findByEmail(email).isEmpty()) {
                logger.info("Creating {} user: {}", role, email);
                
                User user = new User(nom, prenom, email, passwordEncoder.encode(password), role, telephone, dateNaissance, groupeSanguin);
                userRepository.save(user);
                logger.info("✓ {} user created - Email: {} - Password: {}", role.toUpperCase(), email, password);
            } else {
                logger.info("✓ {} user already exists - Email: {}", role.toUpperCase(), email);
            }
        } catch (Exception e) {
            logger.error("✗ Error creating {} user: {}", role, e.getMessage());
        }
    }

    private void seedDefaultMedicaments() {
        try {
            // Create 8 default test medicaments
            createMedicamentIfNotExists("Paracetamol 500mg", 150, "Antipyretic and analgesic", 2.50);
            createMedicamentIfNotExists("Ibuprofen 200mg", 200, "Anti-inflammatory and analgesic", 3.00);
            createMedicamentIfNotExists("Amoxicillin 500mg", 80, "Antibiotic (Penicillin type)", 5.50);
            createMedicamentIfNotExists("Lisinopril 10mg", 120, "ACE inhibitor for hypertension", 4.25);
            createMedicamentIfNotExists("Metformin 500mg", 200, "Medication for type 2 diabetes", 2.75);
            createMedicamentIfNotExists("Omeprazole 20mg", 100, "Proton pump inhibitor for GERD", 3.50);
            createMedicamentIfNotExists("Atorvastatin 20mg", 90, "Statin for cholesterol management", 6.00);
            createMedicamentIfNotExists("Doxycycline 100mg", 50, "Broad-spectrum antibiotic", 4.75);
            
            logger.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            logger.info("Default Test Medicaments Ready!");
            logger.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        } catch (Exception e) {
            logger.error("✗ Error seeding default medicaments: {}", e.getMessage(), e);
        }
    }

    private void createMedicamentIfNotExists(String name, Integer quantity, String description, Double price) {
        try {
            if (medicamentRepository.findByNameIgnoreCase(name).isEmpty()) {
                logger.info("Creating medicament: {}", name);
                
                Medicament medicament = new Medicament(name, quantity, description, price);
                medicamentRepository.save(medicament);
                logger.info("✓ Medicament created - Name: {} - Quantity: {} - Price: €{}", 
                           name, quantity, price);
            } else {
                logger.info("✓ Medicament already exists - Name: {}", name);
            }
        } catch (Exception e) {
            logger.error("✗ Error creating medicament: {}", e.getMessage());
        }
    }
}
