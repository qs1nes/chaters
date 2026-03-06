package com.example.userservice.service;

import com.example.userservice.store.entity.UserEntity;
import com.example.userservice.store.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThat;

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
    public void findByUserName_success() {
       String username = "test";
       UserEntity user = new UserEntity();

       when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));

       Optional<UserEntity> result = userService.findByUserName(username);

       assertThat(result)
               .isPresent()
               .contains(user);

       verify(userRepository, times(1)).findByUsername(username);
       verifyNoMoreInteractions(userRepository);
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

        assertThat(result)
                .isPresent()
                .contains(user);

        verify(userRepository, times(1)).findById(id);
        verifyNoMoreInteractions(userRepository);
    }

    @Test
    void findByUserId_invalid() {
        assertThrows(IllegalArgumentException.class, () -> userService.findByUserId(null));
        assertThrows(IllegalArgumentException.class, () -> userService.findByUserId(0L));
        verify(userRepository, never()).findById(anyLong());
    }

    @Test
    void deleteUser_success() {
        Long id = 1L;

        when(userRepository.existsById(id)).thenReturn(true);

        userService.deleteUser(id);

        verify(userRepository).deleteById(id);
    }

    @Test
    void deleteUser_NotFound() {
        Long id = 1L;
        when(userRepository.existsById(id)).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> userService.deleteUser(id));
        verify(userRepository, never()).deleteById(id);

    }


    @Test
    void deleteUser_invalid() {
        assertThrows(IllegalArgumentException.class, () -> userService.deleteUser(null));
        assertThrows(IllegalArgumentException.class, () -> userService.deleteUser(0L));
        verify(userRepository, never()).deleteById(anyLong());
    }

    @Test
    void existsByEmail_success() {
        String email = "test@gmail.com";

        when(userRepository.existsByEmail(email)).thenReturn(true);

        userService.existsByEmail(email);

        verify(userRepository).existsByEmail(email);
    }

    @Test
    void existsByEmail_notFound() {
        String email = "test@gmail.com";

        when(userRepository.existsByEmail(email)).thenReturn(false);

        boolean exists = userService.existsByEmail(email);

        assertThat(exists).isFalse();
        verify(userRepository, times(1)).existsByEmail(email);
    }

    @Test
    void existsByEmail_ShouldReturnFalse_invalid() {
        assertThrows(IllegalArgumentException.class, () -> userService.existsByEmail(" "));
        assertThrows(IllegalArgumentException.class, () -> userService.existsByEmail(null));
        verify(userRepository, never()).existsByEmail(anyString());
    }

    @Test
    void existsByUsername_success() {
        String username = "test";

        when(userRepository.existsByUsername(username)).thenReturn(true);

        boolean result = userService.existsByUsername(username);

        assertThat(result).isTrue();
        verify(userRepository).existsByUsername(username);
    }

    @Test
    void existsByUsername_notFound() {
        String username = "test";

        when(userRepository.existsByUsername(username)).thenReturn(false);

        boolean exists = userService.existsByUsername(username);

        assertThat(exists).isFalse();
        verify(userRepository, times(1)).existsByUsername(username);
    }

    @Test
    void existsByUsername_ShouldReturnFalse_invalid() {
        assertThrows(IllegalArgumentException.class, () -> userService.existsByUsername(null));
        assertThrows(IllegalArgumentException.class, () -> userService.existsByUsername(""));
        verify(userRepository, never()).existsByUsername(anyString());
    }

}
