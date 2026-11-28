package com.resolvenow.complaintservice.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.resolvenow.complaintservice.config.SecurityConfig;
import com.resolvenow.complaintservice.entity.Complaint;
import com.resolvenow.complaintservice.security.JwtAuthenticationFilter;
import com.resolvenow.complaintservice.security.JwtUtil;
import com.resolvenow.complaintservice.service.ComplaintService;

@WebMvcTest(ComplaintController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, JwtUtil.class})
class ComplaintControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ComplaintService complaintService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    private String userToken;
    private String otherUserToken;
    private String agentToken;
    private String adminToken;

    @BeforeEach
    void setUp() {
        userToken = "Bearer " + jwtUtil.generateToken("user1", "USER", 101L);
        otherUserToken = "Bearer " + jwtUtil.generateToken("user2", "USER", 202L);
        agentToken = "Bearer " + jwtUtil.generateToken("ravi", "AGENT", 303L);
        adminToken = "Bearer " + jwtUtil.generateToken("admin", "ADMIN", 1L);
    }

    @Test
    void requestWithoutJwt_ShouldReturn401() throws Exception {
        mockMvc.perform(get("/complaints"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void user_CanViewOwnComplaint() throws Exception {
        Complaint complaint = new Complaint(101L, "My internet is down", "CREATED");
        complaint.setComplaintId(1L);

        when(complaintService.getComplaintById(1L)).thenReturn(complaint);

        mockMvc.perform(get("/complaints/1")
                .header("Authorization", userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.complaintId").value(1))
                .andExpect(jsonPath("$.userId").value(101));
    }

    @Test
    void user_CannotAccessAnotherUsersComplaint() throws Exception {
        Complaint complaint = new Complaint(202L, "Other user's complaint", "CREATED");
        complaint.setComplaintId(2L);

        when(complaintService.getComplaintById(2L)).thenReturn(complaint);

        mockMvc.perform(get("/complaints/2")
                .header("Authorization", userToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void user_CannotUpdateComplaintStatus() throws Exception {
        mockMvc.perform(put("/complaints/1/status")
                .header("Authorization", userToken)
                .param("status", "IN_PROGRESS"))
                .andExpect(status().isForbidden());

        verify(complaintService, never()).updateStatus(any(), any());
    }

    @Test
    void agent_CannotUpdateUnassignedComplaint() throws Exception {
        when(complaintService.isComplaintAssignedToAgent(1L, "ravi")).thenReturn(false);

        mockMvc.perform(put("/complaints/1/status")
                .header("Authorization", agentToken)
                .param("status", "IN_PROGRESS"))
                .andExpect(status().isForbidden());

        verify(complaintService, never()).updateStatus(any(), any());
    }

    @Test
    void agent_CanUpdateAssignedComplaint() throws Exception {
        when(complaintService.isComplaintAssignedToAgent(1L, "ravi")).thenReturn(true);
        Complaint updated = new Complaint(101L, "Internet issue", "IN_PROGRESS");
        updated.setComplaintId(1L);

        when(complaintService.updateStatus(1L, "IN_PROGRESS")).thenReturn(updated);

        mockMvc.perform(put("/complaints/1/status")
                .header("Authorization", agentToken)
                .param("status", "IN_PROGRESS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    void admin_CanDeleteComplaint() throws Exception {
        mockMvc.perform(delete("/complaints/1")
                .header("Authorization", adminToken))
                .andExpect(status().isOk());

        verify(complaintService).deleteComplaint(1L);
    }

    @Test
    void user_CannotDeleteComplaint() throws Exception {
        mockMvc.perform(delete("/complaints/1")
                .header("Authorization", userToken))
                .andExpect(status().isForbidden());

        verify(complaintService, never()).deleteComplaint(any());
    }

    @Test
    void agent_CannotDeleteComplaint() throws Exception {
        mockMvc.perform(delete("/complaints/1")
                .header("Authorization", agentToken))
                .andExpect(status().isForbidden());

        verify(complaintService, never()).deleteComplaint(any());
    }

    @Test
    void invalidComplaintStatus_ShouldBeRejectedWithBadRequest() throws Exception {
        mockMvc.perform(put("/complaints/1/status")
                .header("Authorization", adminToken)
                .param("status", "HACKED_STATUS"))
                .andExpect(status().isBadRequest());
    }
}
