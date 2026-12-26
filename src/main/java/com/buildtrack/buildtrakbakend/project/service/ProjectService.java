package com.buildtrack.buildtrakbakend.project.service;

import com.buildtrack.buildtrakbakend.invitation.service.InvitationService;
import com.buildtrack.buildtrakbakend.notification.service.NotificationService;

import com.buildtrack.buildtrakbakend.project.dto.AddProjectMemberRequest;
import com.buildtrack.buildtrakbakend.project.dto.CreateProjectRequest;
import com.buildtrack.buildtrakbakend.project.dto.ProjectMemberResponse;
import com.buildtrack.buildtrakbakend.project.dto.ProjectResponse;
import com.buildtrack.buildtrakbakend.project.dto.UpdateProjectRequest;
import com.buildtrack.buildtrakbakend.project.dto.ProjectImageResponse;
import com.buildtrack.buildtrakbakend.project.entity.Project;
import com.buildtrack.buildtrakbakend.project.entity.ProjectImage;
import com.buildtrack.buildtrakbakend.project.entity.ProjectMember;
import com.buildtrack.buildtrakbakend.project.enums.ProjectMemberRole;
import com.buildtrack.buildtrakbakend.project.enums.ProjectStatus;

import com.buildtrack.buildtrakbakend.project.repository.ProjectImageRepository;
import com.buildtrack.buildtrakbakend.project.repository.ProjectMemberRepository;
import com.buildtrack.buildtrakbakend.project.repository.ProjectRepository;

import com.buildtrack.buildtrakbakend.user.entity.User;
import com.buildtrack.buildtrakbakend.user.enums.Role;
import com.buildtrack.buildtrakbakend.user.repository.UserRepository;
import com.buildtrack.buildtrakbakend.user.service.AuthService;

import jakarta.transaction.Transactional;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final UserRepository userRepository;
    private final AuthService authService;
    private final ProjectImageRepository projectImageRepository;
    private final ProjectImageService projectImageService;
    private final InvitationService invitationService;
    private final NotificationService notificationService;

    public ProjectService(
            ProjectRepository projectRepository,
            ProjectMemberRepository projectMemberRepository,
            ProjectImageRepository projectImageRepository,
            UserRepository userRepository,
            AuthService authService,
            ProjectImageService projectImageService,
            InvitationService invitationService,
            NotificationService notificationService
    ) {
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.projectImageRepository = projectImageRepository;
        this.userRepository = userRepository;
        this.authService = authService;
        this.projectImageService = projectImageService;
        this.invitationService = invitationService;
        this.notificationService = notificationService;
    }

    // Create a new project
    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request) {

        User currentUser = authService.getCurrentUser();

        if (currentUser.getRole() != Role.PROJECT_MANAGER) {
            throw new AccessDeniedException(
                    "Only project managers can create projects"
            );
        }

        if (projectRepository.existsByNameIgnoreCase(request.getName().trim())) {
            throw new IllegalArgumentException(
                    "A project with this name already exists"
            );
        }

        if (request.getStartDate() != null &&
                request.getEndDate() != null &&
                request.getEndDate().isBefore(request.getStartDate())) {

            throw new IllegalArgumentException(
                    "End date cannot be before start date"
            );
        }

        Project project = new Project();

        project.setName(request.getName().trim());
        project.setDescription(request.getDescription());
        project.setLocationName(request.getLocationName());
        project.setLatitude(request.getLatitude());
        project.setLongitude(request.getLongitude());
        project.setLocationUrl(request.getLocationUrl());
        project.setStartDate(request.getStartDate());
        project.setEndDate(request.getEndDate());
        project.setBudget(request.getBudget());
        project.setStatus(ProjectStatus.PLANNING);

        Project savedProject = projectRepository.saveAndFlush(project);

        ProjectMember projectMember = new ProjectMember();
        projectMember.setProject(savedProject);
        projectMember.setUser(currentUser);
        projectMember.setRole(ProjectMemberRole.PROJECT_MANAGER);

        projectMemberRepository.save(projectMember);

        return convertToProjectResponse(savedProject);
    }

    // Get all projects
    // Get all projects based on user role
    @Transactional
    public List<ProjectResponse> getAllProjects() {

        User currentUser = authService.getCurrentUser();

        List<Project> projects;

        // Project Manager can see all projects
        if (currentUser.getRole() == Role.PROJECT_MANAGER) {

            projects = projectRepository.findAll();

        } else {

            // Regular user can only see projects they belong to
            List<ProjectMember> memberships =
                    projectMemberRepository.findByUserId(currentUser.getId());

            projects = new ArrayList<>();

            for (ProjectMember membership : memberships) {
                projects.add(membership.getProject());
            }
        }

        return convertToProjectResponseList(projects);
    }

    // Get project by ID
    @Transactional
    public ProjectResponse getProjectById(Long projectId) {

        User currentUser = authService.getCurrentUser();

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Project not found"
                ));

        // Project managers can view all projects
        if (currentUser.getRole() != Role.PROJECT_MANAGER) {

            boolean isMember =
                    projectMemberRepository.existsByProjectIdAndUserId(
                            projectId,
                            currentUser.getId()
                    );

            if (!isMember) {
                throw new AccessDeniedException(
                        "You are not a member of this project"
                );
            }
        }

        return convertToProjectResponse(project);
    }
    // Update project
    @Transactional
    public ProjectResponse updateProject(
            Long projectId,
            UpdateProjectRequest request
    ) {

        User currentUser = authService.getCurrentUser();

        if (currentUser.getRole() != Role.PROJECT_MANAGER) {
            throw new AccessDeniedException(
                    "Only project managers can update projects"
            );
        }

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Project not found"
                ));

        ProjectMember managerMembership =
                projectMemberRepository.findByProjectIdAndUserId(
                        projectId,
                        currentUser.getId()
                ).orElseThrow(() -> new AccessDeniedException(
                        "You are not the manager of this project"
                ));

        if (managerMembership.getRole() != ProjectMemberRole.PROJECT_MANAGER) {
            throw new AccessDeniedException(
                    "You are not the manager of this project"
            );
        }

        if (request.getStartDate() != null &&
                request.getEndDate() != null &&
                request.getEndDate().isBefore(request.getStartDate())) {

            throw new IllegalArgumentException(
                    "End date cannot be before start date"
            );
        }

        if (projectRepository.existsByNameIgnoreCaseAndIdNot(
                request.getName().trim(), projectId)) {

            throw new IllegalArgumentException(
                    "A project with this name already exists"
            );
        }

        project.setName(request.getName().trim());
        project.setDescription(request.getDescription());
        project.setLocationName(request.getLocationName());
        project.setLatitude(request.getLatitude());
        project.setLongitude(request.getLongitude());
        project.setLocationUrl(request.getLocationUrl());
        project.setStartDate(request.getStartDate());
        project.setEndDate(request.getEndDate());
        project.setBudget(request.getBudget());
        project.setStatus(request.getStatus());

        Project updatedProject = projectRepository.save(project);

        return convertToProjectResponse(updatedProject);
    }

    // Delete project
    @Transactional
    public void deleteProject(Long projectId) {

        User currentUser = authService.getCurrentUser();

        if (currentUser.getRole() != Role.PROJECT_MANAGER) {
            throw new AccessDeniedException(
                    "Only project managers can delete projects"
            );
        }

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Project not found"
                ));

        ProjectMember managerMembership =
                projectMemberRepository.findByProjectIdAndUserId(
                        projectId,
                        currentUser.getId()
                ).orElseThrow(() -> new AccessDeniedException(
                        "You are not the manager of this project"
                ));

        if (managerMembership.getRole() != ProjectMemberRole.PROJECT_MANAGER) {
            throw new AccessDeniedException(
                    "You are not the manager of this project"
            );
        }

        // Notifications reference both the project and its invitations, and
        // an invitation's project_id is NOT NULL, so clear them in that order
        // before anything else is removed.
        notificationService.deleteForProject(projectId);
        invitationService.deleteForProject(projectId);

        // Delete project images first
        projectImageService.deleteProjectImages(projectId);

        // Delete project memberships
        List<ProjectMember> members =
                projectMemberRepository.findByProjectId(projectId);

        projectMemberRepository.deleteAll(members);

        // Delete project
        projectRepository.delete(project);
    }

    // Add a team member to a project
    @Transactional
    public ProjectMemberResponse addProjectMember(
            Long projectId,
            AddProjectMemberRequest request
    ) {

        User currentUser = authService.getCurrentUser();

        if (currentUser.getRole() != Role.PROJECT_MANAGER) {
            throw new AccessDeniedException(
                    "Only project managers can add members"
            );
        }

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Project not found"
                ));

        ProjectMember managerMembership =
                projectMemberRepository.findByProjectIdAndUserId(
                        projectId,
                        currentUser.getId()
                ).orElseThrow(() -> new AccessDeniedException(
                        "You are not a member of this project"
                ));

        if (managerMembership.getRole() != ProjectMemberRole.PROJECT_MANAGER) {
            throw new AccessDeniedException(
                    "Only the project manager can add members"
            );
        }

        User member = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found"
                ));

        if (member.getRole() != Role.TEAM_MEMBER) {
            throw new IllegalArgumentException(
                    "Only team members can be added to a project"
            );
        }

        if (projectMemberRepository.existsByProjectIdAndUserId(
                projectId,
                member.getId()
        )) {
            throw new IllegalArgumentException(
                    "User is already a member of this project"
            );
        }

        ProjectMember projectMember = new ProjectMember();
        projectMember.setProject(project);
        projectMember.setUser(member);
        projectMember.setRole(ProjectMemberRole.TEAM_MEMBER);

        ProjectMember savedMember =
                projectMemberRepository.save(projectMember);

        return new ProjectMemberResponse(
                savedMember.getId(),
                member.getId(),
                member.getFirstName(),
                member.getLastName(),
                member.getEmail(),
                savedMember.getRole(),
                savedMember.getJoinedAt()
        );
    }

    // Convert Project entity to ProjectResponse DTO
    private ProjectResponse convertToProjectResponse(Project project) {

        List<ProjectImage> projectImages =
                projectImageRepository.findByProjectId(project.getId());

        List<ProjectImageResponse> imageResponses = new ArrayList<>();

        for (ProjectImage image : projectImages) {

            imageResponses.add(
                    new ProjectImageResponse(
                            image.getId(),
                            image.getImageUrl(),
                            image.getCreatedAt(),
                            image.isCover()
                    )
            );
        }

        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getLocationName(),
                project.getLatitude(),
                project.getLongitude(),
                project.getLocationUrl(),
                project.getStatus(),
                project.getStartDate(),
                project.getEndDate(),
                project.getBudget(),
                project.getCreatedAt(),
                imageResponses
        );
    }

    // Convert list of projects to list of ProjectResponse
    private List<ProjectResponse> convertToProjectResponseList(
            List<Project> projects
    ) {

        List<ProjectResponse> projectResponses = new ArrayList<>();

        for (Project project : projects) {
            projectResponses.add(convertToProjectResponse(project));
        }

        return projectResponses;
    }// Get project members
    @Transactional
    public List<ProjectMemberResponse> getProjectMembers(Long projectId) {

        User currentUser = authService.getCurrentUser();

        // Check if project exists
        projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Project not found"
                ));

        // Check current user's membership in this project
        ProjectMember currentMembership =
                projectMemberRepository.findByProjectIdAndUserId(
                        projectId,
                        currentUser.getId()
                ).orElseThrow(() -> new AccessDeniedException(
                        "You are not a member of this project"
                ));

        // Project managers must have manager membership in this project
        if (currentUser.getRole() == Role.PROJECT_MANAGER &&
                currentMembership.getRole() != ProjectMemberRole.PROJECT_MANAGER) {

            throw new AccessDeniedException(
                    "You are not the manager of this project"
            );
        }

        // Get project members
        List<ProjectMember> members =
                projectMemberRepository.findByProjectId(projectId);

        List<ProjectMemberResponse> responses = new ArrayList<>();

        for (ProjectMember member : members) {

            User user = member.getUser();

            responses.add(
                    new ProjectMemberResponse(
                            member.getId(),
                            user.getId(),
                            user.getFirstName(),
                            user.getLastName(),
                            user.getEmail(),
                            member.getRole(),
                            member.getJoinedAt()
                    )
            );
        }

        return responses;
    }

    // Remove a team member from a project
    @Transactional
    public void removeProjectMember(Long projectId, Long memberId) {

        User currentUser = authService.getCurrentUser();

        // Only project managers can remove members
        if (currentUser.getRole() != Role.PROJECT_MANAGER) {
            throw new AccessDeniedException(
                    "Only project managers can remove members"
            );
        }

        // Check if project exists
        projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Project not found"
                ));

        // Check if current user is the manager of this project
        ProjectMember managerMembership =
                projectMemberRepository.findByProjectIdAndUserId(
                        projectId,
                        currentUser.getId()
                ).orElseThrow(() -> new AccessDeniedException(
                        "You are not the manager of this project"
                ));

        if (managerMembership.getRole() != ProjectMemberRole.PROJECT_MANAGER) {
            throw new AccessDeniedException(
                    "You are not the manager of this project"
            );
        }

        // Find member to remove.
        // memberId is the membership id exposed as ProjectMemberResponse.id,
        // not the user id - looking it up by user id would delete whichever
        // member happened to share that number.
        ProjectMember memberToRemove =
                projectMemberRepository.findByIdAndProjectId(
                        memberId,
                        projectId
                ).orElseThrow(() -> new IllegalArgumentException(
                        "Project member not found"
                ));

        // Prevent removing the project manager
        if (memberToRemove.getRole() == ProjectMemberRole.PROJECT_MANAGER) {
            throw new IllegalArgumentException(
                    "Cannot remove the project manager"
            );
        }

        // Remove member
        projectMemberRepository.delete(memberToRemove);
    }
}