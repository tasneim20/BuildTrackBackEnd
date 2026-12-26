package com.buildtrack.buildtrakbakend.notification.controller;

import com.buildtrack.buildtrakbakend.common.response.ApiResponse;
import com.buildtrack.buildtrakbakend.notification.dto.NotificationResponse;
import com.buildtrack.buildtrakbakend.notification.service.NotificationService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    // All notifications for the current user, newest first
    @GetMapping
    public ResponseEntity<ApiResponse<List<NotificationResponse>>>
            getMyNotifications() {

        List<NotificationResponse> notifications =
                notificationService.getMyNotifications();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Notifications retrieved successfully",
                        notifications
                )
        );
    }

    // Cheap endpoint for the unread badge, so the client can poll this
    // instead of the whole list.
    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Long>> getUnreadCount() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Unread count retrieved successfully",
                        notificationService.getMyUnreadCount()
                )
        );
    }

    @PatchMapping("/{notificationId}/read")
    public ResponseEntity<ApiResponse<Void>> markAsRead(
            @PathVariable Long notificationId
    ) {

        notificationService.markAsRead(notificationId);

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Notification marked as read", null)
        );
    }

    @PatchMapping("/read-all")
    public ResponseEntity<ApiResponse<Void>> markAllAsRead() {

        notificationService.markAllAsRead();

        return ResponseEntity.ok(
                new ApiResponse<>(true, "All notifications marked as read", null)
        );
    }
}
