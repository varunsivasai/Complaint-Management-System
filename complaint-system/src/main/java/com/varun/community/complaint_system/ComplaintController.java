package com.varun.community.complaint_system;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.HttpMediaTypeNotSupportedException;

import java.util.List;

@RestController

@RequestMapping("/complaints")
public class ComplaintController {

    @Autowired
    private ComplaintServiceLayer service;

    @Autowired
    private ObjectMapper objectMapper;

    @GetMapping("/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("Controller is working!");
    }

    // JSON-only endpoint
    @PostMapping(value = "/submit-json", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> addComplaintJson(@RequestBody Complaint complaint) {
        try {
            if (complaint.getUsername() == null || complaint.getUsername().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Username is required");
            }
            if (complaint.getPhoneNumber() == null || complaint.getPhoneNumber().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Phone number is required");
            }
            if (complaint.getIssueDescription() == null || complaint.getIssueDescription().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Issue description is required");
            }

            Complaint savedComplaint = service.addComplaint(complaint, null);
            return ResponseEntity.ok(savedComplaint);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Error while saving complaint: " + e.getMessage());
        }
    }

    // Multipart endpoint with manual JSON parsing
    @PostMapping(value = "/submit", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> addComplaintMultipart(
            @RequestPart("data") String complaintJson,
            @RequestPart(value = "photo", required = false) MultipartFile photo
    ) {
        try {
            Complaint complaint = objectMapper.readValue(complaintJson, Complaint.class);

            System.out.println("Received complaint: " + complaint);
            if (photo != null) {
                System.out.println("Received photo: " + photo.getOriginalFilename());
            }

            Complaint savedComplaint = service.addComplaint(complaint, photo);
            return ResponseEntity.ok(savedComplaint);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Error while processing multipart complaint: " + e.getMessage());
        }
    }

    // Simple form-data endpoint
    @PostMapping(value = "/submit-form")
    public ResponseEntity<?> addComplaintForm(
            @RequestParam("username") String username,
            @RequestParam("phoneNumber") String phoneNumber,
            @RequestParam(value = "email", required = false) String email,
            @RequestParam(value = "address", required = false) String address,
            @RequestParam("issueDescription") String issueDescription,
            @RequestParam(value = "photo", required = false) MultipartFile photo
    ) {
        try {
            Complaint complaint = new Complaint();
            complaint.setUsername(username);
            complaint.setPhoneNumber(phoneNumber);
            complaint.setEmail(email);
            complaint.setAddress(address);
            complaint.setIssueDescription(issueDescription);

            Complaint savedComplaint = service.addComplaint(complaint, photo);
            return ResponseEntity.ok(savedComplaint);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Error while saving complaint: " + e.getMessage());
        }
    }

    @GetMapping("/viewall")
    public ResponseEntity<List<Complaint>> getAllComplaints() {
        try {
            List<Complaint> complaints = service.getAllComplaints();
            return ResponseEntity.ok(complaints);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getComplaintById(@PathVariable Long id) {
        try {
            Complaint complaint = service.getComplaintById(id);
            return ResponseEntity.ok(complaint);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Fallback for unsupported media types
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<String> handleUnsupportedMediaType(HttpMediaTypeNotSupportedException ex) {
        return ResponseEntity
                .status(415)
                .body("Unsupported content type: " + ex.getContentType() +
                        ". Try using 'application/json' or 'multipart/form-data'.");
    }


    @PutMapping("/status")
    public ResponseEntity<?> updateStatus(@RequestParam Long id, @RequestParam String status) {
        try {
            Complaint updatedComplaint = service.updateComplaintStatus(id, status);
            return ResponseEntity.ok(updatedComplaint);
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        }
    }
    @GetMapping("/filter")
    public ResponseEntity<List<Complaint>> filterComplaints(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String phonenumber,
            @RequestParam(required = false) Long id,
            @RequestParam(required = false) String issuedescription
    ) {
        List<Complaint> results = service.searchComplaints(username, phonenumber, id, issuedescription);
        return results.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(results);
    }



    }

