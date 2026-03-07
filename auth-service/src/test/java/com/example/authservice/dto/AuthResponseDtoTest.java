package com.example.authservice.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;

import java.util.Set;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;


@JsonTest
public class AuthResponseDtoTest {

    @Autowired
    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    private JacksonTester<AuthResponseDto> json;

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Тест Lombok: Builder та Геттери")
    void testBuilderAndGetters() {
        AuthResponseDto dto = AuthResponseDto.builder()
                .token("test-token")
                .username("user123")
                .email("test@example.com")
                .build();

        assertThat(dto.getToken()).isEqualTo("test-token");
        assertThat(dto.getUsername()).isEqualTo("user123");
        assertThat(dto.getEmail()).isEqualTo("test@example.com");
    }

    @Test
    @DisplayName("Тест Lombok: Equals та HashCode")
    void testEqualsAndHashCode() {
        AuthResponseDto dto1 = new AuthResponseDto("t1", "u1", "e@e.com");
        AuthResponseDto dto2 = new AuthResponseDto("t1", "u1", "e@e.com");

        assertThat(dto1).isEqualTo(dto2);
        assertThat(dto1.hashCode()).isEqualTo(dto2.hashCode());
    }

    @Test
    @DisplayName("Тест JSON: Серіалізація в JSON")
    void testSerialization() throws Exception {
        AuthResponseDto dto = new AuthResponseDto("jwt", "admin", "admin@mail.com");

        assertThat(json.write(dto)).hasJsonPathStringValue("@.token", "jwt");
        assertThat(json.write(dto)).hasJsonPathStringValue("@.username", "admin");
        assertThat(json.write(dto)).hasJsonPathStringValue("@.email", "admin@mail.com");
    }

    @Test
    @DisplayName("Тест Валідації: Помилка при некоректному Email")
    void whenEmailIsInvalid_thenValidationFails() {
        AuthResponseDto dto = AuthResponseDto.builder()
                .token("token")
                .username("user")
                .email("not-an-email")
                .build();

        Set<ConstraintViolation<AuthResponseDto>> violations = validator.validate(dto);

        assertThat(violations).isNotEmpty();
        assertThat(violations.iterator().next().getMessage()).isEqualTo("Email should be valid");
    }

    @Test
    @DisplayName("Тест Валідації: Помилка при порожніх полях")
    void whenFieldsAreBlank_thenValidationFails() {
        AuthResponseDto dto = new AuthResponseDto("", "", "");

        Set<ConstraintViolation<AuthResponseDto>> violations = validator.validate(dto);

        assertThat(violations.size()).isGreaterThanOrEqualTo(1);
    }
}
