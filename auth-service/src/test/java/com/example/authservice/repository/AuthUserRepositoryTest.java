package com.example.authservice.repository;


import com.example.authservice.store.entity.AuthUserEntity;
import com.example.authservice.store.repository.AuthUserRepository;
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
        "spring.datasource.url=jdbc:h2:mem:testdb_user;DB_CLOSE_DELAY=-1;MODE=MySQL"
})
public class AuthUserRepositoryTest {

    @Autowired
    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    private AuthUserRepository authUserRepository;

    @Test
    void testSaveAndFindByUsername() {

        String username = "artem";
        AuthUserEntity user = new AuthUserEntity();
        user.setUsername(username);
        user.setEmail("artem@gmail.com");
        user.setPassword("123456");

        authUserRepository.saveAndFlush(user);
        Optional<AuthUserEntity> found = authUserRepository.findByUsername(username);

        assertThat(found).isPresent();
        assertThat(found.get().getUsername()).isEqualTo(username);
        assertThat(found.get().getEmail()).isEqualTo("artem@gmail.com");
    }

    @Test
    void shouldReturnEmptyOptionalForUsername() {
        Optional<AuthUserEntity> found = authUserRepository.findByUsername("artem");
        assertThat(found).isNotPresent();

    }

    @Test
    void testSaveAndFindByEmail() {
        String email = "artem@gmail.com";
        AuthUserEntity user = new AuthUserEntity();
        user.setUsername("artem");
        user.setEmail(email);
        user.setPassword("123456");

        authUserRepository.saveAndFlush(user);

        Optional<AuthUserEntity> found = authUserRepository.findByEmail(email);

        assertThat(found).isPresent();
        assertThat(found.get().getUsername()).isEqualTo(user.getUsername());
    }

    @Test
    void shouldReturnEmptyOptionalForEmail() {
        Optional<AuthUserEntity> found = authUserRepository.findByEmail("artem@gmail.com");
        assertThat(found).isEmpty();
    }

    @Test
    void shouldFailAtDatabaseLevelWhenEmailIsDuplicate(){
        AuthUserEntity user1 = new AuthUserEntity();
        user1.setUsername("artem");
        user1.setEmail("artem@gmail.com");
        user1.setPassword("123456");
        authUserRepository.saveAndFlush(user1);

        AuthUserEntity user2 = new AuthUserEntity();
        user2.setUsername("artem");
        user2.setEmail("artem2@gmail.com");
        user2.setPassword("123456");


        assertThrows(org.springframework.dao.DataIntegrityViolationException.class, () -> {
            authUserRepository.saveAndFlush(user2);
        });

    }

    @Test
    void shouldReturnTrueIfUserExists() {
        AuthUserEntity user = new AuthUserEntity();
        user.setUsername("artem");
        user.setEmail("artem@gmail.com");
        user.setPassword("123456");
        authUserRepository.saveAndFlush(user);

        boolean exists = authUserRepository.existsByUsername("artem");

        assertThat(exists).isTrue();
    }

    @Test
    void shouldReturnFalseIfUserDoesNotExist() {
        boolean exists = authUserRepository.existsByUsername("ivan");

        assertThat(exists).isFalse();
    }

    @Test
    void shouldReturnTrueIfUserExistsByEmail() {
        AuthUserEntity user = new AuthUserEntity();
        user.setUsername("artem");
        user.setEmail("artem@gmail.com");
        user.setPassword("123456");
        authUserRepository.saveAndFlush(user);

        boolean exists = authUserRepository.existsByEmail("artem@gmail.com");

        assertThat(exists).isTrue();
    }

    @Test
    void shouldReturnFalseIfEmailDoesNotExist() {
        boolean exists = authUserRepository.existsByEmail("artem@gmail.com");

        assertThat(exists).isFalse();
    }

    @Test
    void shouldFailWhenUserIsNull(){
        AuthUserEntity user = AuthUserEntity.builder()
                .email("artem@gmail.com")
                .password("123456")
                .build();

        assertThrows(jakarta.validation.ConstraintViolationException.class, () -> {
            authUserRepository.saveAndFlush(user);
        });
    }

    @Test
    void shouldFailWhenUserIsEmpty(){
        AuthUserEntity user = AuthUserEntity.builder()
                .username("")
                .email("artem@gmail.com")
                .password("123456")
                .build();

        assertThrows(jakarta.validation.ConstraintViolationException.class, () -> {
            authUserRepository.saveAndFlush(user);
        });
    }

    @Test
    void shouldFailWhenPasswordIsNull(){
        AuthUserEntity user = AuthUserEntity.builder()
                .username("artem")
                .email("artem@gmail.com")
                .build();

        assertThrows(jakarta.validation.ConstraintViolationException.class, () -> {
            authUserRepository.saveAndFlush(user);
        });
    }

    @Test
    void shouldFailWhenPasswordIsEmpty(){
        AuthUserEntity user = AuthUserEntity.builder()
                .username("artem")
                .email("artem@gmail.com")
                .password("")
                .build();

        assertThrows(jakarta.validation.ConstraintViolationException.class, () -> {
            authUserRepository.saveAndFlush(user);
        });
    }

    @Test
    void shouldFailWhenEmailIsNull(){
        AuthUserEntity user = AuthUserEntity.builder()
                .username("artem")
                .password("123456")
                .build();

        assertThrows(jakarta.validation.ConstraintViolationException.class, () -> {
            authUserRepository.saveAndFlush(user);
        });
    }

    @Test
    void shouldFailWhenEmailIsEmpty(){
        AuthUserEntity user = AuthUserEntity.builder()
                .username("artem")
                .email("")
                .password("123456")
                .build();

        assertThrows(jakarta.validation.ConstraintViolationException.class, () -> {
            authUserRepository.saveAndFlush(user);
        });
    }

    @Test
    void shouldFailWhenEmailFormatIsInvalid() {
        AuthUserEntity user = AuthUserEntity.builder()
                .username("artem")
                .email("invalid-email")
                .password("123456")
                .build();

        assertThrows(jakarta.validation.ConstraintViolationException.class, () -> {
            authUserRepository.saveAndFlush(user);
        });
    }
}
