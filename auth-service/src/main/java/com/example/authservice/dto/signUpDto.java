package com.example.authservice.dto;

import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class signUpDto {
    private String username;
    private String email;
    private String password;
}
