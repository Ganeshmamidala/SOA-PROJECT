package com.resolvenow.complaintservice.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.resolvenow.complaintservice.dto.ComplaintStatus;
import com.resolvenow.complaintservice.entity.Complaint;
import com.resolvenow.complaintservice.security.SecurityUtils;
import com.resolvenow.complaintservice.security.UserPrincipal;
import com.resolvenow.complaintservice.service.ComplaintService;

@RestController
@RequestMapping("/complaints")
public class ComplaintController {

    private final ComplaintService complaintService;

    @Value("${eureka.instance.instance-id:complaint-service-test}")
    private String instanceId;

    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    // Create a new complaint
    @PostMapping
    public ResponseEntity<?> createComplaint(@jakarta.validation.Valid @RequestBody Complaint complaint) {

        System.out.println("========================================");
        System.out.println("CREATE COMPLAINT");
        System.out.println("REQUEST HANDLED BY: " + instanceId);
        System.out.println("========================================");

        UserPrincipal currentUser = SecurityUtils.getCurrentUser();

        if (currentUser != null) {
            if (currentUser.isAgent()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Agents cannot create complaints");
            }
            if (currentUser.isUser() || complaint.getUserId() == null) {
                // Never trust userId from client body for regular users
                complaint.setUserId(currentUser.getUserId());
            }
        }

        return ResponseEntity.ok(
                complaintService.createComplaint(complaint)
        );
    }

    // Get all complaints based on role
    @GetMapping
    public ResponseEntity<List<Complaint>> getAllComplaints() {

        System.out.println("========================================");
        System.out.println("GET ALL COMPLAINTS");
        System.out.println("REQUEST HANDLED BY: " + instanceId);
        System.out.println("========================================");

        UserPrincipal currentUser = SecurityUtils.getCurrentUser();

        if (currentUser != null) {
            if (currentUser.isUser()) {
                // USER can view only their own complaints
                return ResponseEntity.ok(
                        complaintService.getComplaintsByUser(currentUser.getUserId())
                );
            } else if (currentUser.isAgent()) {
                // AGENT can view only complaints assigned to them
                return ResponseEntity.ok(
                        complaintService.getComplaintsForAgent(currentUser.getUsername())
                );
            }
        }

        // ADMIN or internal service can view all complaints
        return ResponseEntity.ok(
                complaintService.getAllComplaints()
        );
    }

    // Get complaint by ID
    @GetMapping("/{complaintId}")
    public ResponseEntity<?> getComplaintById(@PathVariable Long complaintId) {

        System.out.println("========================================");
        System.out.println("GET COMPLAINT BY ID: " + complaintId);
        System.out.println("REQUEST HANDLED BY: " + instanceId);
        System.out.println("========================================");

        Complaint complaint = complaintService.getComplaintById(complaintId);
        UserPrincipal currentUser = SecurityUtils.getCurrentUser();

        if (currentUser != null) {
            if (currentUser.isUser()) {
                // USER can view only their own complaint
                if (complaint.getUserId() == null || !complaint.getUserId().equals(currentUser.getUserId())) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body("Access denied: You can only view your own complaints");
                }
            } else if (currentUser.isAgent()) {
                // AGENT can view only complaints assigned to them
                boolean isAssigned = complaintService.isComplaintAssignedToAgent(
                        complaintId,
                        currentUser.getUsername()
                );
                if (!isAssigned) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body("Access denied: This complaint is not assigned to you");
                }
            }
        }

        return ResponseEntity.ok(complaint);
    }

    // Get complaints of a particular user
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getComplaintsByUser(@PathVariable Long userId) {

        System.out.println("========================================");
        System.out.println("GET COMPLAINTS FOR USER: " + userId);
        System.out.println("REQUEST HANDLED BY: " + instanceId);
        System.out.println("========================================");

        UserPrincipal currentUser = SecurityUtils.getCurrentUser();

        if (currentUser != null) {
            if (currentUser.isUser() && !userId.equals(currentUser.getUserId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Access denied: You cannot view other users' complaints");
            }
            if (currentUser.isAgent()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Access denied: Agents cannot query complaints by arbitrary user ID");
            }
        }

        return ResponseEntity.ok(
                complaintService.getComplaintsByUser(userId)
        );
    }

    // Update complaint status
    @PutMapping("/{complaintId}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable Long complaintId,
            @RequestParam String status) {

        System.out.println("========================================");
        System.out.println("UPDATE COMPLAINT STATUS");
        System.out.println("COMPLAINT ID: " + complaintId);
        System.out.println("NEW STATUS: " + status);
        System.out.println("REQUEST HANDLED BY: " + instanceId);
        System.out.println("========================================");

        if (!ComplaintStatus.isValid(status)) {
            return ResponseEntity.badRequest()
                    .body("Invalid complaint status: " + status);
        }

        UserPrincipal currentUser = SecurityUtils.getCurrentUser();

        if (currentUser != null) {
            if (currentUser.isUser()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Access denied: Users cannot update complaint status");
            }

            if (currentUser.isAgent()) {
                boolean isAssigned = complaintService.isComplaintAssignedToAgent(
                        complaintId,
                        currentUser.getUsername()
                );
                if (!isAssigned) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body("Access denied: You can only update complaints assigned to you");
                }
            }
        }

        return ResponseEntity.ok(
                complaintService.updateStatus(complaintId, status)
        );
    }

    // Delete complaint
    @DeleteMapping("/{complaintId}")
    public ResponseEntity<?> deleteComplaint(@PathVariable Long complaintId) {

        System.out.println("========================================");
        System.out.println("DELETE COMPLAINT: " + complaintId);
        System.out.println("REQUEST HANDLED BY: " + instanceId);
        System.out.println("========================================");

        UserPrincipal currentUser = SecurityUtils.getCurrentUser();

        if (currentUser != null && !currentUser.isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Access denied: Only administrators can delete complaints");
        }

        complaintService.deleteComplaint(complaintId);

        return ResponseEntity.ok(
                "Complaint deleted successfully"
        );
    }
}