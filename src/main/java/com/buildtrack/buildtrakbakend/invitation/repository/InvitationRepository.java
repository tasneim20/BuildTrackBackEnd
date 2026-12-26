package com.buildtrack.buildtrakbakend.invitation.repository;

import com.buildtrack.buildtrakbakend.invitation.entity.ProjectInvitation;
import com.buildtrack.buildtrakbakend.invitation.enums.InvitationStatus;
import com.buildtrack.buildtrakbakend.user.entity.User;
import com.buildtrack.buildtrakbakend.user.enums.Role;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface InvitationRepository
        extends JpaRepository<ProjectInvitation, Long> {

    // Fetch joins keep each listing to one query - every association below is
    // LAZY and the response DTO reads all of them.
    @Query("select i from ProjectInvitation i "
            + "join fetch i.project "
            + "join fetch i.invitedUser "
            + "join fetch i.invitedBy "
            + "where i.invitedUser.id = :userId "
            + "order by i.createdAt desc")
    List<ProjectInvitation> findForInvitedUser(@Param("userId") Long userId);

    @Query("select i from ProjectInvitation i "
            + "join fetch i.project "
            + "join fetch i.invitedUser "
            + "join fetch i.invitedBy "
            + "where i.invitedUser.id = :userId and i.status = :status "
            + "order by i.createdAt desc")
    List<ProjectInvitation> findForInvitedUserByStatus(
            @Param("userId") Long userId,
            @Param("status") InvitationStatus status
    );

    @Query("select i from ProjectInvitation i "
            + "join fetch i.project "
            + "join fetch i.invitedUser "
            + "join fetch i.invitedBy "
            + "where i.project.id = :projectId "
            + "order by i.createdAt desc")
    List<ProjectInvitation> findForProject(@Param("projectId") Long projectId);

    // Users a manager may still invite to this project: the right global
    // role, not already a member, and without an unanswered invitation.
    @Query("select u from User u "
            + "where u.role = :role "
            + "and u.id not in ("
            + "  select m.user.id from ProjectMember m where m.project.id = :projectId"
            + ") "
            + "and u.id not in ("
            + "  select i.invitedUser.id from ProjectInvitation i "
            + "  where i.project.id = :projectId and i.status = :pendingStatus"
            + ") "
            + "order by u.firstName asc, u.lastName asc")
    List<User> findInvitableUsers(
            @Param("projectId") Long projectId,
            @Param("role") Role role,
            @Param("pendingStatus") InvitationStatus pendingStatus
    );

    void deleteByProjectId(Long projectId);

    boolean existsByProjectIdAndInvitedUserIdAndStatus(
            Long projectId,
            Long userId,
            InvitationStatus status
    );
}
