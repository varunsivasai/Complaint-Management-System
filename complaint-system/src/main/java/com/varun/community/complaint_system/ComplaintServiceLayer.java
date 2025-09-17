package com.varun.community.complaint_system;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ComplaintServiceLayer {

    @Autowired
    private ComplaintRepository complaintRepo;

    public Complaint addComplaint(Complaint complaint, MultipartFile photo) {
        try {
            // Handle photo if provided
            if (photo != null && !photo.isEmpty()) {
                complaint.setPhoto(photo.getBytes());
            }

            // Set default status if not set
            if (complaint.getStatus() == null || complaint.getStatus().trim().isEmpty()) {
                complaint.setStatus("PENDING");
            }

            return complaintRepo.save(complaint);
        } catch (IOException e) {
            throw new RuntimeException("Failed to process photo", e);
        }
    }

    public List<Complaint> getAllComplaints() {
        return complaintRepo.findAll();
    }

    public Complaint getComplaintById(Long id) {
        return complaintRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found with id: " + id));
    }


    public Complaint updateComplaintStatus(Long id, String status) {
        Complaint user = complaintRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        user.setStatus(status);
        return complaintRepo.save(user);
    }


    public List<Complaint> searchComplaints(String username, String phonenumber, Long id, String issuedescription) {
        return complaintRepo.findAll().stream()
                .filter(c -> username == null || c.getUsername().equalsIgnoreCase(username))
                .filter(c -> phonenumber == null || c.getPhoneNumber().equalsIgnoreCase(phonenumber))
                .filter(c -> id == null || c.getId().equals(id))
                .filter(c -> issuedescription == null || c.getIssueDescription().toLowerCase().contains(issuedescription.toLowerCase()))
                .collect(Collectors.toList());
    }

}