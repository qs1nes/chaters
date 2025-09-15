package com.example.userservice.controller;

import com.example.userservice.api.dto.UserResponseDTO;
import com.example.userservice.api.factories.UserResponseFactory;
import com.example.userservice.config.JwtAuthenticationFilter;
import com.example.userservice.service.UserService;
import com.example.userservice.store.entity.UserEntity;
import com.example.userservice.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = UserController.class)
@TestPropertySource(properties = "spring.thymeleaf.check-template-location=false")
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private UserResponseFactory userResponseFactory;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    private void mockJwtFilter() throws Exception {
        doAnswer(invocation -> {
            HttpServletRequest request = invocation.getArgument(0);
            HttpServletResponse response = invocation.getArgument(1);
            FilterChain filterChain = invocation.getArgument(2);

            filterChain.doFilter(request, response);
            return null;
        }).when(jwtAuthenticationFilter).doFilter(any(HttpServletRequest.class), any(HttpServletResponse.class), any(FilterChain.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /users/username/{username} -> 200 OK + body")
    void findByUserName_success() throws Exception {
        String username = "testuser";
        UserEntity entity = new UserEntity();
        entity.setId(1L);
        entity.setUsername(username);
        entity.setEmail("test@example.com");

        UserResponseDTO dto = UserResponseDTO.builder()
                .id(1L)
                .username(username)
                .email("test@example.com")
                .build();

        when(userService.findByUserName(username)).thenReturn(Optional.of(entity));
        when(userResponseFactory.toUserResponseDTO(entity)).thenReturn(dto);
        mockJwtFilter();

        mockMvc.perform(get("/users/username/{username}", username))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.username").value(username))
                .andExpect(jsonPath("$.email").value("test@example.com"));
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /users/username/{username} -> 404 if not found")
    void findByUserName_notFound() throws Exception {
        String username = "nouser";
        when(userService.findByUserName(username)).thenReturn(Optional.empty());
        mockJwtFilter();

        mockMvc.perform(get("/users/username/{username}", username))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /users/id/{id} -> 200 OK + body")
    void findByUserId_success() throws Exception {
        Long id = 5L;
        String username = "mary";
        UserEntity entity = new UserEntity();
        entity.setId(id);
        entity.setUsername(username);

        UserResponseDTO dto = UserResponseDTO.builder()
                .id(id)
                .username(username)
                .build();

        when(userService.findByUserId(id)).thenReturn(Optional.of(entity));
        when(userResponseFactory.toUserResponseDTO(entity)).thenReturn(dto);
        mockJwtFilter();

        mockMvc.perform(get("/users/id/{id}", id))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.username").value(username));
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("DELETE /users/id/{id} -> 200 OK")
    void deleteUser_success() throws Exception {
        Long id = 10L;
        doNothing().when(userService).deleteUser(id);
        mockJwtFilter();

        mockMvc.perform(delete("/users/id/{id}", id)
                        .with(csrf()))
                .andExpect(status().isOk());

        verify(userService).deleteUser(id);
    }


    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /users/exists/email -> returns true")
    void existsByEmail_success() throws Exception {
        String email = "test@example.com";
        when(userService.existsByEmail(email)).thenReturn(true);
        mockJwtFilter();

        mockMvc.perform(get("/users/exists/email").param("email", email))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").value(true));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("GET /users/exists/username -> returns false")
    void existsByUsername_success() throws Exception {
        String username = "johnny";
        when(userService.existsByUsername(username)).thenReturn(false);
        mockJwtFilter();

        mockMvc.perform(get("/users/exists/username").param("username", username))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").value(false));
    }
}