package com.buildtrack.buildtrakbakend.notification.service;

import com.buildtrack.buildtrakbakend.invitation.entity.ProjectInvitation;
import com.buildtrack.buildtrakbakend.invitation.enums.InvitationStatus;
import com.buildtrack.buildtrakbakend.notification.dto.NotificationResponse;
import com.buildtrack.buildtrakbakend.notification.entity.Notification;
import com.buildtrack.buildtrakbakend.notification.enums.NotificationType;
import com.buildtrack.buildtrakbakend.notification.repository.NotificationRepository;
import com.buildtrack.buildtrakbakend.project.entity.Project;
import com.buildtrack.buildtrakbakend.user.entity.User;
import com.buildtrack.buildtrakbakend.user.service.AuthService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final AuthService authService;

    public NotificationService(
            NotificationRepository notificationRepository,
            AuthService authService
    ) {
        this.notificationRepository = notificationRepository;
        this.authService = authService;
    }

    // Called by other services inside their own transaction, never from a
    // controller - a notification is always a side effect of something else.
    @Transactional
    public void notifyUser(
            User recipient,
            NotificationType type,
            String message,
            Project project,
            ProjectInvitation invitation
    ) {

        Notification notification = new Notification();

        notification.setRecipient(recipient);
        notification.setType(type);
        notification.setMessage(message);
        notification.setProject(project);
        notification.setInvitation(invitation);

        notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getMyNotifications() {

        User currentUser = authService.getCurrentUser();

        List<Notification> notifications =
                notificationRepository.findForRecipient(currentUser.getId());

        List<NotificationResponse> responses = new ArrayList<>();

        for (Notification notification : notifications) {
            responses.add(toResponse(notification));
        }

        return responses;
    }

    @Transactional(readOnly = true)
    public long getMyUnreadCount() {

        User currentUser = authService.getCurrentUser();

        return notificationRepository.countByRecipientIdAndIsReadFalse(
                currentUser.getId()
        );
    }

    @Transactional
    public void markAsRead(Long notificationId) {

        User currentUser = authService.getCurrentUser();

        // Scoping the lookup to the recipient means one user can never mark
        // another user's notification as read.
        Notification notification = notificationRepository
                .findByIdAndRecipientId(notificationId, currentUser.getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Notification not found"
                ));

        if (!notification.isRead()) {
            notification.setRead(true);
            notificationRepository.save(notification);
        }
    }

    @Transactional
    public void markAllAsRead() {

        User currentUser = authService.getCurrentUser();

        notificationRepository.markAllAsRead(currentUser.getId());
    }

    // Called when a project is deleted. Notifications carry the project and
    // the invitation as foreign keys, so they must go before either does.
    @Transactional
    public void deleteForProject(Long projectId) {
        notificationRepository.deleteByProjectId(projectId);
    }

    private NotificationResponse toResponse(Notification notification) {

        Project project = notification.getProject();
        ProjectInvitation invitation = notification.getInvitation();

        // Accept / Decline is only offered on an invitation the recipient was
        // the target of and that nobody has answered yet.
        boolean actionable =
                invitation != null
                        && notification.getType()
                        == NotificationType.PROJECT_INVITATION_RECEIVED
                        && invitation.getStatus() == InvitationStatus.PENDING;

        return new NotificationResponse(
                notification.getId(),
                notification.getType(),
                notification.getMessage(),
                project != null ? project.getId() : null,
                project != null ? project.getName() : null,
                invitation != null ? invitation.getId() : null,
                actionable,
                notification.isRead(),
                notification.getCreatedAt()
        );
    }
}
