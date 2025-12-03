package com.example.server.repository;

import com.example.server.model.Order;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Repository interface for Order entity.
 * Provides database access methods for CRUD operations and custom queries.
 */
@Repository
public interface OrderRepository extends MongoRepository<Order, String> {

    /**
     * Find all orders by medecin ID
     * @param medecinId the doctor ID
     * @return List of orders by the doctor
     */
    List<Order> findByMedecinId(String medecinId);

    /**
     * Find all orders by medecin ID ordered by date descending
     * @param medecinId the doctor ID
     * @return List of orders ordered by date descending
     */
    List<Order> findByMedecinIdOrderByDateDesc(String medecinId);

    /**
     * Find all orders by status
     * @param statut the order status
     * @return List of orders with the specified status
     */
    List<Order> findByStatut(String statut);

    /**
     * Find all pending orders (en_attente)
     * @return List of pending orders
     */
    List<Order> findByStatutOrderByDateDesc(String statut);

    /**
     * Find all validated orders (validee)
     * @return List of validated orders
     */
    List<Order> findByStatutOrderByDateCreationDesc(String statut);

    /**
     * Find orders by patient ID (for validated orders)
     * @param patientId the patient ID
     * @return List of orders for the patient
     */
    List<Order> findByPatientId(String patientId);

    /**
     * Find validated orders by patient ID
     * @param patientId the patient ID
     * @param statut the status (should be "validee")
     * @return List of validated orders for the patient
     */
    List<Order> findByPatientIdAndStatut(String patientId, String statut);
}

