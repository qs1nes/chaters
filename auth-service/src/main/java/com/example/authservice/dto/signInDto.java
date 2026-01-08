package com.example.authservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class signInDto {
    @NotBlank @Size(min = 3) private String username;
    @NotBlank @Size(min = 6) private String password;
}
