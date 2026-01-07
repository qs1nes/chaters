package com.example.authservice.repository;

import com.example.authservice.store.entity.AuthRole;
import com.example.authservice.store.repository.AuthRoleRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@TestPropertySource(properties = {
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.datasource.url=jdbc:h2:mem:testdb_role;DB_CLOSE_DELAY=-1;MODE=MySQL"
})
class AuthRoleRepositoryTest {

    @Autowired
    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    private AuthRoleRepository authRoleRepository;

    @Test
    void testSaveAndFindRole() {
        AuthRole role = new AuthRole();
        role.setRole("ROLE_USER");
        role.setDescription("Standard user role");

        authRoleRepository.save(role);

        Optional<AuthRole> found = authRoleRepository.findByRole("ROLE_USER");

        assertThat(found).isPresent();
        assertThat(found.get().getRole()).isEqualTo("ROLE_USER");
    }

    @Test
    void shouldReturnEmptyWhenRoleDoesNotExist() {
        Optional<AuthRole> found = authRoleRepository.findByRole("NON_EXISTENT");

        assertThat(found).isEmpty();
    }

    @Test
    void shouldThrowExceptionWhenSavingDuplicateRole() {
        AuthRole role1 = new AuthRole();
        role1.setRole("ROLE_ADMIN");
        role1.setDescription("First admin");
        authRoleRepository.save(role1);

        AuthRole role2 = new AuthRole();
        role2.setRole("ROLE_ADMIN");
        role2.setDescription("Second admin");

        assertThrows(org.springframework.dao.DataIntegrityViolationException.class, () -> {
            authRoleRepository.saveAndFlush(role2);
        });
    }

    @Test
    void shouldFailWhenRoleIsNull(){
        AuthRole role = AuthRole.builder()
                .description("First admin")
                .build();

        assertThrows(jakarta.validation.ConstraintViolationException.class, () -> {
            authRoleRepository.saveAndFlush(role);
        });
    }

    @Test
    void shouldFailWhenDescriptionIsNull(){
        AuthRole role = AuthRole.builder()
                .role("ROLE_ADMIN")
                .build();

        assertThrows(jakarta.validation.ConstraintViolationException.class, () -> {
            authRoleRepository.saveAndFlush(role);
        });
    }

    @Test
    void shouldFailWhenRoleIsEmpty(){
        AuthRole role = AuthRole.builder()
                .role(" ")
                .description("First admin")
                .build();

        assertThrows(jakarta.validation.ConstraintViolationException.class, () -> {
            authRoleRepository.saveAndFlush(role);
        });
    }

    @Test
    void shouldFailWhenDescriptionIsEmpty(){
        AuthRole role = AuthRole.builder()
                .role("ROLE_ADMIN")
                .description("")
                .build();

        assertThrows(jakarta.validation.ConstraintViolationException.class, () -> {
            authRoleRepository.saveAndFlush(role);
        });
    }

}