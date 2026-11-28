package com.resolvenow.notificationservice.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.resolvenow.notificationservice.entity.Notification;
import com.resolvenow.notificationservice.security.SecurityUtils;
import com.resolvenow.notificationservice.security.UserPrincipal;
import com.resolvenow.notificationservice.service.NotificationService;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping
    public ResponseEntity<Notification> createNotification(
            @jakarta.validation.Valid @RequestBody Notification notification) {

        return ResponseEntity.ok(
                notificationService.createNotification(notification)
        );
    }

    @GetMapping
    public ResponseEntity<?> getAllNotifications() {
        UserPrincipal currentUser = SecurityUtils.getCurrentUser();

        if (currentUser != null) {
            if (currentUser.isUser()) {
                // USER can view only their own notifications
                return ResponseEntity.ok(
                        notificationService.getNotificationsByUser(currentUser.getUserId())
                );
            } else if (currentUser.isAgent()) {
                // AGENT can view notifications relevant to them
                return ResponseEntity.ok(
                        notificationService.getNotificationsForAgent(currentUser.getUsername())
                );
            }
        }

        // ADMIN or internal service can view all notifications
        return ResponseEntity.ok(
                notificationService.getAllNotifications()
        );
    }

    @GetMapping("/{notificationId}")
    public ResponseEntity<?> getNotificationById(
            @PathVariable Long notificationId) {

        Notification notification;
        try {
            notification = notificationService.getNotificationById(notificationId);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Notification not found with ID: " + notificationId);
        }
        UserPrincipal currentUser = SecurityUtils.getCurrentUser();

        if (currentUser != null) {
            if (currentUser.isUser()) {
                if (notification.getUserId() == null
                        || !notification.getUserId().equals(currentUser.getUserId())) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body("Access denied: You can view only your own notifications");
                }
            } else if (currentUser.isAgent()) {
                String msg = notification.getMessage() != null
                        ? notification.getMessage().toLowerCase()
                        : "";
                if (!msg.contains(currentUser.getUsername().toLowerCase())) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body("Access denied: This notification is not relevant to you");
                }
            }
        }

        return ResponseEntity.ok(notification);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getNotificationsByUser(
            @PathVariable Long userId) {

        UserPrincipal currentUser = SecurityUtils.getCurrentUser();

        if (currentUser != null) {
            if (currentUser.isUser() && !userId.equals(currentUser.getUserId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Access denied: You cannot view other users' notifications");
            }
            if (currentUser.isAgent()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Access denied: Agents cannot query notifications by arbitrary user ID");
            }
        }

        return ResponseEntity.ok(
                notificationService.getNotificationsByUser(userId)
        );
    }

    @GetMapping("/complaint/{complaintId}")
    public ResponseEntity<?> getNotificationsByComplaint(
            @PathVariable Long complaintId) {

        UserPrincipal currentUser = SecurityUtils.getCurrentUser();
        List<Notification> notifications =
                notificationService.getNotificationsByComplaint(complaintId);

        if (currentUser != null && currentUser.isUser()) {
            notifications = notifications.stream()
                    .filter(n -> n.getUserId() != null && n.getUserId().equals(currentUser.getUserId()))
                    .toList();
        }

        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<?> getNotificationsByStatus(
            @PathVariable String status) {

        UserPrincipal currentUser = SecurityUtils.getCurrentUser();

        if (currentUser != null && currentUser.isUser()) {
            List<Notification> userNotifications =
                    notificationService.getNotificationsByUser(currentUser.getUserId());
            return ResponseEntity.ok(
                    userNotifications.stream()
                            .filter(n -> status.equalsIgnoreCase(n.getStatus()))
                            .toList()
            );
        }

        return ResponseEntity.ok(
                notificationService.getNotificationsByStatus(status)
        );
    }

    @PutMapping("/{notificationId}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable Long notificationId,
            @RequestParam String status) {

        Notification notification;
        try {
            notification = notificationService.getNotificationById(notificationId);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Notification not found with ID: " + notificationId);
        }
        UserPrincipal currentUser = SecurityUtils.getCurrentUser();

        if (currentUser != null && currentUser.isUser()) {
            if (notification.getUserId() == null
                    || !notification.getUserId().equals(currentUser.getUserId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Access denied: You can only update your own notifications");
            }
        }

        return ResponseEntity.ok(
                notificationService.updateStatus(notificationId, status)
        );
    }

    @DeleteMapping("/{notificationId}")
    public ResponseEntity<?> deleteNotification(
            @PathVariable Long notificationId) {

        UserPrincipal currentUser = SecurityUtils.getCurrentUser();

        if (currentUser != null && !currentUser.isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Access denied: Only administrators can delete notifications");
        }

        notificationService.deleteNotification(notificationId);

        return ResponseEntity.ok("Notification deleted successfully");
    }
}