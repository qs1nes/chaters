package com.example.authservice.dto;

import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class signInDto {
    private String username;
    private String password;
}
