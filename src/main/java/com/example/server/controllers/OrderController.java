package com.example.server.controllers;

import com.example.server.model.Order;
import com.example.server.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * REST Controller for Order management.
 * Base path: /api/orders
 */
@CrossOrigin(origins = { "http://localhost:5174", "http://localhost:5173", "http://localhost:8080" }, 
             allowedHeaders = "*", allowCredentials = "true")
@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);

    @Autowired
    private OrderService orderService;

    /**
     * POST /api/orders
     * Create a new order (by doctor)
     * @param order the order to create
     * @return ResponseEntity containing the created order
     */
    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody Order order) {
        logger.info("Received request to create new order: medecinId={}, medicationId={}", 
            order.getMedecinId(), order.getMedicationId());
        try {
            Order createdOrder = orderService.createOrder(order);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Order created successfully");
            response.put("type", "success");
            response.put("data", createdOrder);
            logger.info("Order created successfully with ID: {}", createdOrder.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            logger.error("Error creating order: {}", e.getMessage());
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } catch (Exception e) {
            logger.error("Error creating order", e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error creating order: " + e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * GET /api/orders
     * Get all orders
     * @return ResponseEntity containing list of all orders
     */
    @GetMapping
    public ResponseEntity<?> getAllOrders() {
        logger.info("Received request to fetch all orders");
        try {
            List<Order> orders = orderService.getAllOrders();
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Orders retrieved successfully");
            response.put("type", "success");
            response.put("count", orders.size());
            response.put("data", orders);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error retrieving orders", e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error retrieving orders: " + e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * GET /api/orders/{id}
     * Get order by ID
     * @param id the order ID
     * @return ResponseEntity containing the order
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getOrderById(@PathVariable String id) {
        logger.info("Received request to fetch order with ID: {}", id);
        try {
            Optional<Order> order = orderService.getOrderById(id);
            if (order.isPresent()) {
                Map<String, Object> response = new HashMap<>();
                response.put("message", "Order retrieved successfully");
                response.put("type", "success");
                response.put("data", order.get());
                return ResponseEntity.ok(response);
            } else {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("message", "Order not found with ID: " + id);
                errorResponse.put("type", "error");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
            }
        } catch (Exception e) {
            logger.error("Error retrieving order with ID: {}", id, e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error retrieving order: " + e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * GET /api/orders/medecin/{medecinId}
     * Get all orders by medecin
     * @param medecinId the doctor ID
     * @return ResponseEntity containing list of orders
     */
    @GetMapping("/medecin/{medecinId}")
    public ResponseEntity<?> getOrdersByMedecin(@PathVariable String medecinId) {
        logger.info("Received request to fetch orders for medecin: {}", medecinId);
        try {
            List<Order> orders = orderService.getOrdersByMedecin(medecinId);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Orders retrieved successfully");
            response.put("type", "success");
            response.put("count", orders.size());
            response.put("data", orders);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error retrieving orders for medecin: {}", medecinId, e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error retrieving orders: " + e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * GET /api/orders/pending
     * Get all pending orders (for pharmacist)
     * @return ResponseEntity containing list of pending orders
     */
    @GetMapping("/pending")
    public ResponseEntity<?> getPendingOrders() {
        logger.info("Received request to fetch pending orders");
        try {
            List<Order> orders = orderService.getPendingOrders();
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Pending orders retrieved successfully");
            response.put("type", "success");
            response.put("count", orders.size());
            response.put("data", orders);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error retrieving pending orders", e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error retrieving pending orders: " + e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * GET /api/orders/validated
     * Get all validated orders (for patients)
     * @return ResponseEntity containing list of validated orders
     */
    @GetMapping("/validated")
    public ResponseEntity<?> getValidatedOrders() {
        logger.info("Received request to fetch validated orders");
        try {
            List<Order> orders = orderService.getValidatedOrders();
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Validated orders retrieved successfully");
            response.put("type", "success");
            response.put("count", orders.size());
            response.put("data", orders);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error retrieving validated orders", e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error retrieving validated orders: " + e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * GET /api/orders/patient/{patientId}/validated
     * Get validated orders by patient ID
     * @param patientId the patient ID
     * @return ResponseEntity containing list of validated orders
     */
    @GetMapping("/patient/{patientId}/validated")
    public ResponseEntity<?> getValidatedOrdersByPatient(@PathVariable String patientId) {
        logger.info("Received request to fetch validated orders for patient: {}", patientId);
        try {
            List<Order> orders = orderService.getValidatedOrdersByPatient(patientId);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Validated orders retrieved successfully");
            response.put("type", "success");
            response.put("count", orders.size());
            response.put("data", orders);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error retrieving validated orders for patient: {}", patientId, e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error retrieving orders: " + e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * PUT /api/orders/{id}/validate
     * Validate an order (pharmacist action)
     * @param id the order ID
     * @return ResponseEntity containing the updated order
     */
    @PutMapping("/{id}/validate")
    public ResponseEntity<?> validateOrder(@PathVariable String id) {
        logger.info("Received request to validate order with ID: {}", id);
        try {
            Order updatedOrder = orderService.validateOrder(id);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Order validated successfully");
            response.put("type", "success");
            response.put("data", updatedOrder);
            logger.info("Order validated successfully with ID: {}", id);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            logger.error("Error validating order: {}", e.getMessage());
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } catch (Exception e) {
            logger.error("Error validating order", e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error validating order: " + e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * PUT /api/orders/{id}/reject
     * Reject an order (pharmacist action)
     * @param id the order ID
     * @return ResponseEntity containing the updated order
     */
    @PutMapping("/{id}/reject")
    public ResponseEntity<?> rejectOrder(@PathVariable String id) {
        logger.info("Received request to reject order with ID: {}", id);
        try {
            Order updatedOrder = orderService.rejectOrder(id);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Order rejected successfully");
            response.put("type", "success");
            response.put("data", updatedOrder);
            logger.info("Order rejected successfully with ID: {}", id);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            logger.error("Error rejecting order: {}", e.getMessage());
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } catch (Exception e) {
            logger.error("Error rejecting order", e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error rejecting order: " + e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * PUT /api/orders/{id}/cancel
     * Cancel an order (doctor action)
     * @param id the order ID
     * @return ResponseEntity containing the updated order
     */
    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelOrder(@PathVariable String id) {
        logger.info("Received request to cancel order with ID: {}", id);
        try {
            Order updatedOrder = orderService.cancelOrder(id);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Order cancelled successfully");
            response.put("type", "success");
            response.put("data", updatedOrder);
            logger.info("Order cancelled successfully with ID: {}", id);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            logger.error("Error cancelling order: {}", e.getMessage());
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } catch (Exception e) {
            logger.error("Error cancelling order", e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error cancelling order: " + e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * GET /api/orders/status/{statut}
     * Get orders by status
     * @param statut the order status
     * @return ResponseEntity containing list of orders
     */
    @GetMapping("/status/{statut}")
    public ResponseEntity<?> getOrdersByStatus(@PathVariable String statut) {
        logger.info("Received request to fetch orders with status: {}", statut);
        try {
            List<Order> orders = orderService.getOrdersByStatus(statut);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Orders retrieved successfully");
            response.put("type", "success");
            response.put("count", orders.size());
            response.put("data", orders);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error retrieving orders with status: {}", statut, e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error retrieving orders: " + e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}

