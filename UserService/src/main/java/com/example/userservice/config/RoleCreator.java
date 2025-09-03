package com.example.userservice.config;

import com.example.userservice.store.entity.Role;
import com.example.userservice.store.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RoleCreator implements CommandLineRunner {

    private final RoleRepository roleRepository;

    @Override
    public void run(String... args) throws Exception {
        if (!roleRepository.findByName("USER").isPresent()) {
            log.error("User not found");
            roleRepository.save(new Role(null, "USER"));
            log.info("User created");
        }

        if (!roleRepository.findByName("ADMIN").isPresent()) {
            log.error("Admin not found");
            roleRepository.save(new Role(null, "ADMIN"));
            log.info("Admin created");
        }
    }
}
