package com.example.userservice.api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FollowerResponseDTO {
    Long id;
    @NotBlank(message = "Username is required")
    String username;
    String avatarUrl;
}
