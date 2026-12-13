package com.buildtrack.buildtrakbakend.project.dto;

import java.time.LocalDateTime;

public class ProjectImageResponse {

    private Long id;
    private String imageUrl;
    private LocalDateTime createdAt;
    private boolean isCover;
    public ProjectImageResponse(
            Long id,
            String imageUrl,
            LocalDateTime createdAt,
            boolean isCover
    ) {
        this.id = id;
        this.imageUrl = imageUrl;
        this.createdAt = createdAt;
        this.isCover = isCover;
    }
    public boolean isCover() {
        return isCover;
    }
    public Long getId() {
        return id;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}