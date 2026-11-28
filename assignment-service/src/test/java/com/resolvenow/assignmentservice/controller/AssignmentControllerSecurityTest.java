package com.resolvenow.assignmentservice.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.resolvenow.assignmentservice.config.SecurityConfig;
import com.resolvenow.assignmentservice.entity.Assignment;
import com.resolvenow.assignmentservice.security.JwtAuthenticationFilter;
import com.resolvenow.assignmentservice.security.JwtUtil;
import com.resolvenow.assignmentservice.service.AssignmentService;

@WebMvcTest(AssignmentController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, JwtUtil.class})
class AssignmentControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AssignmentService assignmentService;

    @Autowired
    private JwtUtil jwtUtil;

    private String userToken;
    private String agentToken;
    private String otherAgentToken;
    private String adminToken;

    @BeforeEach
    void setUp() {
        userToken = "Bearer " + jwtUtil.generateToken("user1", "USER", 101L);
        agentToken = "Bearer " + jwtUtil.generateToken("ravi", "AGENT", 202L);
        otherAgentToken = "Bearer " + jwtUtil.generateToken("priya", "AGENT", 303L);
        adminToken = "Bearer " + jwtUtil.generateToken("admin", "ADMIN", 1L);
    }

    @Test
    void requestWithoutJwt_ShouldReturn401() throws Exception {
        mockMvc.perform(get("/assignments"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void user_CannotViewAssignments() throws Exception {
        mockMvc.perform(get("/assignments")
                .header("Authorization", userToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void agent_CanViewOwnAssignmentsByEmployee() throws Exception {
        Assignment assignment = new Assignment(1L, 101L, "Ravi", "Network");
        assignment.setAssignmentId(1L);

        when(assignmentService.getAssignmentsByEmployee("ravi"))
                .thenReturn(List.of(assignment));

        mockMvc.perform(get("/assignments/employee/ravi")
                .header("Authorization", agentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].assignedTo").value("Ravi"));
    }

    @Test
    void agent_CannotViewAnotherEmployeesAssignments() throws Exception {
        mockMvc.perform(get("/assignments/employee/priya")
                .header("Authorization", agentToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void agent_CannotViewAnotherAgentsAssignmentById() throws Exception {
        Assignment assignment = new Assignment(2L, 202L, "Priya", "Finance");
        assignment.setAssignmentId(2L);

        when(assignmentService.getAssignmentById(2L)).thenReturn(assignment);

        mockMvc.perform(get("/assignments/2")
                .header("Authorization", agentToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void agent_CanViewOwnAssignmentById() throws Exception {
        Assignment assignment = new Assignment(1L, 101L, "Ravi", "Network");
        assignment.setAssignmentId(1L);

        when(assignmentService.getAssignmentById(1L)).thenReturn(assignment);

        mockMvc.perform(get("/assignments/1")
                .header("Authorization", agentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assignedTo").value("Ravi"));
    }

    @Test
    void agent_CannotDeleteAssignment() throws Exception {
        mockMvc.perform(delete("/assignments/1")
                .header("Authorization", agentToken))
                .andExpect(status().isForbidden());

        verify(assignmentService, never()).deleteAssignment(any());
    }

    @Test
    void admin_CanDeleteAssignment() throws Exception {
        mockMvc.perform(delete("/assignments/1")
                .header("Authorization", adminToken))
                .andExpect(status().isOk());

        verify(assignmentService).deleteAssignment(1L);
    }

    @Test
    void admin_CanViewAllAssignments() throws Exception {
        Assignment assignment = new Assignment(1L, 101L, "Ravi", "Network");
        assignment.setAssignmentId(1L);

        when(assignmentService.getAllAssignments()).thenReturn(List.of(assignment));

        mockMvc.perform(get("/assignments")
                .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].assignedTo").value("Ravi"));
    }
}
