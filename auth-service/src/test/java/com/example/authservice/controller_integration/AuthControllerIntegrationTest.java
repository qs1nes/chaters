package com.example.authservice.controller_integration;

import com.example.authservice.client.UserServiceClient;
import com.example.authservice.dto.JwtResponse;
import com.example.authservice.dto.signInDto;
import com.example.authservice.dto.signUpDto;
import com.example.authservice.store.entity.AuthUserEntity;
import com.example.authservice.store.repository.AuthUserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.url=jdbc:h2:mem:auth_controller_db;DB_CLOSE_DELAY=-1;MODE=MySQL",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class AuthControllerIntegrationTest {

    @Autowired
    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    private MockMvc mockMvc;

    @Autowired
    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    private ObjectMapper objectMapper;

    @MockBean
    private UserServiceClient userServiceClient;

    @Autowired
    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    private AuthUserRepository userRepository;

    @Autowired
    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    void signup_success() throws Exception {
        signUpDto userDto = new signUpDto();
        userDto.setUsername("artem");
        userDto.setEmail("artem@gmail.com");
        userDto.setPassword("password123");

        when(userServiceClient.isUsernameAvailable("artem")).thenReturn(true);
        when(userServiceClient.isEmailAvailable("artem@gmail.com")).thenReturn(true);

        mockMvc.perform(
               post("/api/auth/signup")
                       .contentType(MediaType.APPLICATION_JSON)
                       .content(objectMapper.writeValueAsString(userDto)))

                .andExpect(status().isCreated());

        assertThat(userRepository.existsByUsername("artem")).isTrue();
    }

    @Test
    void signup_shouldRollback_whenExternalServiceFails() throws Exception {
        signUpDto userDto = new signUpDto();
        userDto.setUsername("artem");
        userDto.setEmail("artem@gmail.com");
        userDto.setPassword("password123");

        when(userServiceClient.isUsernameAvailable("artem")).thenReturn(true);
        when(userServiceClient.isEmailAvailable("artem@gmail.com")).thenReturn(true);

        doThrow(new RuntimeException())
                .when(userServiceClient).sendUserData(anyString(), anyString());

        mockMvc.perform(
                post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDto)))
                .andExpect(status().isInternalServerError());

        assertThat(userRepository.existsByUsername("artem")).isFalse();
    }

    @Test
    void signup_shouldIsBadRequest_whenDataNotValid() throws Exception {
        signUpDto userDto = new signUpDto();
        userDto.setUsername("ty");
        userDto.setEmail("artem@gmail.com");
        userDto.setPassword("password123");

        mockMvc.perform(
                post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userDto))
        )
                .andExpect(status().isBadRequest());

        assertThat(userRepository.existsByUsername("ty")).isFalse();
    }

    @Test
    void signup_shouldReturnBadRequest_whenDataIsEmpty() throws Exception {
        signUpDto userDto = new signUpDto();
        userDto.setUsername("");
        userDto.setEmail("artem@gmail.com");
        userDto.setPassword("password123");

        mockMvc.perform(
                post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userDto))
        )
                .andExpect(status().isBadRequest());

        assertThat(userRepository.existsByUsername("artem")).isFalse();
    }

    @Test
    void signup_shouldReturnBadRequest_whenEmailIsInvalid() throws Exception {
        signUpDto userDto = new signUpDto();
        userDto.setUsername("artem");
        userDto.setEmail("artemgmail.com");
        userDto.setPassword("password123");

        mockMvc.perform(
                post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDto))
        )
                .andExpect(status().isBadRequest());
        assertThat(userRepository.existsByUsername("artem")).isFalse();
    }

    @Test
    void signup_shouldFail_whenUsernameExists() throws Exception {
        userRepository.saveAndFlush(AuthUserEntity.builder().username("artem").email("artem@gmail.com").password("Password123"). build());

        signUpDto userDto = new signUpDto();
        userDto.setUsername("artem");
        userDto.setEmail("artem@gmail.com");
        userDto.setPassword("password123");

        mockMvc.perform(
                post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userDto))
        )
                .andExpect(status().isBadRequest());
    }

    @Test
    void signin_success() throws Exception {
        String rawPassword = "password123";
        AuthUserEntity user = AuthUserEntity.builder()
                .username("artem")
                .email("artem@gmail.com")
                .password(passwordEncoder.encode(rawPassword))
                .build();
        userRepository.saveAndFlush(user);

        signInDto dto = new signInDto();
        dto.setUsername("artem");
        dto.setPassword(rawPassword);

        mockMvc.perform(post("/api/auth/signin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.token").isString())
                .andExpect(jsonPath("$.username").value("artem"))
                .andExpect(jsonPath("$.email").value("artem@gmail.com"));
    }


    @Test
    void signin_wrongPassword_returnsUnauthorized()throws Exception {
        String rawPassword = "password123";
        String rawPassword2 = "password124";
        AuthUserEntity user = AuthUserEntity.builder()
                .username("artem")
                .email("artem@gmail.com")
                .password(passwordEncoder.encode(rawPassword))
                .build();
        userRepository.saveAndFlush(user);

        signInDto dto = new signInDto();
        dto.setUsername("artem");
        dto.setPassword(rawPassword2);

        mockMvc.perform(
                post("/api/auth/signin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto))
        )
                .andExpect(status().isInternalServerError());
    }

    @Test
    void signin_UserNotFound_ReturnsUnauthorizedOrNotFound()throws Exception {
        String rawPassword = "password123";
        AuthUserEntity user = AuthUserEntity.builder()
                .username("artem")
                .email("artem@gmail.com")
                .password(passwordEncoder.encode(rawPassword))
                .build();
        userRepository.saveAndFlush(user);

        signInDto dto = new signInDto();
        dto.setUsername("artemko");
        dto.setPassword(rawPassword);

        mockMvc.perform(
                post("/api/auth/signin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto))
        )
                .andExpect(status().isInternalServerError());
    }

    @Test
    void signin_UserHasNoRoles_ReturnsTokenWithEmptyRoles() throws Exception {
        String password = "password123";
        AuthUserEntity user = AuthUserEntity.builder()
                .username("roleless")
                .email("no-role@mail.com")
                .password(passwordEncoder.encode(password))
                .roles(new java.util.HashSet<>())
                .build();
        userRepository.saveAndFlush(user);

        signInDto dto = new signInDto();
        dto.setUsername("roleless");
        dto.setPassword(password);

        mockMvc.perform(post("/api/auth/signin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.roles").isEmpty());
    }

    @Test
    void signin_EmptyUsername_ReturnsBadRequest()throws Exception {
        String rawPassword = "password123";
        AuthUserEntity user = AuthUserEntity.builder()
                .username("artem")
                .email("artem@gmail.com")
                .password(passwordEncoder.encode(rawPassword))
                .build();
        userRepository.saveAndFlush(user);

        signInDto dto = new signInDto();
        dto.setUsername("");
        dto.setPassword(rawPassword);

        mockMvc.perform(
                post("/api/auth/signin")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto))
        )
                .andExpect(status().isBadRequest());
    }

    @Test
    void signin_EmptyPassword_ReturnsBadRequest()throws Exception {
        String rawPassword = "password123";
        AuthUserEntity user = AuthUserEntity.builder()
                .username("artem")
                .email("artem@gmail.com")
                .password(passwordEncoder.encode(rawPassword))
                .build();
        userRepository.saveAndFlush(user);

        signInDto dto = new signInDto();
        dto.setUsername("artem");
        dto.setPassword("");

        mockMvc.perform(
                post("/api/auth/signin")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto))
        )
                .andExpect(status().isBadRequest());
    }

    @Test
    void signin_InvalidJsonStructure_ReturnsBadRequest() throws Exception {
        String brokenJson = "{\"username\": \"artem\", \"password\": \"123456\"";

        mockMvc.perform(post("/api/auth/signin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(brokenJson))

                .andExpect(status().isInternalServerError());
    }

    @Test
    void signin_UsernameCaseSensitivity()throws Exception {
        String rawPassword = "password123";
        AuthUserEntity user = AuthUserEntity.builder()
                .username("artem")
                .email("artem@gmail.com")
                .password(passwordEncoder.encode(rawPassword))
                .build();
        userRepository.saveAndFlush(user);

        signInDto dto = new signInDto();
        dto.setUsername("Artem");
        dto.setPassword(rawPassword);

        mockMvc.perform(
                post("/api/auth/signin")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto))
        )
                .andExpect(status().isInternalServerError());
    }

    @Test
    void signin_SpecialCharactersInPassword()throws Exception {
        String rawPassword = "password123";
        AuthUserEntity user = AuthUserEntity.builder()
                .username("artem")
                .email("artem@gmail.com")
                .password(passwordEncoder.encode(rawPassword))
                .build();
        userRepository.saveAndFlush(user);

        signInDto dto = new signInDto();
        dto.setUsername("artem");
        dto.setPassword("password123@");

        mockMvc.perform(
                post("/api/auth/signin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto))
        )

                .andExpect(status().isInternalServerError());
    }
}
