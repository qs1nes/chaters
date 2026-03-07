package com.example.userservice.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AuthResponseDto {
    @NotBlank(message = "Token cannot be blank")
    private String token;
    @NotBlank(message = "Username is required")
    private String username;
    @Email(message = "Email should be valid")
    private String email;
}
