package com.example.userservice.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserResponseDTO {
    Long id;
    @NotBlank(message = "Username is required")
    String username;
    @Email(message = "Email should be valid")
    String email;
    String avatarUrl;
    LocalDateTime createdAt;
}
