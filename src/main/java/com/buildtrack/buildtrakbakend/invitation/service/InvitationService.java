package com.buildtrack.buildtrakbakend.invitation.service;

import com.buildtrack.buildtrakbakend.invitation.dto.CreateInvitationRequest;
import com.buildtrack.buildtrakbakend.invitation.dto.InvitableUserResponse;
import com.buildtrack.buildtrakbakend.invitation.dto.InvitationResponse;
import com.buildtrack.buildtrakbakend.invitation.entity.ProjectInvitation;
import com.buildtrack.buildtrakbakend.invitation.enums.InvitationStatus;
import com.buildtrack.buildtrakbakend.invitation.repository.InvitationRepository;

import com.buildtrack.buildtrakbakend.notification.enums.NotificationType;
import com.buildtrack.buildtrakbakend.notification.service.NotificationService;

import com.buildtrack.buildtrakbakend.project.entity.Project;
import com.buildtrack.buildtrakbakend.project.entity.ProjectMember;
import com.buildtrack.buildtrakbakend.project.enums.ProjectMemberRole;
import com.buildtrack.buildtrakbakend.project.repository.ProjectMemberRepository;
import com.buildtrack.buildtrakbakend.project.repository.ProjectRepository;

import com.buildtrack.buildtrakbakend.user.entity.User;
import com.buildtrack.buildtrakbakend.user.enums.Role;
import com.buildtrack.buildtrakbakend.user.repository.UserRepository;
import com.buildtrack.buildtrakbakend.user.service.AuthService;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class InvitationService {

    private final InvitationRepository invitationRepository;
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final UserRepository userRepository;
    private final AuthService authService;
    private final NotificationService notificationService;

    public InvitationService(
            InvitationRepository invitationRepository,
            ProjectRepository projectRepository,
            ProjectMemberRepository projectMemberRepository,
            UserRepository userRepository,
            AuthService authService,
            NotificationService notificationService
    ) {
        this.invitationRepository = invitationRepository;
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.userRepository = userRepository;
        this.authService = authService;
        this.notificationService = notificationService;
    }

    // Invite a team member to a project
    @Transactional
    public InvitationResponse invite(
            Long projectId,
            CreateInvitationRequest request
    ) {

        User currentUser = authService.getCurrentUser();

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Project not found"
                ));

        requireProjectManager(projectId, currentUser);

        User invitedUser = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found"
                ));

        if (invitedUser.getId().equals(currentUser.getId())) {
            throw new IllegalArgumentException(
                    "You cannot invite yourself"
            );
        }

        if (invitedUser.getRole() != Role.TEAM_MEMBER) {
            throw new IllegalArgumentException(
                    "Only team members can be invited to a project"
            );
        }

        if (projectMemberRepository.existsByProjectIdAndUserId(
                projectId,
                invitedUser.getId()
        )) {
            throw new IllegalArgumentException(
                    "User is already a member of this project"
            );
        }

        if (invitationRepository.existsByProjectIdAndInvitedUserIdAndStatus(
                projectId,
                invitedUser.getId(),
                InvitationStatus.PENDING
        )) {
            throw new IllegalArgumentException(
                    "This user already has a pending invitation to this project"
            );
        }

        ProjectInvitation invitation = new ProjectInvitation();

        invitation.setProject(project);
        invitation.setInvitedUser(invitedUser);
        invitation.setInvitedBy(currentUser);
        invitation.setStatus(InvitationStatus.PENDING);

        ProjectInvitation savedInvitation =
                invitationRepository.save(invitation);

        notificationService.notifyUser(
                invitedUser,
                NotificationType.PROJECT_INVITATION_RECEIVED,
                fullName(currentUser)
                        + " invited you to join the project \""
                        + project.getName()
                        + "\".",
                project,
                savedInvitation
        );

        return toResponse(savedInvitation);
    }

    // Invitations addressed to the current user
    @Transactional(readOnly = true)
    public List<InvitationResponse> getMyInvitations(InvitationStatus status) {

        User currentUser = authService.getCurrentUser();

        List<ProjectInvitation> invitations = status != null
                ? invitationRepository.findForInvitedUserByStatus(
                        currentUser.getId(),
                        status
                )
                : invitationRepository.findForInvitedUser(currentUser.getId());

        return toResponseList(invitations);
    }

    // Invitations sent for one project, for the manager of that project
    @Transactional(readOnly = true)
    public List<InvitationResponse> getProjectInvitations(Long projectId) {

        User currentUser = authService.getCurrentUser();

        projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Project not found"
                ));

        requireProjectManager(projectId, currentUser);

        return toResponseList(
                invitationRepository.findForProject(projectId)
        );
    }

    // Team members this manager may still invite to the project
    @Transactional(readOnly = true)
    public List<InvitableUserResponse> getInvitableUsers(Long projectId) {

        User currentUser = authService.getCurrentUser();

        projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Project not found"
                ));

        requireProjectManager(projectId, currentUser);

        List<User> users = invitationRepository.findInvitableUsers(
                projectId,
                Role.TEAM_MEMBER,
                InvitationStatus.PENDING
        );

        List<InvitableUserResponse> responses = new ArrayList<>();

        for (User user : users) {
            responses.add(new InvitableUserResponse(
                    user.getId(),
                    user.getFirstName(),
                    user.getLastName(),
                    user.getEmail()
            ));
        }

        return responses;
    }

    // Accept an invitation: this is what grants access to the project
    @Transactional
    public InvitationResponse accept(Long invitationId) {

        ProjectInvitation invitation = loadAnswerableInvitation(invitationId);

        Project project = invitation.getProject();
        User invitedUser = invitation.getInvitedUser();

        invitation.setStatus(InvitationStatus.ACCEPTED);
        invitation.setRespondedAt(LocalDateTime.now());

        // Membership is what getAllProjects and getProjectById read, so the
        // project becomes reachable the moment this row exists.
        if (!projectMemberRepository.existsByProjectIdAndUserId(
                project.getId(),
                invitedUser.getId()
        )) {
            ProjectMember member = new ProjectMember();

            member.setProject(project);
            member.setUser(invitedUser);
            member.setRole(ProjectMemberRole.TEAM_MEMBER);

            projectMemberRepository.save(member);
        }

        ProjectInvitation savedInvitation =
                invitationRepository.save(invitation);

        notificationService.notifyUser(
                invitation.getInvitedBy(),
                NotificationType.PROJECT_INVITATION_ACCEPTED,
                fullName(invitedUser)
                        + " accepted your invitation to \""
                        + project.getName()
                        + "\".",
                project,
                savedInvitation
        );

        return toResponse(savedInvitation);
    }

    // Decline an invitation
    @Transactional
    public InvitationResponse decline(Long invitationId) {

        ProjectInvitation invitation = loadAnswerableInvitation(invitationId);

        Project project = invitation.getProject();
        User invitedUser = invitation.getInvitedUser();

        invitation.setStatus(InvitationStatus.DECLINED);
        invitation.setRespondedAt(LocalDateTime.now());

        ProjectInvitation savedInvitation =
                invitationRepository.save(invitation);

        notificationService.notifyUser(
                invitation.getInvitedBy(),
                NotificationType.PROJECT_INVITATION_DECLINED,
                fullName(invitedUser)
                        + " declined your invitation to \""
                        + project.getName()
                        + "\".",
                project,
                savedInvitation
        );

        return toResponse(savedInvitation);
    }

    // Called when a project is deleted. project_id is NOT NULL here, so the
    // rows cannot simply be orphaned.
    @Transactional
    public void deleteForProject(Long projectId) {
        invitationRepository.deleteByProjectId(projectId);
    }

    // Load an invitation the current user is allowed to answer right now
    private ProjectInvitation loadAnswerableInvitation(Long invitationId) {

        User currentUser = authService.getCurrentUser();

        ProjectInvitation invitation =
                invitationRepository.findById(invitationId)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Invitation not found"
                        ));

        if (!invitation.getInvitedUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException(
                    "This invitation was not sent to you"
            );
        }

        if (invitation.getStatus() != InvitationStatus.PENDING) {
            throw new IllegalArgumentException(
                    "This invitation has already been answered"
            );
        }

        return invitation;
    }

    // The same rule the project and image services use: the global role plus
    // manager membership of this specific project.
    private void requireProjectManager(Long projectId, User currentUser) {

        if (currentUser.getRole() != Role.PROJECT_MANAGER) {
            throw new AccessDeniedException(
                    "Only project managers can manage invitations"
            );
        }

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
    }

    private List<InvitationResponse> toResponseList(
            List<ProjectInvitation> invitations
    ) {

        List<InvitationResponse> responses = new ArrayList<>();

        for (ProjectInvitation invitation : invitations) {
            responses.add(toResponse(invitation));
        }

        return responses;
    }

    private InvitationResponse toResponse(ProjectInvitation invitation) {

        User invitedUser = invitation.getInvitedUser();

        return new InvitationResponse(
                invitation.getId(),
                invitation.getProject().getId(),
                invitation.getProject().getName(),
                invitedUser.getId(),
                fullName(invitedUser),
                invitedUser.getEmail(),
                fullName(invitation.getInvitedBy()),
                invitation.getStatus(),
                invitation.getCreatedAt(),
                invitation.getRespondedAt()
        );
    }

    private String fullName(User user) {
        return user.getFirstName() + " " + user.getLastName();
    }
}
