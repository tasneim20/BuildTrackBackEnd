package com.buildtrack.buildtrakbakend.project.service;

import com.buildtrack.buildtrakbakend.project.dto.ProjectImageResponse;
import com.buildtrack.buildtrakbakend.project.entity.Project;
import com.buildtrack.buildtrakbakend.project.entity.ProjectImage;
import com.buildtrack.buildtrakbakend.project.entity.ProjectMember;
import com.buildtrack.buildtrakbakend.project.enums.ProjectMemberRole;
import com.buildtrack.buildtrakbakend.project.repository.ProjectImageRepository;
import com.buildtrack.buildtrakbakend.project.repository.ProjectMemberRepository;
import com.buildtrack.buildtrakbakend.project.repository.ProjectRepository;
import com.buildtrack.buildtrakbakend.user.entity.User;
import com.buildtrack.buildtrakbakend.user.enums.Role;
import com.buildtrack.buildtrakbakend.user.service.AuthService;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class ProjectImageService {

    private final ProjectRepository projectRepository;
    private final ProjectImageRepository projectImageRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final AuthService authService;
    private final CloudinaryService cloudinaryService;

    public ProjectImageService(
            ProjectRepository projectRepository,
            ProjectImageRepository projectImageRepository,
            ProjectMemberRepository projectMemberRepository,
            AuthService authService,
            CloudinaryService cloudinaryService
    ) {
        this.projectRepository = projectRepository;
        this.projectImageRepository = projectImageRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.authService = authService;
        this.cloudinaryService = cloudinaryService;
    }

    // Upload project image
    @Transactional
    public ProjectImageResponse uploadImage(
            Long projectId,
            MultipartFile file
    ) throws IOException {

        User currentUser = authService.getCurrentUser();

        checkProjectManagerPermission(projectId, currentUser);

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Project not found"));

        CloudinaryImageResult uploadResult =
                cloudinaryService.uploadProjectImage(file, projectId);

        try {
            ProjectImage image = new ProjectImage();

            image.setImageUrl(uploadResult.getImageUrl());
            image.setPublicId(uploadResult.getPublicId());
            image.setProject(project);
            image.setUploadedBy(currentUser);

            // Check whether the project already has a cover image
            List<ProjectImage> existingImages =
                    projectImageRepository.findByProjectId(projectId);

            boolean hasCover = false;

            for (ProjectImage existingImage : existingImages) {
                if (existingImage.isCover()) {
                    hasCover = true;
                    break;
                }
            }

            // The first image becomes the cover image
            image.setCover(!hasCover);

            ProjectImage savedImage =
                    projectImageRepository.save(image);

            return new ProjectImageResponse(
                    savedImage.getId(),
                    savedImage.getImageUrl(),
                    savedImage.getCreatedAt(),
                    savedImage.isCover()
            );

        } catch (RuntimeException exception) {

            // Remove uploaded image if database saving fails
            cloudinaryService.deleteImage(uploadResult.getPublicId());

            throw exception;
        }
    }

    // Delete project image
    @Transactional
    public void deleteImage(Long projectId, Long imageId)
            throws IOException {

        User currentUser = authService.getCurrentUser();

        ProjectImage image = projectImageRepository
                .findByIdAndProjectId(imageId, projectId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Project image not found"));

        // Check if current user uploaded this image
        boolean isUploader =
                image.getUploadedBy() != null &&
                        image.getUploadedBy().getId().equals(currentUser.getId());

        // Check if current user is the project manager
        boolean isManager = isProjectManager(projectId, currentUser);

        // Allow deletion only for uploader or project manager
        if (!isUploader && !isManager) {
            throw new AccessDeniedException(
                    "You are not allowed to delete this project image"
            );
        }

        boolean wasCover = image.isCover();

        // Delete from Cloudinary first
        cloudinaryService.deleteImage(image.getPublicId());

        // Delete from database
        projectImageRepository.delete(image);

        // Assign cover image if the deleted image was the cover
        if (wasCover) {

            List<ProjectImage> remainingImages =
                    projectImageRepository.findByProjectId(projectId);

            if (!remainingImages.isEmpty()) {

                ProjectImage newCover = remainingImages.get(0);
                newCover.setCover(true);

                projectImageRepository.save(newCover);
            }
        }
    }

    // Delete all images associated with a project
    @Transactional
    public void deleteProjectImages(Long projectId) {

        List<ProjectImage> images =
                projectImageRepository.findByProjectId(projectId);

        // Delete images from Cloudinary
        for (ProjectImage image : images) {

            if (image.getPublicId() != null &&
                    !image.getPublicId().isBlank()) {

                try {
                    cloudinaryService.deleteImage(image.getPublicId());

                } catch (IOException exception) {
                    throw new RuntimeException(
                            "Failed to delete project image from Cloudinary",
                            exception
                    );
                }
            }
        }

        // Delete image records from database
        projectImageRepository.deleteAll(images);
    }

    // Check if current user is the project manager
    private boolean isProjectManager(
            Long projectId,
            User currentUser
    ) {

        if (currentUser.getRole() != Role.PROJECT_MANAGER) {
            return false;
        }

        ProjectMember managerMembership =
                projectMemberRepository.findByProjectIdAndUserId(
                        projectId,
                        currentUser.getId()
                ).orElse(null);

        return managerMembership != null &&
                managerMembership.getRole() == ProjectMemberRole.PROJECT_MANAGER;
    }

    // Check project manager permission
    private void checkProjectManagerPermission(
            Long projectId,
            User currentUser
    ) {

        if (!isProjectManager(projectId, currentUser)) {
            throw new AccessDeniedException(
                    "Only the project manager can manage project images"
            );
        }
    }
}