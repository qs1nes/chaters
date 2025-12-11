package com.example.authservice.config;

import com.example.authservice.store.entity.AuthRole;
import com.example.authservice.store.entity.AuthUserEntity;
import com.example.authservice.store.repository.AuthRoleRepository;
import com.example.authservice.store.repository.AuthUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class Administration implements CommandLineRunner {

    private final AuthUserRepository userRepository;
    private final AuthRoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        AuthRole adminRole = roleRepository.findByRole("ROLE_ADMIN")
                .orElseGet(() -> roleRepository.save(
                        new AuthRole(null, "ROLE_ADMIN", "Administrator role")
                ));

        AuthRole userRole = roleRepository.findByRole("ROLE_USER")
                .orElseGet(() -> roleRepository.save(
                        new AuthRole(null, "ROLE_USER", "Standard user role")
                ));

        if (!userRepository.existsByUsername("admin")) {
            AuthUserEntity admin = AuthUserEntity.builder()
                    .username("admin")
                    .email("admin@example.com")
                    .password(passwordEncoder.encode("Admin123"))
                    .roles(Set.of(adminRole))
                    .build();

            userRepository.save(admin);
            System.out.println("Default admin user created: admin@example.com / Admin123");
        } else {
            System.out.println("ℹAdmin user already exists, skipping creation.");
        }
    }
}
