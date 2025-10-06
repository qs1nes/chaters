package com.example.userservice.api.factories;

import com.example.userservice.api.dto.UserRequestDTO;
import com.example.userservice.store.entity.Role;
import com.example.userservice.store.entity.UserEntity;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class UserRequestFactoryTest {
    private final UserRequestFactory factory = new UserRequestFactory();

    @Test
    void toUserRequestDTO_shouldReturnNull_whenEntityIsNull() {
        UserRequestDTO result = factory.toUserRequestDTO(null);

        assertThat(result).isNull();
    }

    @Test
    void toUserRequestDTO_shouldMapFieldsCorrectly(){
        Role roleUser = new Role(null, "USER");
        Set<Role> roles = new HashSet<>();
        roles.add(roleUser);

        UserEntity entity = UserEntity.builder()
                .username("Robert")
                .email("robert200@gmail.com")
                .passwordHash("secret")
                .roles(roles)
                .build();

        UserRequestDTO dto = factory.toUserRequestDTO(entity);

        assertThat(dto).isNotNull();
        assertThat(dto.getUsername()).isEqualTo(entity.getUsername());
        assertThat(dto.getEmail()).isEqualTo(entity.getEmail());
        assertThat(dto.getRoles())
                .isNotNull()
                .hasSize(1)
                .containsExactlyInAnyOrder("USER");
    }

    @Test
    void toUserEntity_shouldReturnNull_whenDtoIsNull(){
        UserEntity result = factory.toUserEntity(null);

        assertThat(result).isNull();
    }

    @Test
    void toUserEntity_shouldMapFieldsCorrectly(){
        Set<String> roles = new HashSet<>();
        roles.add("USER");
        roles.add("ADMIN");

        UserRequestDTO dto = UserRequestDTO.builder()
                .username("Artem")
                .email("artem200@gmail.com")
                .password("password")
                .roles(roles)
                .build();

        UserEntity entity = factory.toUserEntity(dto);

        assertThat(entity).isNotNull();
        assertThat(dto.getUsername()).isEqualTo(entity.getUsername());
        assertThat(dto.getEmail()).isEqualTo(entity.getEmail());
        assertThat(dto.getRoles())
                .isNotNull()
                .hasSize(2)
                .containsExactlyInAnyOrder("USER", "ADMIN");

    }
}
