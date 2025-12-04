package com.example.server.controllers;

import com.example.server.model.MedicalDocument;
import com.example.server.service.MedicalDocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.io.File;
import org.springframework.util.StringUtils;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

/**
 * REST Controller for Medical Document management.
 * Base path: /api/medical-documents
 */
@CrossOrigin(origins = { "http://localhost:5174", "http://localhost:5173", "http://localhost:8080" }, allowedHeaders = "*", allowCredentials = "true")
@RestController
@RequestMapping("/api/medical-documents")
public class MedicalDocumentController {
    private static final Logger logger = LoggerFactory.getLogger(MedicalDocumentController.class);
    private static final String UPLOAD_DIR = "uploads/medical";
    private Path uploadPath;

    @Autowired
    private MedicalDocumentService medicalDocumentService;

    @PostConstruct
    public void init() {
        try {
            String projectRoot = new File("").getAbsolutePath();
            uploadPath = Paths.get(projectRoot, UPLOAD_DIR).toAbsolutePath().normalize();

            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
                logger.info("Created medical documents upload directory at: {}", uploadPath);
            } else {
                logger.info("Medical documents upload directory already exists at: {}", uploadPath);
            }
        } catch (IOException e) {
            logger.error("Could not create medical documents upload directory!", e);
        }
    }

    /**
     * POST /api/medical-documents/upload
     * Upload a medical document
     */
    @PostMapping("/upload")
    public ResponseEntity<?> uploadMedicalDocument(
            @RequestParam("titre") String titre,
            @RequestParam("type") String type,
            @RequestParam("patientId") String patientId,
            @RequestParam("medecinId") String medecinId,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam("file") MultipartFile file) {

        try {
            logger.info("Uploading medical document: titre={}, type={}, patientId={}, medecinId={}", 
                titre, type, patientId, medecinId);

            if (file == null || file.isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "File is required");
                return ResponseEntity.badRequest().body(error);
            }

            // Get file extension
            String originalFilename = StringUtils.cleanPath(file.getOriginalFilename() != null ? file.getOriginalFilename() : "");
            String fileExtension = "";
            if (originalFilename.contains(".")) {
                fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            // Generate unique filename
            String newFilename = UUID.randomUUID().toString() + fileExtension;

            // Save file
            Path filePath = uploadPath.resolve(newFilename);
            Files.copy(file.getInputStream(), filePath);

            String urlFichier = UPLOAD_DIR + "/" + newFilename;
            logger.info("File saved at: {}", filePath.toString());

            // Create and save medical document
            MedicalDocument document = new MedicalDocument();
            document.setTitre(titre);
            document.setType(type);
            document.setUrlFichier(urlFichier);
            document.setPatientId(patientId);
            document.setMedecinId(medecinId);
            document.setDescription(description);
            document.setDateUpload(new java.util.Date());

            MedicalDocument savedDocument = medicalDocumentService.createMedicalDocument(document);
            logger.info("Medical document saved successfully with ID: {}", savedDocument.getId());

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Medical document uploaded successfully");
            response.put("type", "success");
            response.put("data", savedDocument);

            return ResponseEntity.ok(response);
        } catch (IOException e) {
            logger.error("Error handling file upload", e);
            Map<String, String> error = new HashMap<>();
            error.put("message", "Error handling file upload: " + e.getMessage());
            error.put("type", "error");
            return ResponseEntity.badRequest().body(error);
        } catch (Exception e) {
            logger.error("Error uploading medical document", e);
            Map<String, String> error = new HashMap<>();
            error.put("message", "Error uploading medical document: " + e.getMessage());
            error.put("type", "error");
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * GET /api/medical-documents/patient/{patientId}
     * Get all medical documents for a patient
     */
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<?> getMedicalDocumentsByPatient(@PathVariable String patientId) {
        logger.info("Received request to fetch medical documents for patient: {}", patientId);
        try {
            List<MedicalDocument> documents = medicalDocumentService.getMedicalDocumentsByPatient(patientId);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Medical documents retrieved successfully");
            response.put("type", "success");
            response.put("count", documents.size());
            response.put("data", documents);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error retrieving medical documents", e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error retrieving medical documents: " + e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * GET /api/medical-documents/medecin/{medecinId}
     * Get all medical documents uploaded by a doctor
     */
    @GetMapping("/medecin/{medecinId}")
    public ResponseEntity<?> getMedicalDocumentsByMedecin(@PathVariable String medecinId) {
        logger.info("Received request to fetch medical documents for doctor: {}", medecinId);
        try {
            List<MedicalDocument> documents = medicalDocumentService.getMedicalDocumentsByMedecin(medecinId);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Medical documents retrieved successfully");
            response.put("type", "success");
            response.put("count", documents.size());
            response.put("data", documents);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error retrieving medical documents", e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error retrieving medical documents: " + e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * GET /api/medical-documents/patient/{patientId}/medecin/{medecinId}
     * Get medical documents for a patient uploaded by a specific doctor
     */
    @GetMapping("/patient/{patientId}/medecin/{medecinId}")
    public ResponseEntity<?> getMedicalDocumentsByPatientAndMedecin(
            @PathVariable String patientId,
            @PathVariable String medecinId) {
        logger.info("Received request to fetch medical documents for patient: {} and doctor: {}", patientId, medecinId);
        try {
            List<MedicalDocument> documents = medicalDocumentService.getMedicalDocumentsByPatientAndMedecin(patientId, medecinId);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Medical documents retrieved successfully");
            response.put("type", "success");
            response.put("count", documents.size());
            response.put("data", documents);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error retrieving medical documents", e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error retrieving medical documents: " + e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * GET /api/medical-documents/{id}/download
     * Download a medical document
     */
    @GetMapping("/{id}/download")
    public ResponseEntity<?> downloadMedicalDocument(@PathVariable String id) {
        try {
            logger.info("Downloading medical document with ID: {}", id);

            MedicalDocument document = medicalDocumentService.getMedicalDocumentById(id);
            String fileUrl = document.getUrlFichier();

            if (fileUrl == null || fileUrl.isEmpty()) {
                logger.error("Document URL is empty for document ID: {}", id);
                return ResponseEntity.badRequest().body("Document URL is empty");
            }

            // Handle local file
            logger.info("Processing local file: {}", fileUrl);
            String filename = fileUrl.replace(UPLOAD_DIR + "/", "");
            Path filePath = uploadPath.resolve(filename);
            logger.info("Local file path: {}", filePath);

            if (!Files.exists(filePath)) {
                logger.error("File does not exist at path: {}", filePath);
                return ResponseEntity.status(404).body("File not found");
            }

            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                logger.error("File exists but is not readable at path: {}", filePath);
                return ResponseEntity.status(500).body("File exists but is not readable");
            }

            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }
            logger.info("Content type for local file: {}", contentType);

            String fileExtension = "";
            if (filename.contains(".")) {
                fileExtension = filename.substring(filename.lastIndexOf("."));
            }
            String downloadFilename = document.getTitre() + fileExtension;
            logger.info("Download filename for local file: {}", downloadFilename);

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + downloadFilename + "\"")
                    .header(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, "Content-Disposition")
                    .body(resource);
        } catch (Exception e) {
            logger.error("Error downloading medical document: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body("Error downloading medical document: " + e.getMessage());
        }
    }

    /**
     * DELETE /api/medical-documents/{id}
     * Delete a medical document
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMedicalDocument(@PathVariable String id) {
        logger.info("Received request to delete medical document: {}", id);
        try {
            medicalDocumentService.deleteMedicalDocument(id);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Medical document deleted successfully");
            response.put("type", "success");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error deleting medical document", e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error deleting medical document: " + e.getMessage());
            errorResponse.put("type", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}