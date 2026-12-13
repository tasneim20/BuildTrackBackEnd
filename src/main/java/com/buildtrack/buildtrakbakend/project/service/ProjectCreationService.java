package com.buildtrack.buildtrakbakend.project.service;

import com.buildtrack.buildtrakbakend.project.dto.CreateProjectRequest;
import com.buildtrack.buildtrakbakend.project.dto.ProjectImageResponse;
import com.buildtrack.buildtrakbakend.project.dto.ProjectResponse;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProjectCreationService {

    private final ProjectService projectService;
    private final ProjectImageService projectImageService;

    public ProjectCreationService(
            ProjectService projectService,
            ProjectImageService projectImageService
    ) {
        this.projectService = projectService;
        this.projectImageService = projectImageService;
    }

    // Create project with multiple images
    public ProjectResponse createProjectWithImages(
            CreateProjectRequest request,
            List<MultipartFile> images
    ) throws IOException {

        // Create project first
        ProjectResponse project = projectService.createProject(request);

        List<Long> uploadedImageIds = new ArrayList<>();

        try {

            // Upload project images
            if (images != null) {

                for (MultipartFile file : images) {

                    if (file == null || file.isEmpty()) {
                        continue;
                    }

                    ProjectImageResponse image =
                            projectImageService.uploadImage(
                                    project.getId(),
                                    file
                            );

                    uploadedImageIds.add(image.getId());
                }
            }

            // Return project with its images
            return projectService.getProjectById(project.getId());

        } catch (Exception exception) {

            // Delete images that were uploaded successfully
            for (Long imageId : uploadedImageIds) {

                try {
                    projectImageService.deleteImage(
                            project.getId(),
                            imageId
                    );

                } catch (Exception cleanupException) {
                    exception.addSuppressed(cleanupException);
                }
            }

            // Delete project if image upload fails
            try {
                projectService.deleteProject(project.getId());

            } catch (Exception cleanupException) {
                exception.addSuppressed(cleanupException);
            }

            throw exception;
        }
    }
}