package com.example.userservice;

import com.example.userservice.service.FollowersService;
import com.example.userservice.store.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserServiceApplicationTests {
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private FollowersService followersService;

    @Test
    void exampleTest() {
        // Тести без підняття повного контексту
    }
}

