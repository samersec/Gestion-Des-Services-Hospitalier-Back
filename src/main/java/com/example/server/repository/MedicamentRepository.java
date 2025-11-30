package com.example.server.repository;

import com.example.server.model.Medicament;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Medicament entity.
 * Provides database access methods for CRUD operations and custom queries.
 */
@Repository
public interface MedicamentRepository extends MongoRepository<Medicament, String> {

    /**
     * Find medicaments by name (case-insensitive partial match)
     * @param name the medication name to search for
     * @return List of medicaments matching the name
     */
    List<Medicament> findByNameIgnoreCaseContaining(String name);

    /**
     * Find a medicament by exact name
     * @param name the exact medication name
     * @return Optional containing the medicament if found
     */
    Optional<Medicament> findByNameIgnoreCase(String name);

    /**
     * Find all active medicaments (not archived)
     * @return List of all active medicaments
     */
    List<Medicament> findByArchivedFalse();

    /**
     * Find all archived medicaments
     * @return List of all archived medicaments
     */
    List<Medicament> findByArchivedTrue();

    /**
     * Find medicaments with quantity greater than a specified amount
     * @param quantity the minimum quantity threshold
     * @return List of medicaments with quantity greater than specified
     */
    List<Medicament> findByQuantityGreaterThan(Integer quantity);

    /**
     * Find medicaments with low stock (quantity less than or equal to specified amount)
     * @param quantity the maximum quantity for low stock
     * @return List of medicaments with low quantity
     */
    List<Medicament> findByQuantityLessThanEqual(Integer quantity);

    /**
     * Find all medicaments sorted by quantity (ascending - shows low stock first)
     * @return List of all medicaments sorted by quantity
     */
    List<Medicament> findAllByOrderByQuantityAsc();
}
