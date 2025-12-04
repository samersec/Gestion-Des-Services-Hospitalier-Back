package com.example.server.repository;

import com.example.server.model.PasswordResetCode;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PasswordResetCodeRepository extends MongoRepository<PasswordResetCode, String> {
    
    // Find the latest valid code for an email
    Optional<PasswordResetCode> findFirstByEmailOrderByCreatedAtDesc(String email);
    
    // Find all codes for an email
    List<PasswordResetCode> findByEmail(String email);
    
    // Find by email and code
    Optional<PasswordResetCode> findByEmailAndCode(String email, String code);
}

