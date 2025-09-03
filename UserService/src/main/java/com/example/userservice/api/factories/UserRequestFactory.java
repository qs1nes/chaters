package com.example.userservice.api.factories;

import com.example.userservice.api.dto.UserRequestDTO;
import com.example.userservice.store.entity.Role;
import com.example.userservice.store.entity.UserEntity;
import org.springframework.stereotype.Component;


import java.util.HashSet;
import java.util.Set;

@Component
public class UserRequestFactory {

    public UserEntity toUserEntity(UserRequestDTO dto) {
        if (dto == null) return null;

        Set<Role> roles = new HashSet<>();
        if (dto.getRoles() != null) {
            dto.getRoles().forEach(r -> roles.add(new Role(null, r)));
        }

        return UserEntity.builder()
                .username(dto.getUsername())
                .email(dto.getEmail())
                .passwordHash(dto.getPassword())
                .roles(roles)
                .build();
    }

    public UserRequestDTO toUserRequestDTO(UserEntity entity) {
        if (entity == null) return null;

        Set<String> roles = new HashSet<>();
        if (entity.getRoles() != null) {
            entity.getRoles().forEach(r -> roles.add(r.getName()));
        }

        return UserRequestDTO.builder()
                .username(entity.getUsername())
                .email(entity.getEmail())
                .roles(roles)
                .build();
    }

}

