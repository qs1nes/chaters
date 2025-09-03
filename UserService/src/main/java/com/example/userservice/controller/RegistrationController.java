package com.example.userservice.controller;

import com.example.userservice.api.dto.UserRequestDTO;
import com.example.userservice.api.factories.UserRequestFactory;
import com.example.userservice.store.entity.Role;
import com.example.userservice.store.entity.UserEntity;
import com.example.userservice.store.repository.RoleRepository;
import com.example.userservice.store.repository.UserRepository;
import com.example.userservice.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;

@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RegistrationController {
    PasswordEncoder passwordEncoder;
    AuthenticationManager authenticationManager;
    JwtUtil jwtUtil;
    UserRepository userRepository;
    UserRequestFactory userRequestFactory;
    RoleRepository roleRepository;

    @Operation(summary = "Зареєструвати нового користувача", description = "Створює нового користувача з вказаною роллю USER")
    @ApiResponse(responseCode = "200", description = "Користувача успішно зареєстровано")
    @ApiResponse(responseCode = "400", description = "Ім’я користувача вже використовується")
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody UserRequestDTO userRequestDTO) {
        log.info("Registration attempt for username: {}", userRequestDTO.getUsername());
        if (userRepository.existsByUsername(userRequestDTO.getUsername())) {
            log.error("Username already exists: {}", userRequestDTO.getUsername());
            return ResponseEntity.badRequest().body("Username already exists");
        }

        UserEntity user = userRequestFactory.toUserEntity(userRequestDTO);
        user.setPasswordHash(passwordEncoder.encode(user.getPasswordHash()));
        Role userRole = roleRepository.findByName("USER")
                .orElseThrow(() -> {
                    log.error("Role not found: USER");
                    return new RuntimeException("Role USER not found");
                });
        user.setRoles(Set.of(userRole));

        userRepository.save(user);
        log.info("User created successfully: {}", user.getUsername());

        UserRequestDTO responseDTO = userRequestFactory.toUserRequestDTO(user);
        return ResponseEntity.ok(responseDTO);
    }

    @Operation(summary = "Вхід користувача в застосунок", description = "Користувач заходить до застосунку")
    @ApiResponse(responseCode = "200", description = "Користувач успішно ввійшов")
    @ApiResponse(responseCode = "401", description = "Користувач неправильно ввів дані")
    @PostMapping("/signin")
    public ResponseEntity<?> signin(@RequestBody UserRequestDTO requestDTO) {
        log.info("Login attempt for username: {}", requestDTO.getUsername());
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            requestDTO.getUsername(),
                            requestDTO.getPassword()
                    )
            );
        } catch (Exception e) {
            log.error("Invalid username or password for user: {}", requestDTO.getUsername());
            return ResponseEntity.status(401).body("Invalid username or password");
        }

        var user = userRepository.findByUsername(requestDTO.getUsername())
                .orElseThrow(() -> {
                    log.error("User not found: {}", requestDTO.getUsername());
                    return new RuntimeException("User not found");
                });

        String token = jwtUtil.generateToken(user.getUsername(), user.getRoles());
        log.debug("User logged in successfully: {}", user.getUsername());

        return ResponseEntity.ok(token);
    }
}