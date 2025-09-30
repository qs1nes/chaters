package com.example.userservice.repository;

import com.example.userservice.store.entity.UserEntity;
import com.example.userservice.store.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("findByUsername returns the user if it exists")
    void findByUsername_ShouldReturnUser() {
        UserEntity user = new UserEntity();
        user.setUsername("username");
        user.setEmail("email");
        user.setPasswordHash("password");
        userRepository.save(user);

        Optional<UserEntity> userEntity = userRepository.findByUsername(user.getUsername());

        assertThat(userEntity).isPresent();
        assertThat(userEntity.get().getEmail()).isEqualTo(user.getEmail());
    }

    @Test
    @DisplayName("existsByEmail returns the true if it exists")
    void existsByEmail_ShouldReturnTrue() {
        UserEntity user = new UserEntity();
        user.setUsername("username");
        user.setEmail("email");
        user.setPasswordHash("password");
        userRepository.save(user);

        boolean existsByEmail = userRepository.existsByEmail(user.getEmail());

        assertThat(existsByEmail).isTrue();

    }

    @Test
    @DisplayName("existsById returns the true if it exists")
    void  existsById_ShouldReturnTrue() {
        UserEntity user = new UserEntity();
        user.setUsername("username");
        user.setEmail("email");
        user.setPasswordHash("password");
        userRepository.save(user);

        boolean existsById = userRepository.existsById(user.getId());
        assertThat(existsById).isTrue();
    }

    @Test
    @DisplayName("existsByUsername returns the true if it exists")
    void existsByUsername_ShouldReturnTrue() {
        UserEntity user = new UserEntity();
        user.setUsername("username");
        user.setEmail("email");
        user.setPasswordHash("password");
        userRepository.save(user);

        boolean existsByUsername = userRepository.existsByUsername(user.getUsername());
        assertThat(existsByUsername).isTrue();
    }
}
