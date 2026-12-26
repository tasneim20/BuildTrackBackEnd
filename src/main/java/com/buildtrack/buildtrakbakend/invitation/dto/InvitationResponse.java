package com.buildtrack.buildtrakbakend.invitation.dto;

import com.buildtrack.buildtrakbakend.invitation.enums.InvitationStatus;

import java.time.LocalDateTime;

public class InvitationResponse {

    private Long id;
    private Long projectId;
    private String projectName;
    private Long invitedUserId;
    private String invitedUserName;
    private String invitedUserEmail;
    private String invitedByName;
    private InvitationStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime respondedAt;

    public InvitationResponse(
            Long id,
            Long projectId,
            String projectName,
            Long invitedUserId,
            String invitedUserName,
            String invitedUserEmail,
            String invitedByName,
            InvitationStatus status,
            LocalDateTime createdAt,
            LocalDateTime respondedAt
    ) {
        this.id = id;
        this.projectId = projectId;
        this.projectName = projectName;
        this.invitedUserId = invitedUserId;
        this.invitedUserName = invitedUserName;
        this.invitedUserEmail = invitedUserEmail;
        this.invitedByName = invitedByName;
        this.status = status;
        this.createdAt = createdAt;
        this.respondedAt = respondedAt;
    }

    public Long getId() {
        return id;
    }

    public Long getProjectId() {
        return projectId;
    }

    public String getProjectName() {
        return projectName;
    }

    public Long getInvitedUserId() {
        return invitedUserId;
    }

    public String getInvitedUserName() {
        return invitedUserName;
    }

    public String getInvitedUserEmail() {
        return invitedUserEmail;
    }

    public String getInvitedByName() {
        return invitedByName;
    }

    public InvitationStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getRespondedAt() {
        return respondedAt;
    }
}
