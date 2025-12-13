package com.example.authservice.client;

import com.example.authservice.dto.AuthResponseDto;
import lombok.RequiredArgsConstructor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;



@Slf4j
@Component
@RequiredArgsConstructor
public class UserServiceClient {

    private final RestTemplate restTemplate;

    @Value("${userservice.url}")
    private String userServiceUrl;


    public boolean isUsernameAvailable(String username) {
        try {
            String url = userServiceUrl + "/users/exists/username?username=" + username;
            ResponseEntity<Boolean> response = restTemplate.getForEntity(url, Boolean.class);
            return !response.getBody(); // true якщо НЕ існує
        } catch (Exception e) {
            log.error("Failed to check username availability: {}", e.getMessage());
            return false;
        }
    }

    public boolean isEmailAvailable(String email) {
        try {
            String url = userServiceUrl + "/users/exists/email?email=" + email;
            ResponseEntity<Boolean> response = restTemplate.getForEntity(url, Boolean.class);
            return !response.getBody();
        } catch (Exception e) {
            log.error("Failed to check email availability: {}", e.getMessage());
            return false;
        }
    }

    public void sendUserData(String username, String email) {
        String url = userServiceUrl + "/users/internal/create";

        AuthResponseDto dto = AuthResponseDto.builder()
                .username(username)
                .email(email)
                .build();

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, dto, String.class);
            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new RuntimeException("Failed to sync user data");
            }
        } catch (Exception e) {
            log.error("Failed to send user data to UserService: {}", e.getMessage());
            throw new RuntimeException("User service synchronization failed", e);
        }
    }
}
