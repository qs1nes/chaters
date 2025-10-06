package com.example.userservice.api.factories;

import com.example.userservice.api.dto.FollowerResponseDTO;
import com.example.userservice.api.dto.UserResponseDTO;
import com.example.userservice.store.entity.FollowersEntity;
import com.example.userservice.store.entity.UserEntity;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class FollowerResponseFactoryTest {
    private final FollowerResponseFactory factory = new FollowerResponseFactory();

    @Test
    void toFollowerDTO_shouldReturnNull_whenEntityIsNull(){
        FollowerResponseDTO dto = factory.toFollowerDto(null);

        assertThat(dto).isNull();
    }

    @Test
    void toFollowerDTO_shouldMapFieldsCorrectly() {
        UserEntity follower = UserEntity.builder()
                .id(10L)
                .username("john_doe")
                .avatarUrl("http://example.com/avatar.jpg")
                .build();

        UserEntity user = UserEntity.builder()
                .id(5L)
                .username("main_user")
                .build();

        FollowersEntity followersEntity = FollowersEntity.builder()
                .id(100L)
                .user(user)
                .follower(follower)
                .build();

        FollowerResponseDTO dto = factory.toFollowerDto(followersEntity);

        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(10L);
        assertThat(dto.getUsername()).isEqualTo("john_doe");
        assertThat(dto.getAvatarUrl()).isEqualTo("http://example.com/avatar.jpg");
    }

    @Test
    void toFollowerEntity_shouldReturnNull_whenUserOrFollowerIsNull() {
        assertThat(factory.toFollowerEntity(null, null)).isNull();

        UserEntity follower = UserEntity.builder()
                .id(2L)
                .username("follower_user")
                .build();
        assertThat(factory.toFollowerEntity(null, follower)).isNull();

        UserEntity user = UserEntity.builder()
                .id(1L)
                .username("main_user")
                .build();
        assertThat(factory.toFollowerEntity(user, null)).isNull();
    }

    @Test
    void toFollowerEntity_shouldMapFieldsCorrectly() {
        UserEntity user = UserEntity.builder()
                .id(1L)
                .username("main_user")
                .build();

        UserEntity follower = UserEntity.builder()
                .id(2L)
                .username("follower_user")
                .build();

        FollowersEntity entity = factory.toFollowerEntity(user, follower);

        assertThat(entity).isNotNull();
        assertThat(entity.getUser()).isEqualTo(user);
        assertThat(entity.getFollower()).isEqualTo(follower);
        assertThat(entity.getId()).isNull();
    }


}
