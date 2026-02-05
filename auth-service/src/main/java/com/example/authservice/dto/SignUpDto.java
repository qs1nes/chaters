package com.example.authservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SignUpDto {
    @NotBlank @Size(min = 3)private String username;
    @Email(message = "Email should be valid") private String email;
    @NotBlank @Size(min = 6) private String password;
}
