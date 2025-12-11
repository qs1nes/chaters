package com.example.authservice.service;

import com.example.authservice.store.entity.AuthUserEntity;
import com.example.authservice.store.repository.AuthRoleRepository;
import com.example.authservice.store.repository.AuthUserRepository;
import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminService {
    private final AuthUserRepository authUserRepository;
    private final AuthRoleRepository authRoleRepository;

    @Transactional
    public void addRoleToUser(Long userId, String roleName){
        var user = authUserRepository.findById(userId)
                .orElseThrow(() ->new EntityNotFoundException("User not found"));

        var role = authRoleRepository.findByRole(roleName)
                .orElseThrow(() ->new EntityNotFoundException("Role not found"));

        user.getRoles().add(role);
        authUserRepository.save(user);
    }

}
