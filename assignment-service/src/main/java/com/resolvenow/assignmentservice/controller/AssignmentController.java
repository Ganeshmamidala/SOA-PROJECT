package com.resolvenow.assignmentservice.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.resolvenow.assignmentservice.entity.Assignment;
import com.resolvenow.assignmentservice.security.SecurityUtils;
import com.resolvenow.assignmentservice.security.UserPrincipal;
import com.resolvenow.assignmentservice.service.AssignmentService;

@RestController
@RequestMapping("/assignments")
public class AssignmentController {

    private final AssignmentService assignmentService;

    public AssignmentController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    // Create a new assignment
    @PostMapping
    public ResponseEntity<?> createAssignment(@jakarta.validation.Valid @RequestBody Assignment assignment) {
        UserPrincipal currentUser = SecurityUtils.getCurrentUser();

        if (currentUser != null && currentUser.isUser()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Users cannot create assignments");
        }

        return ResponseEntity.ok(
                assignmentService.createAssignment(assignment)
        );
    }

    // Get all assignments
    @GetMapping
    public ResponseEntity<?> getAllAssignments() {
        UserPrincipal currentUser = SecurityUtils.getCurrentUser();

        if (currentUser != null) {
            if (currentUser.isUser()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Access denied: Users cannot view assignments");
            } else if (currentUser.isAgent()) {
                // AGENT can retrieve only their own assignments
                return ResponseEntity.ok(
                        assignmentService.getAssignmentsByEmployee(currentUser.getUsername())
                );
            }
        }

        // ADMIN or internal service
        return ResponseEntity.ok(
                assignmentService.getAllAssignments()
        );
    }

    // Get assignment by ID
    @GetMapping("/{assignmentId}")
    public ResponseEntity<?> getAssignmentById(@PathVariable Long assignmentId) {
        UserPrincipal currentUser = SecurityUtils.getCurrentUser();

        if (currentUser != null && currentUser.isUser()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Access denied: Users cannot view assignments");
        }

        Assignment assignment = assignmentService.getAssignmentById(assignmentId);

        if (currentUser != null && currentUser.isAgent()) {
            if (assignment.getAssignedTo() == null
                    || !assignment.getAssignedTo().equalsIgnoreCase(currentUser.getUsername())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Access denied: You cannot view another employee's assignment");
            }
        }

        return ResponseEntity.ok(assignment);
    }

    // Get assignments for a complaint
    @GetMapping("/complaint/{complaintId}")
    public ResponseEntity<?> getAssignmentsByComplaint(@PathVariable Long complaintId) {
        UserPrincipal currentUser = SecurityUtils.getCurrentUser();

        if (currentUser != null && currentUser.isUser()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Access denied: Users cannot view assignments");
        }

        List<Assignment> assignments = assignmentService.getAssignmentsByComplaint(complaintId);

        if (currentUser != null && currentUser.isAgent()) {
            // AGENT can view only assignments assigned to them
            List<Assignment> filtered = assignments.stream()
                    .filter(a -> a.getAssignedTo() != null
                            && a.getAssignedTo().equalsIgnoreCase(currentUser.getUsername()))
                    .collect(Collectors.toList());

            if (filtered.isEmpty()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Access denied: This complaint is not assigned to you");
            }

            return ResponseEntity.ok(filtered);
        }

        return ResponseEntity.ok(assignments);
    }

    // Get assignments for an employee
    @GetMapping("/employee/{assignedTo}")
    public ResponseEntity<?> getAssignmentsByEmployee(@PathVariable String assignedTo) {
        UserPrincipal currentUser = SecurityUtils.getCurrentUser();

        if (currentUser != null) {
            if (currentUser.isUser()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Access denied: Users cannot view assignments");
            }
            if (currentUser.isAgent()) {
                if (!assignedTo.equalsIgnoreCase(currentUser.getUsername())) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body("Access denied: You cannot access another agent's assignments");
                }
            }
        }

        return ResponseEntity.ok(
                assignmentService.getAssignmentsByEmployee(assignedTo)
        );
    }

    // Get assignments for a department
    @GetMapping("/department/{department}")
    public ResponseEntity<?> getAssignmentsByDepartment(@PathVariable String department) {
        UserPrincipal currentUser = SecurityUtils.getCurrentUser();

        if (currentUser != null && !currentUser.isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Access denied: Only administrators can view department assignments");
        }

        return ResponseEntity.ok(
                assignmentService.getAssignmentsByDepartment(department)
        );
    }

    // Delete assignment
    @DeleteMapping("/{assignmentId}")
    public ResponseEntity<?> deleteAssignment(@PathVariable Long assignmentId) {
        UserPrincipal currentUser = SecurityUtils.getCurrentUser();

        if (currentUser != null && !currentUser.isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Access denied: Only administrators can delete assignments");
        }

        assignmentService.deleteAssignment(assignmentId);

        return ResponseEntity.ok(
                "Assignment deleted successfully"
        );
    }
}