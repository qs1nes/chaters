package com.example.authservice.service;

import com.example.authservice.client.UserServiceClient;
import com.example.authservice.dto.JwtResponse;
import com.example.authservice.dto.SignInDto;
import com.example.authservice.dto.SignUpDto;
import com.example.authservice.store.entity.AuthRole;
import com.example.authservice.store.entity.AuthUserEntity;
import com.example.authservice.store.repository.AuthRoleRepository;
import com.example.authservice.store.repository.AuthUserRepository;
import com.example.authservice.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {
    @Mock
    private AuthUserRepository userRepository;

    @Mock
    private AuthRoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private UserServiceClient userServiceClient;

    @InjectMocks
    private AuthService authService;

    @Test
    void login_success() {
        SignInDto dto = new SignInDto();
        dto.setUsername("artem");
        dto.setPassword("password123");

        AuthRole roleUser = AuthRole.builder()
                .role("ROLE_USER")
                .description("User role")
                .build();

        AuthUserEntity user = AuthUserEntity.builder()
                .id(1L)
                .username("artem")
                .email("artem@gmail.com")
                .password("$2a$10$encodedPassword")
                .roles(Collections.singleton(roleUser))
                .build();

        when(userRepository.findByUsername("artem"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("password123", "$2a$10$encodedPassword"))
                .thenReturn(true);

        when(jwtUtil.generateToken(
                eq("artem"),
                eq("artem@gmail.com"),
                anyList()
        )).thenReturn("fake-jwt-token-12345");

        ResponseEntity<JwtResponse> response = authService.login(dto);

        assertNotNull(response, "response is null");

        assertEquals(200, response.getStatusCode().value(),
                "Status code should be 200 OK");

        assertNotNull(response.getBody(), "body is null");

        assertEquals("fake-jwt-token-12345", response.getBody().getToken(),
                "token should match");

        assertEquals("artem", response.getBody().getUsername(),
                "username should match");

        assertEquals("artem@gmail.com",response.getBody().getEmail(),
                "email should match");

        assertNotNull(response.getBody().getRoles(),
                "roles should not be null");

        assertTrue(response.getBody().getRoles().contains("ROLE_USER"),
                "Roles should contain ROLE_USER");

        verify(userRepository, times(1)).findByUsername("artem");
        verify(passwordEncoder, times(1)).matches("password123", "$2a$10$encodedPassword");
        verify(jwtUtil, times(1)).generateToken(
                eq("artem"),
                eq("artem@gmail.com"),
                anyList()
        );
    }

    @Test
    void login_fail() {
        SignInDto dto = new SignInDto();
        dto.setUsername("artem");
        dto.setPassword("password123");

        when(userRepository.findByUsername("artem")).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> authService.login(dto),"Should throw RuntimeException when user not found");

        assertEquals("Username not found", exception.getMessage(),
                "Exception message should be 'Username not found'");


        verify(userRepository, times(1)).findByUsername("artem");

        verify(passwordEncoder, never()).matches(anyString(), anyString());

        verify(jwtUtil, never()).generateToken(anyString(), anyString(), anyList());

    }

    @Test
    void password_not_match() {
        SignInDto dto = new SignInDto();
        dto.setUsername("artem");
        dto.setPassword("password123");

        AuthRole role = AuthRole.builder()
                .role("ROLE_USER")
                .build();

        AuthUserEntity user = AuthUserEntity.builder()
                .id(1L)
                .username("artem")
                .email("artem@gmail.com")
                .password("$2a$10$encodedPassword")
                .roles(Collections.singleton(role))
                .build();


        when(userRepository.findByUsername("artem"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("password123", "$2a$10$encodedPassword")).thenReturn(false);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> authService.login(dto),"Should throw RuntimeException");

        assertEquals("Invalid password", exception.getMessage(),
                "Exception message should be 'Invalid password'");
        verify(userRepository, times(1)).findByUsername("artem");

        verify(passwordEncoder, times(1)).matches("password123", "$2a$10$encodedPassword");

        verify(jwtUtil, never()).generateToken(anyString(), anyString(), anyList());
    }

    @Test
    void login_withNullUsername_shouldThrowException() {
        SignInDto dto = new SignInDto();
        dto.setUsername(null);
        dto.setPassword("password123");

        when(userRepository.findByUsername(null))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> authService.login(dto),
                "Should throw RuntimeException when username is null"
        );

        assertEquals("Username not found", exception.getMessage());

        verify(userRepository, times(1)).findByUsername(null);
        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(jwtUtil, never()).generateToken(anyString(), anyString(), anyList());
    }

    @Test
    void login_withEmptyUsername_shouldThrowException() {
        SignInDto dto = new SignInDto();
        dto.setUsername("");
        dto.setPassword("password123");

        when(userRepository.findByUsername(""))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> authService.login(dto),
                "Should throw RuntimeException when username is empty"
        );

        assertEquals("Username not found", exception.getMessage());

        verify(userRepository, times(1)).findByUsername("");
        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(jwtUtil, never()).generateToken(anyString(), anyString(), anyList());
    }

    @Test
    void login_withEmptyUsernameAndPassword_shouldThrowException() {
        SignInDto dto = new SignInDto();
        dto.setUsername("");
        dto.setPassword("");

        when(userRepository.findByUsername(""))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> authService.login(dto),
                "Should throw RuntimeException when username is empty"
        );

        assertEquals("Username not found", exception.getMessage(),
                "Exception message should be 'Username not found'");

        verify(userRepository, times(1)).findByUsername("");
        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(jwtUtil, never()).generateToken(anyString(), anyString(), anyList());
    }

    @Test
    void register_success(){
        SignUpDto dto = new SignUpDto();
        dto.setUsername("artem");
        dto.setEmail("artem@gmail.com");
        dto.setPassword("password123");

        AuthRole role =  AuthRole.builder()
                .role("ROLE_USER")
                .build();

        AuthUserEntity user = AuthUserEntity.builder()
                .id(1L)
                .username("artem")
                .email("artem@gmail.com")
                .password("$2a$10$encodedPassword")
                .roles(Collections.singleton(role))
                .build();

        when(userRepository.existsByUsername("artem")).thenReturn(false);
        when(userRepository.existsByEmail("artem@gmail.com")).thenReturn(false);
        when(userServiceClient.isUsernameAvailable("artem")).thenReturn(true);
        when(userServiceClient.isEmailAvailable("artem@gmail.com")).thenReturn(true);

        when(roleRepository.findByRole("ROLE_USER")).thenReturn(Optional.of(role));

        when(passwordEncoder.encode("password123")).thenReturn("$2a$10$encodedPassword");

        when(userRepository.save(any(AuthUserEntity.class))).thenReturn(user);

        doNothing().when(userServiceClient).sendUserData("artem", "artem@gmail.com");

        ResponseEntity<AuthUserEntity> response = authService.register(dto);

        assertNotNull(response, "Response should not be null");
        assertEquals(201, response.getStatusCode().value(), "Status code should be 201 CREATED");
        assertNotNull(response.getBody(), "Response body should not be null");
        assertEquals("artem", response.getBody().getUsername(), "Username should match");
        assertEquals("artem@gmail.com", response.getBody().getEmail(), "Email should match");
        assertEquals("$2a$10$encodedPassword", response.getBody().getPassword(), "Password should be encoded");
        assertTrue(response.getBody().getRoles().contains(role), "Roles should contain ROLE_USER");

        verify(userRepository, times(1)).existsByUsername("artem");
        verify(userRepository, times(1)).existsByEmail("artem@gmail.com");
        verify(userServiceClient, times(1)).isUsernameAvailable("artem");
        verify(userServiceClient, times(1)).isEmailAvailable("artem@gmail.com");
        verify(roleRepository, times(1)).findByRole("ROLE_USER");
        verify(passwordEncoder, times(1)).encode("password123");
        verify(userRepository, times(1)).save(any(AuthUserEntity.class));
        verify(userServiceClient, times(1)).sendUserData("artem", "artem@gmail.com");

    }

    @Test
    void register_withNullUsername_shouldThrowException() {
        SignUpDto dto = new SignUpDto();
        dto.setUsername(null);
        dto.setEmail("artem@gmail.com");
        dto.setPassword("password123");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(dto),
                "Should throw IllegalArgumentException when username is null"
        );

        assertEquals("Username cannot be null or empty", exception.getMessage(),
                "Exception message should match");


        verify(userRepository, never()).existsByUsername(anyString());
        verify(userRepository, never()).existsByEmail(anyString());
        verify(userRepository, never()).save(any(AuthUserEntity.class));
        verify(passwordEncoder, never()).encode(anyString());
        verify(userServiceClient, never()).isUsernameAvailable(anyString());
        verify(userServiceClient, never()).isEmailAvailable(anyString());
        verify(userServiceClient, never()).sendUserData(anyString(), anyString());
    }

    @Test
    void register_withEmptyUsername_shouldThrowException() {
        SignUpDto dto = new SignUpDto();
        dto.setUsername("");
        dto.setEmail("artem@gmail.com");
        dto.setPassword("password123");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(dto),
                "Should throw IllegalArgumentException when username is empty"
        );

        assertEquals("Username cannot be null or empty", exception.getMessage(),
                "Exception message should match");

        verify(userRepository, never()).existsByUsername(anyString());
        verify(userRepository, never()).existsByEmail(anyString());
        verify(userRepository, never()).save(any(AuthUserEntity.class));
        verify(passwordEncoder, never()).encode(anyString());
        verify(userServiceClient, never()).isUsernameAvailable(anyString());
        verify(userServiceClient, never()).isEmailAvailable(anyString());
        verify(userServiceClient, never()).sendUserData(anyString(), anyString());
    }

    @Test
    void register_withShortPassword_shouldThrowException() {
        SignUpDto dto = new SignUpDto();
        dto.setUsername("artem");
        dto.setEmail("artem@gmail.com");
        dto.setPassword("pass");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(dto),
                "Should throw IllegalArgumentException when password is short"
        );

        assertEquals("Password must be at least 6 characters", exception.getMessage(),
                "Exception message should match");

        verify(userRepository, never()).existsByUsername(anyString());
        verify(userRepository, never()).existsByEmail(anyString());
        verify(userRepository, never()).save(any(AuthUserEntity.class));
        verify(passwordEncoder, never()).encode(anyString());
        verify(userServiceClient, never()).isUsernameAvailable(anyString());
        verify(userServiceClient, never()).isEmailAvailable(anyString());
        verify(userServiceClient, never()).sendUserData(anyString(), anyString());
    }

    @Test
    void register_withNotValidEmail_shouldThrowException() {
        SignUpDto dto = new SignUpDto();
        dto.setUsername("artem");
        dto.setEmail("artem#$@gmail.com");
        dto.setPassword("password123");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(dto),
                "Should throw IllegalArgumentException when email is empty"
        );

        assertEquals("Invalid email format", exception.getMessage(),
                "Exception message should match");

        verify(userRepository, never()).existsByUsername(anyString());
        verify(userRepository, never()).existsByEmail(anyString());
        verify(userRepository, never()).save(any(AuthUserEntity.class));
        verify(passwordEncoder, never()).encode(anyString());
        verify(userServiceClient, never()).isUsernameAvailable(anyString());
        verify(userServiceClient, never()).isEmailAvailable(anyString());
        verify(userServiceClient, never()).sendUserData(anyString(), anyString());
    }

    @Test
    void register_usernameAlreadyExists_shouldThrowException() {
        SignUpDto dto = new SignUpDto();
        dto.setUsername("artem");
        dto.setEmail("artem@gmail.com");
        dto.setPassword("password123");

        when(userRepository.existsByUsername("artem")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(dto),
                "Should throw IllegalArgumentException when username already exists"
        );

        assertEquals("Username is already in use", exception.getMessage());


        verify(userRepository, times(1)).existsByUsername("artem");

        verify(userRepository, never()).existsByEmail(anyString());
        verify(userRepository, never()).save(any(AuthUserEntity.class));
        verify(passwordEncoder, never()).encode(anyString());
        verify(userServiceClient, never()).isUsernameAvailable(anyString());
        verify(userServiceClient, never()).isEmailAvailable(anyString());
        verify(userServiceClient, never()).sendUserData(anyString(), anyString());
    }

    @Test
    void register_emailAlreadyExists_shouldThrowException() {
        SignUpDto dto = new SignUpDto();
        dto.setUsername("artem");
        dto.setEmail("artem@gmail.com");
        dto.setPassword("password123");

        when(userRepository.existsByUsername("artem")).thenReturn(false);
        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                ()-> authService.register(dto),
                "Email already exists"
        );

        assertEquals("Email is already in use", exception.getMessage(),
                "Exception message should match");



        verify(userRepository, times(1)).existsByUsername("artem");
        verify(userRepository, times(1)).existsByEmail("artem@gmail.com");

        verify(userRepository, never()).save(any(AuthUserEntity.class));
        verify(passwordEncoder, never()).encode(anyString());
        verify(userServiceClient, never()).isUsernameAvailable(anyString());
        verify(userServiceClient, never()).isEmailAvailable(anyString());
        verify(userServiceClient, never()).sendUserData(anyString(), anyString());
    }


}
