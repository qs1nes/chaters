package com.example.userservice.controller;

import com.example.userservice.api.dto.AuthResponseDto;
import com.example.userservice.api.dto.UserResponseDTO;
import com.example.userservice.api.factories.UserResponseFactory;
import com.example.userservice.service.UserService;
import com.example.userservice.store.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserController {

    UserService userService;
    UserResponseFactory userResponseFactory;
    UserRepository userRepository;

    @PostMapping("/internal/create")
    public ResponseEntity<?> createUser(@RequestBody AuthResponseDto dto) {
        if (dto.getUsername() == null || dto.getUsername().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Username cannot be empty");
        }
        if (dto.getEmail() == null || dto.getEmail().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Email cannot be empty");
        }

        if (userRepository.existsByUsername(dto.getUsername())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Username already exists");
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Email already exists");
        }

        boolean created = userService.saveDataFromAuthService(dto);
        if (created) {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("User successfully created");
        } else {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("User already exists");
        }
    }


    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/username/{username}")
    public ResponseEntity<UserResponseDTO> findByUserName(@PathVariable("username") String username) {
        log.info("GET /users/username/{} — START", username);
        ResponseEntity<UserResponseDTO> response = userService.findByUserName(username)
                .map(userResponseFactory::toUserResponseDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    log.warn("User with username '{}' not found", username);
                    return ResponseEntity.notFound().build();
                });
        log.info("GET /users/username/{} — END, status={}", username, response.getStatusCode());
        return response;
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/id/{id}")
    public ResponseEntity<UserResponseDTO> findByUserId(@PathVariable("id") Long id) {
        log.info("GET /users/id/{} — START", id);
        ResponseEntity<UserResponseDTO> response = userService.findByUserId(id)
                .map(userResponseFactory::toUserResponseDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    log.warn("User with id '{}' not found", id);
                    return ResponseEntity.notFound().build();
                });
        log.info("GET /users/id/{} — END, status={}", id, response.getStatusCode());
        return response;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/id/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable("id") Long id) {
        log.info("DELETE /users/id/{} — START", id);
        userService.deleteUser(id);
        log.info("DELETE /users/id/{} — user deleted successfully", id);
        return ResponseEntity.ok().build();
    }


    @GetMapping("/exists/email")
    public ResponseEntity<Boolean> existsByEmail(@RequestParam("email") String email) {
        log.info("GET /users/exists/email?email={} — START", email);
        boolean exists = userService.existsByEmail(email);
        log.info("GET /users/exists/email — END, email={}, exists={}", email, exists);
        return ResponseEntity.ok(exists);
    }


    @GetMapping("/exists/username")
    public ResponseEntity<Boolean> existsByUsername(@RequestParam("username") String username) {
        log.info("GET /users/exists/username?username={} — START", username);
        boolean exists = userService.existsByUsername(username);
        log.info("GET /users/exists/username — END, username={}, exists={}", username, exists);
        return ResponseEntity.ok(exists);
    }
}