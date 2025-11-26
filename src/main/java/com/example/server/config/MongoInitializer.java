package com.example.server.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class MongoInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(MongoInitializer.class);

    @Autowired
    private MongoTemplate mongoTemplate;

    @Override
    public void run(String... args) throws Exception {
        logger.info("========== Initializing MongoDB Collections ==========");
        
        createCollectionIfNotExists("User");
        createCollectionIfNotExists("Patient");
        createCollectionIfNotExists("UserDocument");
        
        logger.info("========== MongoDB Collections Initialization Complete ==========");
    }

    private void createCollectionIfNotExists(String collectionName) {
        try {
            if (mongoTemplate.collectionExists(collectionName)) {
                logger.info("✓ Collection '{}' already exists", collectionName);
            } else {
                mongoTemplate.createCollection(collectionName);
                logger.info("✓ Collection '{}' created successfully", collectionName);
            }
        } catch (Exception e) {
            logger.error("✗ Error creating collection '{}': {}", collectionName, e.getMessage(), e);
        }
    }
}
