package com.resolvenow.complaintservice.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.resolvenow.complaintservice.dto.AssignmentRequest;
import com.resolvenow.complaintservice.dto.AssignmentResponse;

@FeignClient(name = "assignment-service")
public interface AssignmentClient {

    @PostMapping("/assignments")
    void createAssignment(@RequestBody AssignmentRequest request);

    @GetMapping("/assignments/employee/{assignedTo}")
    List<AssignmentResponse> getAssignmentsByEmployee(@PathVariable("assignedTo") String assignedTo);

    @GetMapping("/assignments/complaint/{complaintId}")
    List<AssignmentResponse> getAssignmentsByComplaint(@PathVariable("complaintId") Long complaintId);
}