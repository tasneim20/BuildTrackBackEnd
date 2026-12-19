
package com.buildtrack.buildtrakbakend.project.controller;

import com.buildtrack.buildtrakbakend.common.response.ApiResponse;
import com.buildtrack.buildtrakbakend.project.dto.*;
import com.buildtrack.buildtrakbakend.project.service.ProjectService;
import com.buildtrack.buildtrakbakend.project.service.ProjectCreationService;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.buildtrack.buildtrakbakend.project.service.ProjectImageService;
import org.springframework.web.bind.annotation.RequestPart;
import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;
    private final ProjectImageService projectImageService;
    private final ProjectCreationService projectCreationService;


    public ProjectController(
            ProjectService projectService,
            ProjectImageService projectImageService,
            ProjectCreationService projectCreationService
    ) {
        this.projectService = projectService;
        this.projectImageService = projectImageService;
        this.projectCreationService = projectCreationService;
    }

    // Create project
    @PostMapping
    public ResponseEntity<ApiResponse<ProjectResponse>> createProject(
            @Valid @RequestBody CreateProjectRequest request
    ) {
        ProjectResponse response = projectService.createProject(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        true,
                        "Project created successfully",
                        response
                ));

    }

    // Get all projects
    @GetMapping
    public ResponseEntity<ApiResponse<List<ProjectResponse>>> getAllProjects() {

        List<ProjectResponse> projects = projectService.getAllProjects();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Projects retrieved successfully",
                        projects
                )
        );
    }

    // Get project by ID
    @GetMapping("/{projectId}")
    public ResponseEntity<ApiResponse<ProjectResponse>> getProjectById(
            @PathVariable Long projectId
    ) {
        ProjectResponse project = projectService.getProjectById(projectId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Project retrieved successfully",
                        project
                )
        );
    }

    // Update project
    @PutMapping("/{projectId}")
    public ResponseEntity<ApiResponse<ProjectResponse>> updateProject(
            @PathVariable Long projectId,
            @Valid @RequestBody UpdateProjectRequest request
    ) {
        ProjectResponse response =
                projectService.updateProject(projectId, request);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Project updated successfully",
                        response
                )
        );
    }

    // Delete project
    @DeleteMapping("/{projectId}")
    public ResponseEntity<ApiResponse<Void>> deleteProject(
            @PathVariable Long projectId
    ) {
        projectService.deleteProject(projectId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Project deleted successfully",
                        null
                )
        );
    }


    // Add a team member to a project
    @PostMapping("/{projectId}/members")
    public ResponseEntity<ApiResponse<ProjectMemberResponse>> addProjectMember(
            @PathVariable Long projectId,
            @Valid @RequestBody AddProjectMemberRequest request
    ) {

        ProjectMemberResponse member =
                projectService.addProjectMember(projectId, request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        true,
                        "Project member added successfully",
                        member
                ));
    }
    // Upload project image
    @PostMapping(
            value = "/{projectId}/images",
            consumes = "multipart/form-data"
    )
    public ResponseEntity<ApiResponse<ProjectImageResponse>> uploadImage(
            @PathVariable Long projectId,
            @RequestParam("file") MultipartFile file
    ) throws IOException {

        ProjectImageResponse response =
                projectImageService.uploadImage(projectId, file);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        true,
                        "Project image uploaded successfully",
                        response
                ));
    }

    // Delete project image
    @DeleteMapping("/{projectId}/images/{imageId}")
    public ResponseEntity<ApiResponse<Void>> deleteImage(
            @PathVariable Long projectId,
            @PathVariable Long imageId
    ) throws IOException {

        projectImageService.deleteImage(projectId, imageId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Project image deleted successfully",
                        null
                )
        );
    }
    // Create project with images
    @PostMapping(
            value = "/with-images",
            consumes = "multipart/form-data"
    )
    public ResponseEntity<ApiResponse<ProjectResponse>> createProjectWithImages(

            @Valid @RequestPart("project") CreateProjectRequest request,

            @RequestPart(value = "images", required = false)
            List<MultipartFile> images

    ) throws IOException {

        ProjectResponse response =
                projectCreationService.createProjectWithImages(
                        request,
                        images
                );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        true,
                        "Project created with images successfully",
                        response
                ));
    }
    // Get project members
    @GetMapping("/{projectId}/members")
    public ResponseEntity<ApiResponse<List<ProjectMemberResponse>>> getProjectMembers(
            @PathVariable Long projectId
    ) {

        List<ProjectMemberResponse> members =
                projectService.getProjectMembers(projectId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Project members retrieved successfully",
                        members
                )
        );
    }
    // Remove a project member
    @DeleteMapping("/{projectId}/members/{memberId}")
    public ResponseEntity<ApiResponse<Void>> removeProjectMember(
            @PathVariable Long projectId,
            @PathVariable Long memberId
    ) {

        projectService.removeProjectMember(projectId, memberId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Project member removed successfully",
                        null
                )
        );
    }

}
