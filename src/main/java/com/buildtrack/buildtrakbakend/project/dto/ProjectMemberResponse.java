
package com.buildtrack.buildtrakbakend.project.dto;

import com.buildtrack.buildtrakbakend.project.enums.ProjectMemberRole;

import java.time.LocalDateTime;

public class ProjectMemberResponse {

    private Long id;
    private Long userId;
    private String firstName;
    private String lastName;
    private String email;
    private ProjectMemberRole role;
    private LocalDateTime joinedAt;

    public ProjectMemberResponse(
            Long id,
            Long userId,
            String firstName,
            String lastName,
            String email,
            ProjectMemberRole role,
            LocalDateTime joinedAt
    ) {
        this.id = id;
        this.userId = userId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.role = role;
        this.joinedAt = joinedAt;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public ProjectMemberRole getRole() {
        return role;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }
}
