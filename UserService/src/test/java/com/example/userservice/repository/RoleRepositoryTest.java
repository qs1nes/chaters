package com.example.userservice.repository;

import com.example.userservice.store.entity.Role;
import com.example.userservice.store.repository.RoleRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class RoleRepositoryTest {
    @Autowired
    private RoleRepository roleRepository;

    @Test
    @DisplayName("findByName returns the role name if it exists")
    void findByName_ShouldReturnRoleName() {
        Role role = new Role();
        role.setName("ROLE_1");
        roleRepository.save(role);

         roleRepository.findByName(role.getName())
                .ifPresent(System.out::println);

    }
}
