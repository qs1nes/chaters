package com.example.userservice.controller;

import com.example.userservice.api.dto.UserRequestDTO;
import com.example.userservice.api.factories.UserRequestFactory;
import com.example.userservice.config.JwtAuthenticationFilter;
import com.example.userservice.store.entity.Role;
import com.example.userservice.store.entity.UserEntity;
import com.example.userservice.store.repository.RoleRepository;
import com.example.userservice.store.repository.UserRepository;
import com.example.userservice.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = RegistrationController.class)
@AutoConfigureMockMvc(addFilters = false)
@TestPropertySource(properties = "spring.thymeleaf.check-template-location=false")
class RegistrationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private AuthenticationManager authenticationManager;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private UserRequestFactory userRequestFactory;

    @MockitoBean
    private RoleRepository roleRepository;

    private void mockJwtFilter() throws Exception {
        doAnswer(inv -> {
            HttpServletRequest req = inv.getArgument(0);
            HttpServletResponse res = inv.getArgument(1);
            FilterChain chain = inv.getArgument(2);
            chain.doFilter(req, res);
            return null;
        }).when(jwtAuthenticationFilter)
                .doFilter(any(HttpServletRequest.class),
                        any(HttpServletResponse.class),
                        any(FilterChain.class));
    }

        @Test
        @DisplayName("POST /auth/signup -> 200 OK + JSON body")
        void signup_success() throws Exception {
            mockJwtFilter();

            String username = "testuser";
            String email = "test@test.com";
            String password = "testpassword";

            UserRequestDTO requestDto = UserRequestDTO.builder()
                    .username(username)
                    .email(email)
                    .password(password)
                    .roles(Collections.emptySet())
                    .build();

            when(userRepository.existsByUsername(username)).thenReturn(false);
            when(passwordEncoder.encode(password)).thenReturn("encodedPwd");
            when(roleRepository.findByName("USER"))
                    .thenReturn(Optional.of(new Role(1L, "USER")));

            UserEntity savedUser = new UserEntity();
            savedUser.setUsername(username);
            savedUser.setEmail(email);
            savedUser.setPasswordHash("encodedPwd");
            savedUser.setRoles(Set.of(new Role(1L, "USER")));

            when(userRequestFactory.toUserEntity(any(UserRequestDTO.class))).thenReturn(savedUser);
            when(userRequestFactory.toUserRequestDTO(any(UserEntity.class))).thenReturn(requestDto);

            mockMvc.perform(post("/auth/signup")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "username": "%s",
                                      "email": "%s",
                                      "password": "%s",
                                      "roles": []
                                    }
                                    """.formatted(username, email, password)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.username").value(username))
                    .andExpect(jsonPath("$.email").value(email));

            verify(userRepository).save(any(UserEntity.class));
        }

    @Test
    @DisplayName("POST /auth/signin -> 200 OK + JSON body")
    void signin_success() throws Exception {
        mockJwtFilter();

        String username = "testuser";
        String password = "testpassword";

        UserEntity mockUser = new UserEntity();
        mockUser.setUsername(username);
        mockUser.setPasswordHash(password);
        mockUser.setRoles(Set.of(new Role(1L, "USER")));

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(mockUser));
        when(jwtUtil.generateToken(eq(username), any())).thenReturn("mocked-jwt-token");

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class))
        ).thenReturn(
                new UsernamePasswordAuthenticationToken(username, password, List.of())
        );

        String json = """
        {
          "username": "%s",
          "password": "%s"
        }
        """.formatted(username, password);

        mockMvc.perform(post("/auth/signin")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(content().string("mocked-jwt-token"));
    }


}
