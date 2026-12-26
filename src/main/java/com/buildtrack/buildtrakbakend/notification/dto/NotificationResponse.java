package com.buildtrack.buildtrakbakend.notification.dto;

import com.buildtrack.buildtrakbakend.notification.enums.NotificationType;

import java.time.LocalDateTime;

public class NotificationResponse {

    private Long id;
    private NotificationType type;
    private String message;
    private Long projectId;
    private String projectName;

    // Set only while an invitation is still answerable, so the client knows
    // whether to draw Accept / Decline on this notification.
    private Long invitationId;
    private boolean actionable;

    private boolean read;
    private LocalDateTime createdAt;

    public NotificationResponse(
            Long id,
            NotificationType type,
            String message,
            Long projectId,
            String projectName,
            Long invitationId,
            boolean actionable,
            boolean read,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.type = type;
        this.message = message;
        this.projectId = projectId;
        this.projectName = projectName;
        this.invitationId = invitationId;
        this.actionable = actionable;
        this.read = read;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public NotificationType getType() {
        return type;
    }

    public String getMessage() {
        return message;
    }

    public Long getProjectId() {
        return projectId;
    }

    public String getProjectName() {
        return projectName;
    }

    public Long getInvitationId() {
        return invitationId;
    }

    public boolean isActionable() {
        return actionable;
    }

    public boolean isRead() {
        return read;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
