package com.example.authservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class signUpDto {
    @NotBlank @Size(min = 3)private String username;
    @Email private String email;
    @Size(min = 6) private String password;
}
