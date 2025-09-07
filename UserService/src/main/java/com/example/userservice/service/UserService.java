package com.example.userservice.service;

import com.example.userservice.api.dto.UserRequestDTO;
import com.example.userservice.api.dto.UserResponseDTO;
import com.example.userservice.api.factories.UserRequestFactory;
import com.example.userservice.api.factories.UserResponseFactory;
import com.example.userservice.store.entity.UserEntity;
import com.example.userservice.store.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserService {
    UserRepository userRepository;
    UserRequestFactory userRequestFactory;
    UserResponseFactory userResponseFactory;


    public Optional<UserEntity> findByUserName(String userName){
        log.info("Method to finding user by userName");
        if(userName == null || userName.trim().isEmpty()){
            log.error("Username is null or empty");
            throw new IllegalArgumentException("Username cannot be null or empty");
        }
        log.info("Finding user by userName {}", userName);
        return userRepository.findByUsername(userName);
    }

    public Optional<UserEntity> findByUserId(Long id){
        log.info("Method to finding user by userId");
        if (id == null) {
            log.error("User ID is null");
            throw new IllegalArgumentException("User ID cannot be null");
        }
        return userRepository.findById(id);
    }


    public void deleteUser(Long id){
        log.info("Method to deleting user by userId ");
        if (!userRepository.existsById(id)) {
            log.error("User with id {} does not exist", id);
            throw new IllegalArgumentException("User not found");
        }
        if (id == null || id <= 0) {
            log.error("User id is null or invalid: {}", id);
            throw new IllegalArgumentException("User id cannot be null or empty");
        }
        log.info("Deleting user by userId {}", id);
        userRepository.deleteById(id);
    }

    public boolean existsByEmail(String email) {
        log.info("Checking if user with email {}", email);
        if (email == null || email.trim().isEmpty()) {
            log.error("Email is null or empty");
            throw new IllegalArgumentException("Email cannot be null or empty");
        }

        return userRepository.existsByEmail(email);
    }

    public boolean existsByUsername(String username) {
        log.info("Checking if user with username {}", username);

        if (username == null || username.trim().isEmpty()) {
            log.error("Username is null or empty");
            throw new IllegalArgumentException("Username cannot be null or empty");
        }

        return userRepository.existsByUsername(username);
    }



    //    public UserResponseDTO createUser(UserRequestDTO userRequestDTO){
//        if(userRepository.findByUsername(userRequestDTO.getUsername()).isPresent()){
//            throw new IllegalArgumentException("Username already exists");
//        }
//
//        UserEntity userEntity = userRequestFactory.toUserEntity(userRequestDTO);
//
//        userEntity = userRepository.save(userEntity);
//
//        return userResponseFactory.toUserResponseDTO(userEntity);
//    }

//    public UserResponseDTO updateUser(Long id, UserRequestDTO userRequestDTO) {
//        UserEntity userEntity = userRepository.findById(id)
//                .orElseThrow(() -> new IllegalArgumentException("User not found"));
//
//        if (userRequestDTO.getUsername() != null) {
//            userEntity.setUsername(userRequestDTO.getUsername());
//        }
//        if (userRequestDTO.getEmail() != null) {
//            userEntity.setEmail(userRequestDTO.getEmail());
//        }
//        if (userRequestDTO.getAvatarUrl() != null) {
//            userEntity.setAvatarUrl(userRequestDTO.getAvatarUrl());
//        }
//
//        userEntity = userRepository.save(userEntity);
//
//        return userResponseFactory.toUserResponseDTO(userEntity);
//    }
}
