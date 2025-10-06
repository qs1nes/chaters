package com.example.userservice.api.factories;

import com.example.userservice.api.dto.UserResponseDTO;
import com.example.userservice.store.entity.UserEntity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class UserResponseFactoryTest {

    private final UserResponseFactory factory = new UserResponseFactory();

    @Test
    void toUserResponseDTO_shouldReturnNull_whenEntityIsNull() {
        UserResponseDTO result = factory.toUserResponseDTO(null);

        assertThat(result).isNull();
    }

    @Test
    void toUserResponseDTO_shouldMapFieldsCorrectly() {
        LocalDateTime createdAt = LocalDateTime.now();
        UserEntity entity = UserEntity.builder()
                .id(10L)
                .username("testUser")
                .email("test@example.com")
                .avatarUrl("avatar.png")
                .passwordHash("secret")
                .createdAt(createdAt)
                .build();

        UserResponseDTO dto = factory.toUserResponseDTO(entity);

        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(entity.getId());
        assertThat(dto.getUsername()).isEqualTo(entity.getUsername());
        assertThat(dto.getEmail()).isEqualTo(entity.getEmail());
        assertThat(dto.getAvatarUrl()).isEqualTo(entity.getAvatarUrl());
        assertThat(dto.getCreatedAt()).isEqualTo(entity.getCreatedAt());
    }

    @Test
    void toUserEntity_shouldReturnNull_whenDtoIsNull() {
        UserEntity result = factory.toUserEntity(null);

        assertThat(result).isNull();
    }

    @Test
    void toUserEntity_shouldMapFieldsCorrectly() {
        LocalDateTime createdAt = LocalDateTime.now();
        UserResponseDTO dto = UserResponseDTO.builder()
                .id(20L)
                .username("dtoUser")
                .email("dto@example.com")
                .avatarUrl("avatar2.png")
                .createdAt(createdAt)
                .build();

        UserEntity entity = factory.toUserEntity(dto);

        assertThat(entity).isNotNull();
        assertThat(entity.getId()).isEqualTo(dto.getId());
        assertThat(entity.getUsername()).isEqualTo(dto.getUsername());
        assertThat(entity.getEmail()).isEqualTo(dto.getEmail());
        assertThat(entity.getAvatarUrl()).isEqualTo(dto.getAvatarUrl());
        assertThat(entity.getCreatedAt()).isEqualTo(dto.getCreatedAt());
    }
}
