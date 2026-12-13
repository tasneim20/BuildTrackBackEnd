
package com.buildtrack.buildtrakbakend.project.dto;

import com.buildtrack.buildtrakbakend.project.enums.ProjectStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class ProjectResponse {

    private Long id;
    private String name;
    private String description;
    private String locationName;
    private Double latitude;
    private Double longitude;
    private String locationUrl;
    private ProjectStatus status;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal budget;
    private LocalDateTime createdAt;
    private List<ProjectImageResponse> images;

    public ProjectResponse(
            Long id,
            String name,
            String description,
            String locationName,
            Double latitude,
            Double longitude,
            String locationUrl,
            ProjectStatus status,
            LocalDate startDate,
            LocalDate endDate,
            BigDecimal budget,
            LocalDateTime createdAt,
            List<ProjectImageResponse> images
    ) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.locationName = locationName;
        this.latitude = latitude;
        this.longitude = longitude;
        this.locationUrl = locationUrl;
        this.status = status;
        this.startDate = startDate;
        this.endDate = endDate;
        this.budget = budget;
        this.createdAt = createdAt;
        this.images = images;
    }
    public List<ProjectImageResponse> getImages() {
        return images;
    }
    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getLocationName() {
        return locationName;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public String getLocationUrl() {
        return locationUrl;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public BigDecimal getBudget() {
        return budget;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
