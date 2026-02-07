package com.example.userservice.api.factories;

import com.example.userservice.api.dto.UserResponseDTO;
import com.example.userservice.store.entity.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class UserResponseFactory {

    public UserResponseDTO toUserResponseDTO(UserEntity userEntity) {
        if(userEntity == null)
            return null;

        return UserResponseDTO.builder()
                .id(userEntity.getId())
                .username(userEntity.getUsername())
                .email(userEntity.getEmail())
                .avatarUrl(userEntity.getAvatarUrl())
                .createdAt(userEntity.getCreatedAt())
                .build();
    }

    public UserEntity toUserEntity(UserResponseDTO userResponseDTO) {
        if(userResponseDTO == null)
            return null;

        return UserEntity.builder()
                .id(userResponseDTO.getId())
                .username(userResponseDTO.getUsername())
                .email(userResponseDTO.getEmail())
                .avatarUrl(userResponseDTO.getAvatarUrl())
                .createdAt(userResponseDTO.getCreatedAt())
                .build();
    }
}
