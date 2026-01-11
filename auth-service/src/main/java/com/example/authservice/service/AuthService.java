package com.example.authservice.service;

import com.example.authservice.client.UserServiceClient;
import com.example.authservice.dto.JwtResponse;
import com.example.authservice.dto.SignInDto;
import com.example.authservice.dto.SignUpDto;
import com.example.authservice.store.entity.AuthRole;
import com.example.authservice.store.entity.AuthUserEntity;
import com.example.authservice.store.repository.AuthRoleRepository;
import com.example.authservice.store.repository.AuthUserRepository;
import com.example.authservice.util.JwtUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final AuthRoleRepository roleRepository;
    private final AuthUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final UserServiceClient userServiceClient;

    public ResponseEntity<AuthUserEntity> register(SignUpDto dto) {
        validateRegistrationData(dto);

        AuthRole userRole = roleRepository.findByRole("ROLE_USER")
                .orElseGet(() -> roleRepository.save(
                        AuthRole.builder()
                                .role("ROLE_USER")
                                .description("Default user role")
                                .build()
                ));

        AuthUserEntity user = AuthUserEntity.builder()
                .username(dto.getUsername())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .roles(Collections.singleton(userRole))
                .build();

        AuthUserEntity savedUser = userRepository.save(user);

        try {
            userServiceClient.sendUserData(savedUser.getUsername(), savedUser.getEmail());
        } catch (Exception e) {
            throw new RuntimeException("Failed to synchronize with user service. Registration cancelled.", e);
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(savedUser);
    }

    private void validateRegistrationData(SignUpDto dto) {
        if (dto.getUsername() == null || dto.getUsername().trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be null or empty");
        }
        if (dto.getEmail() == null || dto.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be null or empty");
        }
        if (dto.getPassword() == null || dto.getPassword().length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }

        if (!dto.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new IllegalArgumentException("Invalid email format");
        }

        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new IllegalArgumentException("Username is already in use");
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Email is already in use");
        }

        if (!userServiceClient.isUsernameAvailable(dto.getUsername())) {
            throw new IllegalArgumentException("Username is already taken in user service");
        }
        if (!userServiceClient.isEmailAvailable(dto.getEmail())) {
            throw new IllegalArgumentException("Email is already taken in user service");
        }
    }

    public ResponseEntity<JwtResponse> login(SignInDto dto) {
        AuthUserEntity user = userRepository.findByUsername(dto.getUsername())
                .orElseThrow(() -> new RuntimeException("Username not found"));

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        List<String> roles = user.getRoles()
                .stream()
                .map(AuthRole::getRole)
                .toList();

        String token = jwtUtil.generateToken(
                user.getUsername(),
                user.getEmail(),
                roles
        );

        JwtResponse jwtResponse = new JwtResponse(
                token,
                user.getUsername(),
                user.getEmail(),
                roles
        );

        return ResponseEntity.ok(jwtResponse);
    }
}
