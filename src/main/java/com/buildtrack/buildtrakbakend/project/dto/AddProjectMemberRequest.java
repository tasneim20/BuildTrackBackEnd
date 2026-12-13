package com.buildtrack.buildtrakbakend.project.dto;

import jakarta.validation.constraints.NotNull;

public class AddProjectMemberRequest {

    @NotNull(message = "User ID is required")
    private Long userId;

    public AddProjectMemberRequest() {
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
