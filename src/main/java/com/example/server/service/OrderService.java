package com.example.server.service;

import com.example.server.model.Order;
import com.example.server.model.Medicament;
import com.example.server.model.Notification;
import com.example.server.model.User;
import com.example.server.repository.OrderRepository;
import com.example.server.repository.MedicamentRepository;
import com.example.server.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Service layer for Order entity.
 * Handles all business logic for medication order management.
 */
@Service
public class OrderService {
    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private MedicamentRepository medicamentRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserRepository userRepository;

    /**
     * Create a new order
     * @param order the order to create
     * @return the created order
     * @throws RuntimeException if medication not found or quantity is invalid
     */
    public Order createOrder(Order order) {
        logger.info("Creating new order: medecinId={}, medicationId={}, quantite={}", 
            order.getMedecinId(), order.getMedicationId(), order.getQuantite());

        // Validate medication exists
        Optional<Medicament> medicamentOpt = medicamentRepository.findById(order.getMedicationId());
        if (medicamentOpt.isEmpty()) {
            logger.error("Medication not found with ID: {}", order.getMedicationId());
            throw new RuntimeException("Medication not found with ID: " + order.getMedicationId());
        }

        // Validate quantity
        if (order.getQuantite() == null || order.getQuantite() <= 0) {
            logger.error("Invalid quantity: {}", order.getQuantite());
            throw new RuntimeException("Quantity must be greater than 0");
        }

        // Set current date if not provided
        if (order.getDate() == null || order.getDate().isEmpty()) {
            order.setDate(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE));
        }

        Order savedOrder = orderRepository.save(order);
        logger.info("Order created successfully with ID: {}", savedOrder.getId());
        
        // Create notification for all pharmacists
        try {
            List<User> pharmacists = userRepository.findByRole("pharmacien");
            Medicament medicament = medicamentOpt.get();
            for (User pharmacist : pharmacists) {
                Notification notification = new Notification(
                    pharmacist.getId(),
                    "order_created",
                    "Nouvelle commande de médicament",
                    String.format("Le médecin a créé une commande pour %d unités de %s", 
                        order.getQuantite(), medicament.getName()),
                    savedOrder.getId(),
                    "order"
                );
                notificationService.createNotification(notification);
            }
            logger.info("Created notifications for {} pharmacists", pharmacists.size());
        } catch (Exception e) {
            logger.error("Error creating notifications for pharmacists: {}", e.getMessage());
            // Don't fail the order creation if notification fails
        }
        
        return savedOrder;
    }

    /**
     * Get all orders
     * @return List of all orders
     */
    public List<Order> getAllOrders() {
        logger.info("Fetching all orders");
        List<Order> orders = orderRepository.findAll();
        logger.info("Found {} orders", orders.size());
        return orders;
    }

    /**
     * Get order by ID
     * @param id the order ID
     * @return Optional containing the order if found
     */
    public Optional<Order> getOrderById(String id) {
        logger.info("Fetching order with ID: {}", id);
        return orderRepository.findById(id);
    }

    /**
     * Get all orders by medecin ID
     * @param medecinId the doctor ID
     * @return List of orders by the doctor
     */
    public List<Order> getOrdersByMedecin(String medecinId) {
        logger.info("Fetching orders for medecin: {}", medecinId);
        List<Order> orders = orderRepository.findByMedecinIdOrderByDateDesc(medecinId);
        logger.info("Found {} orders for medecin {}", orders.size(), medecinId);
        return orders;
    }

    /**
     * Get all pending orders (for pharmacist)
     * @return List of pending orders
     */
    public List<Order> getPendingOrders() {
        logger.info("Fetching pending orders");
        List<Order> orders = orderRepository.findByStatutOrderByDateDesc("en_attente");
        logger.info("Found {} pending orders", orders.size());
        return orders;
    }

    /**
     * Get all validated orders (for patients)
     * @return List of validated orders
     */
    public List<Order> getValidatedOrders() {
        logger.info("Fetching validated orders");
        List<Order> orders = orderRepository.findByStatutOrderByDateCreationDesc("validee");
        logger.info("Found {} validated orders", orders.size());
        return orders;
    }

    /**
     * Get validated orders by patient ID
     * @param patientId the patient ID
     * @return List of validated orders for the patient
     */
    public List<Order> getValidatedOrdersByPatient(String patientId) {
        logger.info("Fetching validated orders for patient: {}", patientId);
        List<Order> orders = orderRepository.findByPatientIdAndStatut(patientId, "validee");
        logger.info("Found {} validated orders for patient {}", orders.size(), patientId);
        return orders;
    }

    /**
     * Validate an order (pharmacist action)
     * @param id the order ID
     * @return the updated order
     * @throws RuntimeException if order not found or medication stock insufficient
     */
    public Order validateOrder(String id) {
        logger.info("Validating order with ID: {}", id);
        
        Optional<Order> orderOpt = orderRepository.findById(id);
        if (orderOpt.isEmpty()) {
            logger.error("Order not found with ID: {}", id);
            throw new RuntimeException("Order not found with ID: " + id);
        }

        Order order = orderOpt.get();
        
        // Check if order is pending
        if (!"en_attente".equals(order.getStatut())) {
            logger.error("Order {} is not pending, current status: {}", id, order.getStatut());
            throw new RuntimeException("Only pending orders can be validated");
        }

        // Check medication stock
        Optional<Medicament> medicamentOpt = medicamentRepository.findById(order.getMedicationId());
        if (medicamentOpt.isEmpty()) {
            logger.error("Medication not found with ID: {}", order.getMedicationId());
            throw new RuntimeException("Medication not found");
        }

        Medicament medicament = medicamentOpt.get();
        if (medicament.getQuantity() < order.getQuantite()) {
            logger.error("Insufficient stock: available={}, requested={}", 
                medicament.getQuantity(), order.getQuantite());
            throw new RuntimeException("Insufficient stock. Available: " + medicament.getQuantity() + ", Requested: " + order.getQuantite());
        }

        // Update order status
        order.setStatut("validee");
        Order updatedOrder = orderRepository.save(order);
        
        // Reduce medication stock
        medicament.setQuantity(medicament.getQuantity() - order.getQuantite());
        medicamentRepository.save(medicament);
        
        // Create notification for the doctor
        try {
            Notification notification = new Notification(
                order.getMedecinId(),
                "order_validated",
                "Commande validée",
                String.format("Votre commande de %d unités de %s a été validée par le pharmacien", 
                    order.getQuantite(), medicament.getName()),
                updatedOrder.getId(),
                "order"
            );
            notificationService.createNotification(notification);
            logger.info("Created notification for doctor: {}", order.getMedecinId());
        } catch (Exception e) {
            logger.error("Error creating notification for doctor: {}", e.getMessage());
            // Don't fail the validation if notification fails
        }
        
        logger.info("Order validated successfully with ID: {}", id);
        return updatedOrder;
    }

    /**
     * Reject an order (pharmacist action)
     * @param id the order ID
     * @return the updated order
     * @throws RuntimeException if order not found
     */
    public Order rejectOrder(String id) {
        logger.info("Rejecting order with ID: {}", id);
        
        Optional<Order> orderOpt = orderRepository.findById(id);
        if (orderOpt.isEmpty()) {
            logger.error("Order not found with ID: {}", id);
            throw new RuntimeException("Order not found with ID: " + id);
        }

        Order order = orderOpt.get();
        
        // Check if order is pending
        if (!"en_attente".equals(order.getStatut())) {
            logger.error("Order {} is not pending, current status: {}", id, order.getStatut());
            throw new RuntimeException("Only pending orders can be rejected");
        }

        order.setStatut("refusee");
        Order updatedOrder = orderRepository.save(order);
        logger.info("Order rejected successfully with ID: {}", id);
        return updatedOrder;
    }

    /**
     * Cancel an order (doctor action)
     * @param id the order ID
     * @return the updated order
     * @throws RuntimeException if order not found
     */
    public Order cancelOrder(String id) {
        logger.info("Cancelling order with ID: {}", id);
        
        Optional<Order> orderOpt = orderRepository.findById(id);
        if (orderOpt.isEmpty()) {
            logger.error("Order not found with ID: {}", id);
            throw new RuntimeException("Order not found with ID: " + id);
        }

        Order order = orderOpt.get();
        
        // Only allow cancellation of pending orders
        if (!"en_attente".equals(order.getStatut())) {
            logger.error("Order {} cannot be cancelled, current status: {}", id, order.getStatut());
            throw new RuntimeException("Only pending orders can be cancelled");
        }

        order.setStatut("annulee");
        Order updatedOrder = orderRepository.save(order);
        logger.info("Order cancelled successfully with ID: {}", id);
        return updatedOrder;
    }

    /**
     * Get orders by status
     * @param statut the order status
     * @return List of orders with the specified status
     */
    public List<Order> getOrdersByStatus(String statut) {
        logger.info("Fetching orders with status: {}", statut);
        List<Order> orders = orderRepository.findByStatut(statut);
        logger.info("Found {} orders with status {}", orders.size(), statut);
        return orders;
    }
}

