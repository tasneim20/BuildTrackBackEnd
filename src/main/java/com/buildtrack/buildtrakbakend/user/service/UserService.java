package com.buildtrack.buildtrakbakend.user.service;

import com.buildtrack.buildtrakbakend.common.exception.EmailAlreadyExistsException;
import com.buildtrack.buildtrakbakend.user.dto.CreateAccountRequest;
import com.buildtrack.buildtrakbakend.user.dto.UpdateProfileRequest;
import com.buildtrack.buildtrakbakend.user.entity.User;
import com.buildtrack.buildtrakbakend.user.enums.Role;
import com.buildtrack.buildtrakbakend.user.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void register(CreateAccountRequest request) {

        if (this.userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException("Email already exists");
        }

        User user = new User();

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());

        user.setPassword(
                this.passwordEncoder.encode(request.getPassword())
        );

        // The caller chooses between TEAM_MEMBER and PROJECT_MANAGER.
        // ADMIN is never self-assignable and must be granted out of band.
        Role requestedRole = request.getRole();

        if (requestedRole == Role.ADMIN) {
            throw new IllegalArgumentException(
                    "Role must be TEAM_MEMBER or PROJECT_MANAGER"
            );
        }

        user.setRole(
                requestedRole != null ? requestedRole : Role.TEAM_MEMBER
        );

        this.userRepository.save(user);
    }

    public User updateProfile(
            String currentEmail,
            UpdateProfileRequest request) {

        User user = this.userRepository.findByEmail(currentEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (this.userRepository.existsByEmailAndIdNot(
                request.getEmail(),
                user.getId())) {

            throw new EmailAlreadyExistsException("Email already exists");
        }

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());

        return this.userRepository.save(user);
    }

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
}
