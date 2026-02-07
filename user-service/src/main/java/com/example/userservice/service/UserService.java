package com.example.userservice.service;

import com.example.userservice.api.dto.AuthResponseDto;
import com.example.userservice.store.entity.UserEntity;
import com.example.userservice.store.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserService {

    UserRepository userRepository;


    public boolean saveDataFromAuthService(AuthResponseDto dto){
        if(userRepository.existsByUsername(dto.getUsername()) || userRepository.existsByEmail(dto.getEmail())){
            return false;
        }

        UserEntity user = UserEntity.builder()
                .username(dto.getUsername())
                .email(dto.getEmail())
                .build();

        userRepository.save(user);
        return true;
    }




    public Optional<UserEntity> findByUserName(String userName) {
        if (userName == null || userName.trim().isEmpty()) {
            log.info("Username is null or empty");
            throw new IllegalArgumentException("Username is null or empty");
        }

        UserEntity user = userRepository.findByUsername(userName)
                .orElseThrow(() -> {
                    log.info("Username not found in findByUserName");
                    return new UsernameNotFoundException("Username not found");
                });

        log.info("Finding user by username: {}", userName);
        return Optional.of(user);
    }



    public Optional<UserEntity> findByUserId(Long id){
        if (id == null || id <= 0) {
            log.info("Id is null or empty in findByUserId");
            throw new IllegalArgumentException("User ID cannot be null or less than 1");
        }

        UserEntity user = userRepository.findById(id)
                        .orElseThrow(() -> {
                            log.info("User not found in findByUserId");
                            return new UsernameNotFoundException("User not found");
                        });
        log.info("Finding user by id: {}", id);
        return Optional.of(user);
    }

    public void deleteUser(Long id) {
        if (id == null || id <= 0) {
            log.info("Id is null or empty in deleteUser");
            throw new IllegalArgumentException("User ID cannot be null or less than 1");
        }
        if (!userRepository.existsById(id)) {
            log.info("User not found");
            throw new IllegalArgumentException("User with id " + id + " not found");
        }
        userRepository.deleteById(id);
        log.info("deleteUser: user with id={} successfully deleted", id);
        log.debug("deleteUser END");
    }

    public boolean existsByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            log.info("Email is null or empty in existsByEmail");
            throw new IllegalArgumentException("Email cannot be null or empty");
        }
        boolean exists = userRepository.existsByEmail(email);
        log.info("existsByEmail: email={} exists={}", email, exists);
        log.debug("existsByEmail END");
        return exists;
    }


    public boolean existsByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            log.info("Username is null or empty in existsByUsername");
            throw new IllegalArgumentException("Username cannot be null or empty");
        }
        log.info("Checking if user exists by username: {}", username);
        boolean exists = userRepository.existsByUsername(username);
        log.info("existsByUsername: username={} exists={}", username, exists);
        log.debug("existsByUsername END");
        return exists;
    }
}
