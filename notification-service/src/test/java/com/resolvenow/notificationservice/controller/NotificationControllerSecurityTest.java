package com.resolvenow.notificationservice.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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

import com.resolvenow.notificationservice.config.SecurityConfig;
import com.resolvenow.notificationservice.entity.Notification;
import com.resolvenow.notificationservice.security.JwtAuthenticationFilter;
import com.resolvenow.notificationservice.security.JwtUtil;
import com.resolvenow.notificationservice.service.NotificationService;

@WebMvcTest(NotificationController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, JwtUtil.class})
class NotificationControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NotificationService notificationService;

    @Autowired
    private JwtUtil jwtUtil;

    private String userToken;
    private String otherUserToken;
    private String adminToken;

    @BeforeEach
    void setUp() {
        userToken = "Bearer " + jwtUtil.generateToken("user1", "USER", 101L);
        otherUserToken = "Bearer " + jwtUtil.generateToken("user2", "USER", 202L);
        adminToken = "Bearer " + jwtUtil.generateToken("admin", "ADMIN", 1L);
    }

    @Test
    void requestWithoutJwt_ShouldReturn401() throws Exception {
        mockMvc.perform(get("/notifications"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void user_CanViewOwnNotificationById() throws Exception {
        Notification notification = new Notification(101L, 1L, "Complaint assigned", "UNREAD");
        notification.setNotificationId(1L);

        when(notificationService.getNotificationById(1L)).thenReturn(notification);

        mockMvc.perform(get("/notifications/1")
                .header("Authorization", userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notificationId").value(1))
                .andExpect(jsonPath("$.userId").value(101));
    }

    @Test
    void user_CannotViewAnotherUsersNotificationById() throws Exception {
        Notification notification = new Notification(202L, 2L, "Other user's notification", "UNREAD");
        notification.setNotificationId(2L);

        when(notificationService.getNotificationById(2L)).thenReturn(notification);

        mockMvc.perform(get("/notifications/2")
                .header("Authorization", userToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void user_CannotRequestAnotherUsersNotificationsByChangingUserIdInUrl() throws Exception {
        mockMvc.perform(get("/notifications/user/202")
                .header("Authorization", userToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void user_CanRequestOwnNotificationsByUserEndpoint() throws Exception {
        Notification notification = new Notification(101L, 1L, "Complaint assigned", "UNREAD");
        notification.setNotificationId(1L);

        when(notificationService.getNotificationsByUser(101L)).thenReturn(List.of(notification));

        mockMvc.perform(get("/notifications/user/101")
                .header("Authorization", userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].notificationId").value(1));
    }

    @Test
    void user_CanUpdateOwnNotificationStatus() throws Exception {
        Notification notification = new Notification(101L, 1L, "Complaint assigned", "UNREAD");
        notification.setNotificationId(1L);

        Notification updated = new Notification(101L, 1L, "Complaint assigned", "READ");
        updated.setNotificationId(1L);

        when(notificationService.getNotificationById(1L)).thenReturn(notification);
        when(notificationService.updateStatus(1L, "READ")).thenReturn(updated);

        mockMvc.perform(put("/notifications/1/status")
                .header("Authorization", userToken)
                .param("status", "READ"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("READ"));
    }

    @Test
    void user_CannotUpdateAnotherUsersNotificationStatus() throws Exception {
        Notification notification = new Notification(202L, 2L, "Other notification", "UNREAD");
        notification.setNotificationId(2L);

        when(notificationService.getNotificationById(2L)).thenReturn(notification);

        mockMvc.perform(put("/notifications/2/status")
                .header("Authorization", userToken)
                .param("status", "READ"))
                .andExpect(status().isForbidden());

        verify(notificationService, never()).updateStatus(eq(2L), any());
    }

    @Test
    void user_CannotDeleteNotification() throws Exception {
        mockMvc.perform(delete("/notifications/1")
                .header("Authorization", userToken))
                .andExpect(status().isForbidden());

        verify(notificationService, never()).deleteNotification(any());
    }

    @Test
    void admin_CanDeleteNotification() throws Exception {
        mockMvc.perform(delete("/notifications/1")
                .header("Authorization", adminToken))
                .andExpect(status().isOk());

        verify(notificationService).deleteNotification(1L);
    }
}
