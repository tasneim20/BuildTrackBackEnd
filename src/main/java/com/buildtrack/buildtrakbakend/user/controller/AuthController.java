package com.buildtrack.buildtrakbakend.user.controller;

import com.buildtrack.buildtrakbakend.common.response.ApiResponse;
import com.buildtrack.buildtrakbakend.user.dto.ChangePasswordRequest;
import com.buildtrack.buildtrakbakend.user.dto.CreateAccountRequest;
import com.buildtrack.buildtrakbakend.user.dto.CurrentUserResponse;
import com.buildtrack.buildtrakbakend.user.dto.LoginRequest;
import com.buildtrack.buildtrakbakend.user.dto.UpdateProfileRequest;
import com.buildtrack.buildtrakbakend.user.entity.User;
import com.buildtrack.buildtrakbakend.user.service.AuthService;
import com.buildtrack.buildtrakbakend.user.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Void>> register(
            @Valid @RequestBody CreateAccountRequest request) {

        this.userService.register(request);

        ApiResponse<Void> response =
                new ApiResponse<>(true, "Account created successfully", null);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Void>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {

        this.authService.login(request, httpRequest, httpResponse);

        ApiResponse<Void> response =
                new ApiResponse<>(true, "Login successful", null);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<CurrentUserResponse>> getCurrentUser() {

        User user = this.authService.getCurrentUser();

        CurrentUserResponse currentUser = new CurrentUserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getRole()
        );

        ApiResponse<CurrentUserResponse> response =
                new ApiResponse<>(true, "User retrieved successfully", currentUser);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<CurrentUserResponse>> updateProfile(
            @Valid @RequestBody UpdateProfileRequest request,
            Authentication authentication) {

        User updatedUser = this.userService.updateProfile(
                authentication.getName(),
                request
        );

        CurrentUserResponse data = new CurrentUserResponse(
                updatedUser.getId(),
                updatedUser.getFirstName(),
                updatedUser.getLastName(),
                updatedUser.getEmail(),
                updatedUser.getRole()
        );

        ApiResponse<CurrentUserResponse> response =
                new ApiResponse<>(true, "Profile updated successfully", data);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            Authentication authentication,
            HttpServletRequest httpRequest) {

        this.authService.changePassword(authentication.getName(), request);

        HttpSession session = httpRequest.getSession(false);

        if (session != null) {
            session.invalidate();
        }

        SecurityContextHolder.clearContext();

        return ResponseEntity.ok(
                new ApiResponse<Void>(
                        true,
                        "Password changed successfully. Please login again.",
                        null
                )
        );
    }

    public AuthController(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            HttpServletRequest httpRequest) {

        HttpSession session = httpRequest.getSession(false);

        if (session != null) {
            session.invalidate();
        }

        SecurityContextHolder.clearContext();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Logout successful",
                        null
                )
        );
    }
}
