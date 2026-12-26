package com.buildtrack.buildtrakbakend.invitation.dto;

import jakarta.validation.constraints.NotNull;

public class CreateInvitationRequest {

    @NotNull(message = "User ID is required")
    private Long userId;

    public CreateInvitationRequest() {
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
