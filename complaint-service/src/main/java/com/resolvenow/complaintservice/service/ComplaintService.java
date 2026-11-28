package com.resolvenow.complaintservice.service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.resolvenow.complaintservice.client.AssignmentClient;
import com.resolvenow.complaintservice.client.NotificationClient;
import com.resolvenow.complaintservice.dto.AssignmentRequest;
import com.resolvenow.complaintservice.dto.AssignmentResponse;
import com.resolvenow.complaintservice.dto.ComplaintStatus;
import com.resolvenow.complaintservice.dto.NotificationRequest;
import com.resolvenow.complaintservice.entity.Complaint;
import com.resolvenow.complaintservice.repository.ComplaintRepository;

@Service
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final AssignmentClient assignmentClient;
    private final NotificationClient notificationClient;

    public ComplaintService(
            ComplaintRepository complaintRepository,
            AssignmentClient assignmentClient,
            NotificationClient notificationClient) {

        this.complaintRepository = complaintRepository;
        this.assignmentClient = assignmentClient;
        this.notificationClient = notificationClient;
    }

    // Create a new complaint with authenticated user ID
    @Transactional
    public Complaint createComplaint(Complaint complaint, Long authenticatedUserId) {
        if (authenticatedUserId != null) {
            complaint.setUserId(authenticatedUserId);
        }
        return createComplaint(complaint);
    }

    // Create a new complaint
    @Transactional
    public Complaint createComplaint(Complaint complaint) {

        complaint.setStatus("CREATED");

        // First save the complaint
        Complaint savedComplaint = complaintRepository.save(complaint);

        // Decide department and employee based on complaint description
        String description = savedComplaint.getDescription() != null
                ? savedComplaint.getDescription().toLowerCase()
                : "";

        String assignedTo;
        String department;

        if (description.contains("internet")
                || description.contains("wifi")
                || description.contains("network")) {

            assignedTo = "Ravi";
            department = "Network";

        } else if (description.contains("payment")
                || description.contains("refund")
                || description.contains("billing")) {

            assignedTo = "Priya";
            department = "Finance";

        } else if (description.contains("account")
                || description.contains("login")
                || description.contains("password")) {

            assignedTo = "Arjun";
            department = "IT Support";

        } else {

            assignedTo = "Rahul";
            department = "General Support";
        }

        // Create assignment automatically
        AssignmentRequest assignmentRequest =
                new AssignmentRequest(
                        savedComplaint.getComplaintId(),
                        savedComplaint.getUserId(),
                        assignedTo,
                        department
                );

        try {
            assignmentClient.createAssignment(assignmentRequest);
        } catch (Exception e) {
            // Log warning while keeping complaint created
            System.err.println("Warning: failed to create automatic assignment: " + e.getMessage());
        }

        return savedComplaint;
    }

    // Get all complaints
    public List<Complaint> getAllComplaints() {
        return complaintRepository.findAll();
    }

    // Get complaint by ID
    public Complaint getComplaintById(Long complaintId) {
        return complaintRepository.findById(complaintId)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));
    }

    // Get complaints by user
    public List<Complaint> getComplaintsByUser(Long userId) {
        return complaintRepository.findByUserId(userId);
    }

    // Get complaints assigned to a specific agent
    public List<Complaint> getComplaintsForAgent(String agentUsername) {
        try {
            List<AssignmentResponse> assignments =
                    assignmentClient.getAssignmentsByEmployee(agentUsername);

            if (assignments == null || assignments.isEmpty()) {
                return Collections.emptyList();
            }

            List<Long> complaintIds = assignments.stream()
                    .map(AssignmentResponse::getComplaintId)
                    .filter(id -> id != null)
                    .distinct()
                    .collect(Collectors.toList());

            if (complaintIds.isEmpty()) {
                return Collections.emptyList();
            }

            return complaintRepository.findAllById(complaintIds);
        } catch (Exception e) {
            System.err.println("Failed to fetch assignments for agent: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    // Check if complaint is assigned to an agent (case-insensitive)
    public boolean isComplaintAssignedToAgent(Long complaintId, String agentUsername) {
        if (agentUsername == null || complaintId == null) {
            return false;
        }

        try {
            List<AssignmentResponse> assignments =
                    assignmentClient.getAssignmentsByComplaint(complaintId);

            if (assignments == null || assignments.isEmpty()) {
                return false;
            }

            return assignments.stream()
                    .anyMatch(a -> a.getAssignedTo() != null
                            && a.getAssignedTo().equalsIgnoreCase(agentUsername));
        } catch (Exception e) {
            System.err.println("Failed to check complaint assignment: " + e.getMessage());
            return false;
        }
    }

    // Update complaint status
    @Transactional
    public Complaint updateStatus(Long complaintId, String status) {

        if (!ComplaintStatus.isValid(status)) {
            throw new IllegalArgumentException("Invalid complaint status: " + status);
        }

        String normalizedStatus = status.trim().toUpperCase();

        Complaint complaint = getComplaintById(complaintId);
        complaint.setStatus(normalizedStatus);

        Complaint updatedComplaint = complaintRepository.save(complaint);

        // Create notification for complaint owner
        NotificationRequest notificationRequest =
                new NotificationRequest(
                        complaint.getUserId(),
                        complaint.getComplaintId(),
                        "Your complaint status has been updated to " + normalizedStatus + ".",
                        "UNREAD"
                );

        try {
            notificationClient.createNotification(notificationRequest);
        } catch (Exception e) {
            System.err.println("Warning: failed to create notification: " + e.getMessage());
        }

        return updatedComplaint;
    }

    // Delete complaint
    @Transactional
    public void deleteComplaint(Long complaintId) {
        if (!complaintRepository.existsById(complaintId)) {
            throw new RuntimeException("Complaint not found");
        }
        complaintRepository.deleteById(complaintId);
    }
}