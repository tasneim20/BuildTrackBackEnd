package com.buildtrack.buildtrakbakend.invitation.controller;

import com.buildtrack.buildtrakbakend.common.response.ApiResponse;
import com.buildtrack.buildtrakbakend.invitation.dto.CreateInvitationRequest;
import com.buildtrack.buildtrakbakend.invitation.dto.InvitableUserResponse;
import com.buildtrack.buildtrakbakend.invitation.dto.InvitationResponse;
import com.buildtrack.buildtrakbakend.invitation.enums.InvitationStatus;
import com.buildtrack.buildtrakbakend.invitation.service.InvitationService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class InvitationController {

    private final InvitationService invitationService;

    public InvitationController(InvitationService invitationService) {
        this.invitationService = invitationService;
    }

    // Invite a team member to a project
    @PostMapping("/projects/{projectId}/invitations")
    public ResponseEntity<ApiResponse<InvitationResponse>> invite(
            @PathVariable Long projectId,
            @Valid @RequestBody CreateInvitationRequest request
    ) {

        InvitationResponse invitation =
                invitationService.invite(projectId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                new ApiResponse<>(
                        true,
                        "Invitation sent successfully",
                        invitation
                )
        );
    }

    // Invitations sent for one project (manager of that project only)
    @GetMapping("/projects/{projectId}/invitations")
    public ResponseEntity<ApiResponse<List<InvitationResponse>>>
            getProjectInvitations(@PathVariable Long projectId) {

        List<InvitationResponse> invitations =
                invitationService.getProjectInvitations(projectId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Project invitations retrieved successfully",
                        invitations
                )
        );
    }

    // Team members who may still be invited to this project
    @GetMapping("/projects/{projectId}/invitable-users")
    public ResponseEntity<ApiResponse<List<InvitableUserResponse>>>
            getInvitableUsers(@PathVariable Long projectId) {

        List<InvitableUserResponse> users =
                invitationService.getInvitableUsers(projectId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Invitable users retrieved successfully",
                        users
                )
        );
    }

    // Invitations addressed to the current user
    @GetMapping("/invitations")
    public ResponseEntity<ApiResponse<List<InvitationResponse>>>
            getMyInvitations(
                    @RequestParam(value = "status", required = false)
                    InvitationStatus status
            ) {

        List<InvitationResponse> invitations =
                invitationService.getMyInvitations(status);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Invitations retrieved successfully",
                        invitations
                )
        );
    }

    // Accept an invitation
    @PostMapping("/invitations/{invitationId}/accept")
    public ResponseEntity<ApiResponse<InvitationResponse>> accept(
            @PathVariable Long invitationId
    ) {

        InvitationResponse invitation =
                invitationService.accept(invitationId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Invitation accepted successfully",
                        invitation
                )
        );
    }

    // Decline an invitation
    @PostMapping("/invitations/{invitationId}/decline")
    public ResponseEntity<ApiResponse<InvitationResponse>> decline(
            @PathVariable Long invitationId
    ) {

        InvitationResponse invitation =
                invitationService.decline(invitationId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Invitation declined successfully",
                        invitation
                )
        );
    }
}
