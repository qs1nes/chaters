package com.example.userservice.service;

import com.example.userservice.store.entity.UserEntity;
import com.example.userservice.store.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    UserRepository userRepository;

    @InjectMocks
    UserService userService;

    @Test
    void findByUserName_success() {
        String username = "testuser";
        UserEntity user = new UserEntity();
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));

        Optional<UserEntity> result = userService.findByUserName(username);

        assertTrue(result.isPresent());
        verify(userRepository).findByUsername(username);
    }

    @Test
    void findByUserName_invalid() {
        assertThrows(IllegalArgumentException.class, () -> userService.findByUserName(null));
        assertThrows(IllegalArgumentException.class, () -> userService.findByUserName("  "));
        verify(userRepository, never()).findByUsername(any());
    }


    @Test
    void findByUserId_success() {
        Long id = 1L;
        UserEntity user = new UserEntity();
        when(userRepository.findById(id)).thenReturn(Optional.of(user));

        Optional<UserEntity> result = userService.findByUserId(id);

        assertTrue(result.isPresent());
        verify(userRepository).findById(id);
    }

    @Test
    void findByUserId_invalid() {
        assertThrows(IllegalArgumentException.class, () -> userService.findByUserId(null));
        assertThrows(IllegalArgumentException.class, () -> userService.findByUserId(0L));
        verify(userRepository, never()).findById(any());
    }


    @Test
    void deleteUser_success() {
        Long id = 1L;
        when(userRepository.existsById(id)).thenReturn(true);

        userService.deleteUser(id);

        verify(userRepository).deleteById(id);
    }

    @Test
    void deleteUser_notFound() {
        Long id = 1L;
        when(userRepository.existsById(id)).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> userService.deleteUser(id));
        verify(userRepository, never()).deleteById(any());
    }

    @Test
    void deleteUser_invalid() {
        assertThrows(IllegalArgumentException.class, () -> userService.deleteUser(null));
        assertThrows(IllegalArgumentException.class, () -> userService.deleteUser(0L));
        verify(userRepository, never()).deleteById(any());
    }


    @Test
    void existsByEmail_success() {
        String email = "test@example.com";
        when(userRepository.existsByEmail(email)).thenReturn(true);

        boolean result = userService.existsByEmail(email);

        assertTrue(result);
        verify(userRepository).existsByEmail(email);
    }

    @Test
    void existsByEmail_invalid() {
        assertThrows(IllegalArgumentException.class, () -> userService.existsByEmail(null));
        assertThrows(IllegalArgumentException.class, () -> userService.existsByEmail("  "));
        verify(userRepository, never()).existsByEmail(any());
    }

    @Test
    void existsByUsername_success() {
        String username = "testuser";
        when(userRepository.existsByUsername(username)).thenReturn(true);

        boolean result = userService.existsByUsername(username);

        assertTrue(result);
        verify(userRepository).existsByUsername(username);
    }

    @Test
    void existsByUsername_invalid() {
        assertThrows(IllegalArgumentException.class, () -> userService.existsByUsername(null));
        assertThrows(IllegalArgumentException.class, () -> userService.existsByUsername("  "));
        verify(userRepository, never()).existsByUsername(any());
    }
}
