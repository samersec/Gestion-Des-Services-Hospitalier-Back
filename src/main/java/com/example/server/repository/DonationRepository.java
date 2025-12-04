package com.example.server.repository;

import com.example.server.model.Donation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DonationRepository extends MongoRepository<Donation, String> {
    
    // Find donations by donateur ID
    List<Donation> findByDonateurId(String donateurId);
    
    // Find donations by donateur ID ordered by date creation descending
    List<Donation> findByDonateurIdOrderByDateCreationDesc(String donateurId);
    
    // Find donations by type
    List<Donation> findByType(String type);
    
    // Find donations by statut
    List<Donation> findByStatut(String statut);
}

