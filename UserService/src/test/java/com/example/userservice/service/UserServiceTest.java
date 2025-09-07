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
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;


    @Test
    void findByUserName_testToFindUserName_success() {
        String username = "robert";
        UserEntity userEntity = new UserEntity();
        userEntity.setUsername(username);

        when(userRepository.findByUsername(username))
                .thenReturn(Optional.of(userEntity));

        Optional<UserEntity> foundUser = userService.findByUserName(username);

        assertTrue(foundUser.isPresent());
        assertEquals("robert", foundUser.get().getUsername());
    }

    @Test
    void testFindByUserName_nullOrEmpty() {
        assertThrows(IllegalArgumentException.class, () -> userService.findByUserName(""));
        assertThrows(IllegalArgumentException.class, () -> userService.findByUserName(null));

        verify(userRepository, never()).findByUsername(any());
    }

    @Test
    void findUserById_testToFindUserById_success() {
        Long id = 1L;
        UserEntity userEntity = new UserEntity();
        userEntity.setId(id);

        when(userRepository.findById(id)).thenReturn(Optional.of(userEntity));

        Optional<UserEntity> result = userService.findByUserId(id);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
    }

    @Test
    void testFindUserById_nullOrEmpty() {
        assertThrows(IllegalArgumentException.class, () -> userService.findByUserId(null));

        verify(userRepository, never()).findById(any());
    }

    @Test
    void deleteUser_testToDeleteUserById_success() {
        when(userRepository.existsById(1L)).thenReturn(true);

        userService.deleteUser(1L);

        verify(userRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteUser_nullOrEmpty() {
        assertThrows(IllegalArgumentException.class, () -> userService.deleteUser(null));
        assertThrows(IllegalArgumentException.class, () -> userService.deleteUser(0L));
        assertThrows(IllegalArgumentException.class, () -> userService.deleteUser(-5L));

        verify(userRepository, never()).deleteById(anyLong());
    }

    @Test
    void existsByEmail_testToExistUserEmail_success() {
        when(userRepository.existsByEmail("test@example.com")).thenReturn(true);

        boolean result = userService.existsByEmail("test@example.com");

        assertTrue(result);
        assertEquals(true, result);
        verify(userRepository, times(1)).existsByEmail("test@example.com");
    }

    @Test
    void existsByEmail_nullOrEmpty() {
        assertThrows(IllegalArgumentException.class, () -> userService.existsByEmail(null));
        assertThrows(IllegalArgumentException.class, () -> userService.existsByEmail(""));

        verify(userRepository, never()).existsByEmail(anyString());
    }

    @Test
    void existsByUsername_testToExistUserUsername_success() {
        when(userRepository.existsByUsername("robert")).thenReturn(true);

        boolean result = userService.existsByUsername("robert");

        assertTrue(result);
        assertEquals(true, result);
        verify(userRepository, times(1)).existsByUsername("robert");
    }

    @Test
    void existsByUsername_nullOrEmpty() {
        assertThrows(IllegalArgumentException.class, () -> userService.existsByUsername(null));
        assertThrows(IllegalArgumentException.class, () -> userService.existsByUsername(""));

        verify(userRepository, never()).existsByUsername(anyString());
    }

}
