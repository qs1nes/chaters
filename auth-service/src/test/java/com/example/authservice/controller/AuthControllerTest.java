package com.example.authservice.controller;

import com.example.authservice.dto.JwtResponse;
import com.example.authservice.dto.signInDto;
import com.example.authservice.dto.signUpDto;
import com.example.authservice.service.AuthService;
import com.example.authservice.store.entity.AuthUserEntity;
import com.example.authservice.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.HttpClientErrorException;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@EnableMethodSecurity
@AutoConfigureMockMvc(addFilters = false)
public class AuthControllerTest {

    @Autowired
    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtUtil jwtUtil;

    @Autowired
    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    private ObjectMapper objectMapper;

    @Test
    void login_success() throws Exception {
        signInDto dto = new signInDto();
        dto.setUsername("artem");
        dto.setPassword("password123");

        List<String> roles = Arrays.asList("ROLE_USER");
        JwtResponse jwtResponse = new JwtResponse(
                "mock-jwt-token-123",
                "artem",
                "artem@example.com",
                roles
        );

        when(authService.login(any(signInDto.class)))
                .thenReturn(ResponseEntity.ok(jwtResponse));

        mockMvc.perform(
                        post("/api/auth/signin")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto))
                                .with(csrf())
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("mock-jwt-token-123"))
                .andExpect(jsonPath("$.username").value("artem"))
                .andExpect(jsonPath("$.email").value("artem@example.com"))
                .andExpect(jsonPath("$.roles[0]").value("ROLE_USER"));

        verify(authService, times(1)).login(any(signInDto.class));
    }

    @Test
    void login_wrongData_fail() throws Exception {
        signInDto dto = new signInDto();
        dto.setUsername("artem");
        dto.setPassword("wrong_password");


        doReturn(ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .contentType(MediaType.APPLICATION_JSON)
                .body("Wrong data!")
        ).when(authService).login(any(signInDto.class));


        mockMvc.perform(
                post("/api/auth/signin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto))
                        .with(csrf())
        )
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Wrong data!"));
        verify(authService, times(1)).login(any(signInDto.class));
    }

    @Test
    void login_userNotRegistered_returnsUnauthorized() throws Exception {
        signInDto dto = new signInDto();
        dto.setUsername("unknown_user");
        dto.setPassword("password123");

        doReturn(ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .contentType(MediaType.TEXT_PLAIN)
                .body("User not found"))
                .when(authService).login(any(signInDto.class));

        mockMvc.perform(
                        post("/api/auth/signin")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto))
                                .with(csrf())
                )
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("User not found"));

        verify(authService, times(1)).login(any(signInDto.class));
    }

    @Test
    void register_success() throws Exception {
        signUpDto dto = new signUpDto();
        dto.setUsername("artem");
        dto.setEmail("artem@example.com");
        dto.setPassword("password123");

        AuthUserEntity savedUser = AuthUserEntity.builder()
                .id(1L)
                .username("artem")
                .email("artem@example.com")
                .build();

        when(authService.register(any(signUpDto.class)))
                .thenReturn(ResponseEntity.status(HttpStatus.CREATED).body(savedUser));

        mockMvc.perform(
                        post("/api/auth/signup")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto))
                                .with(csrf())
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("artem"))
                .andExpect(jsonPath("$.email").value("artem@example.com"));

        verify(authService, times(1)).register(any(signUpDto.class));
    }

    @Test
    void register_usernameAlreadyInUse() throws Exception {
        signUpDto dto = new signUpDto();
        dto.setUsername("artem");
        dto.setEmail("artem@example.com");
        dto.setPassword("password123");

        doThrow(new IllegalArgumentException("Username is already in use"))
                .when(authService).register(any(signUpDto.class));

        mockMvc.perform(
                post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto))
                        .with(csrf())
        )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.messages[0]").value("Username is already in use"));

        verify(authService, times(1)).register(any(signUpDto.class));
    }

    @Test
    void register_blankFields_shouldFail() throws Exception {
        signUpDto dto = new signUpDto();
        dto.setUsername("");
        dto.setEmail("artem@example.com");
        dto.setPassword("password123");


        mockMvc.perform(
                        post("/api/auth/signup")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto))
                                .with(csrf())
                )
                .andExpect(status().isBadRequest());

        verify(authService, never()).register(any());
    }

    @Test
    void register_incorrectEmailFormat() throws Exception {
        signUpDto dto = new signUpDto();
        dto.setUsername("artem");
        dto.setEmail("not-an-email");
        dto.setPassword("password123");

        mockMvc.perform(
                post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto))
                        .with(csrf())
        )
                .andExpect(status().isBadRequest());

        verify(authService, never()).register(any());
    }

    @Test
    void register_shortPassword() throws Exception {
        signUpDto dto = new signUpDto();
        dto.setUsername("artem");
        dto.setEmail("artem@example.com");
        dto.setPassword("fa");

        mockMvc.perform(
                post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto))
                        .with(csrf())
        )
                .andExpect(status().isBadRequest());

        verify(authService, never()).register(any());
    }
}