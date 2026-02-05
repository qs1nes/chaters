package com.example.authservice.service;

import com.example.authservice.store.entity.AuthRole;
import com.example.authservice.store.entity.AuthUserEntity;
import com.example.authservice.store.repository.AuthRoleRepository;
import com.example.authservice.store.repository.AuthUserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AdminServiceTest {
    @Mock
    private AuthUserRepository authUserRepository;

    @Mock
    private AuthRoleRepository authRoleRepository;

    @InjectMocks
    private AdminService adminService;

    @Test
    void addRoleToUser_success() {
        AuthRole roleUser = AuthRole.builder()
                .id(1L)
                .role("ROLE_USER")
                .description("User role")
                .build();

        AuthRole roleAdmin = AuthRole.builder()
                .id(2L)
                .role("ROLE_ADMIN")
                .description("Admin role")
                .build();

        AuthUserEntity user = AuthUserEntity.builder()
                .id(1L)
                .username("artem")
                .email("artem@gmail.com")
                .password("$2a$10$encodedPassword")
                .roles(new HashSet<>())
                .build();

        user.getRoles().add(roleUser);

        when(authUserRepository.findById(1L)).thenReturn(Optional.of(user));
        when(authRoleRepository.findByRole("ROLE_ADMIN")).thenReturn(Optional.of(roleAdmin));
        when(authUserRepository.save(any(AuthUserEntity.class))).thenReturn(user);

        adminService.addRoleToUser(1L, "ROLE_ADMIN");

        verify(authUserRepository).findById(1L);
        verify(authRoleRepository).findByRole("ROLE_ADMIN");
        verify(authUserRepository).save(user);

        assertTrue(user.getRoles().contains(roleAdmin), "User should have ROLE_ADMIN");
        assertTrue(user.getRoles().contains(roleUser), "User should still have ROLE_USER");
        assertEquals(2, user.getRoles().size(), "User should have 2 roles");
    }

    @Test
    void addRoleToUser_userNotFound_throwsException() {
        // Given
        when(authUserRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> adminService.addRoleToUser(1L, "ROLE_ADMIN"),
                "Should throw EntityNotFoundException when user not found"
        );

        assertEquals("User not found", exception.getMessage());
        verify(authUserRepository).findById(1L);
        verify(authRoleRepository, never()).findByRole(anyString());
        verify(authUserRepository, never()).save(any());
    }

    @Test
    void addRoleToUser_roleNotFound_throwsException() {
        AuthUserEntity user = AuthUserEntity.builder()
                .id(1L)
                .username("artem")
                .email("artem@gmail.com")
                .password("$2a$10$encodedPassword")
                .roles(new HashSet<>())
                .build();

        when(authUserRepository.findById(1L)).thenReturn(Optional.of(user));
        when(authRoleRepository.findByRole("ROLE_ADMIN")).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> adminService.addRoleToUser(1L, "ROLE_ADMIN"),
                "Should throw EntityNotFoundException when role not found"
        );

        assertEquals("Role not found", exception.getMessage());
        verify(authUserRepository).findById(1L);
        verify(authRoleRepository).findByRole("ROLE_ADMIN");
        verify(authUserRepository, never()).save(any());
    }

    @Test
    void addRoleToUser_addingSameRoleTwice_shouldNotDuplicate() {
        AuthRole roleAdmin = AuthRole.builder()
                .id(2L)
                .role("ROLE_ADMIN")
                .description("Admin role")
                .build();

        AuthUserEntity user = AuthUserEntity.builder()
                .id(1L)
                .username("artem")
                .email("artem@gmail.com")
                .password("$2a$10$encodedPassword")
                .roles(new HashSet<>())
                .build();

        user.getRoles().add(roleAdmin);

        when(authUserRepository.findById(1L)).thenReturn(Optional.of(user));
        when(authRoleRepository.findByRole("ROLE_ADMIN")).thenReturn(Optional.of(roleAdmin));
        when(authUserRepository.save(any(AuthUserEntity.class))).thenReturn(user);

        adminService.addRoleToUser(1L, "ROLE_ADMIN");

        verify(authUserRepository).save(user);
        assertEquals(1, user.getRoles().size(), "Should not duplicate role - Set prevents duplicates");
        assertTrue(user.getRoles().contains(roleAdmin));
    }

    @Test
    void addRoleToUser_addMultipleRoles_success() {
        AuthRole roleUser = AuthRole.builder()
                .id(1L)
                .role("ROLE_USER")
                .description("User role")
                .build();

        AuthRole roleModerator = AuthRole.builder()
                .id(3L)
                .role("ROLE_MODERATOR")
                .description("Moderator role")
                .build();

        AuthUserEntity user = AuthUserEntity.builder()
                .id(1L)
                .username("artem")
                .email("artem@gmail.com")
                .password("$2a$10$encodedPassword")
                .roles(new HashSet<>())
                .build();

        user.getRoles().add(roleUser);

        when(authUserRepository.findById(1L)).thenReturn(Optional.of(user));
        when(authRoleRepository.findByRole("ROLE_MODERATOR")).thenReturn(Optional.of(roleModerator));
        when(authUserRepository.save(any(AuthUserEntity.class))).thenReturn(user);

        adminService.addRoleToUser(1L, "ROLE_MODERATOR");

        verify(authUserRepository).findById(1L);
        verify(authRoleRepository).findByRole("ROLE_MODERATOR");
        verify(authUserRepository).save(user);

        assertTrue(user.getRoles().contains(roleUser));
        assertTrue(user.getRoles().contains(roleModerator));
        assertEquals(2, user.getRoles().size());
    }

    @Test
    void addRoleToUser_userWithNoRoles_success() {
        AuthRole roleAdmin = AuthRole.builder()
                .id(2L)
                .role("ROLE_ADMIN")
                .description("Admin role")
                .build();

        AuthUserEntity user = AuthUserEntity.builder()
                .id(1L)
                .username("artem")
                .email("artem@gmail.com")
                .password("$2a$10$encodedPassword")
                .roles(new HashSet<>())
                .build();

        when(authUserRepository.findById(1L)).thenReturn(Optional.of(user));
        when(authRoleRepository.findByRole("ROLE_ADMIN")).thenReturn(Optional.of(roleAdmin));
        when(authUserRepository.save(any(AuthUserEntity.class))).thenReturn(user);

        adminService.addRoleToUser(1L, "ROLE_ADMIN");

        verify(authUserRepository).save(user);
        assertTrue(user.getRoles().contains(roleAdmin));
        assertEquals(1, user.getRoles().size());
    }
}