package com.example.authservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class JwtResponse {
    @NotBlank(message = "Token cannot be blank")
    private String token;
    @NotBlank(message = "Username is required")
    private String username;
    @Email(message = "Email should be valid")
    private  String email;
    @NotEmpty(message = "Roles cannot be empty")
    private List<String> roles;
}
