package com.example.authservice.dto;


import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.assertj.core.api.AssertionsForClassTypes;
import org.assertj.core.api.AssertionsForInterfaceTypes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
public class JwtResponseTest {
    @Autowired
    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    private JacksonTester<JwtResponse> json;

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Тест Lombok: Builder та Геттери")
    void testBuilderAndGetters() {
        JwtResponse dto = JwtResponse.builder()
                .token("test-token")
                .username("user123")
                .email("test@example.com")
                .roles(List.of("ROLE_USER"))
                .build();

        assertThat("test-token").isEqualTo(dto.getToken());
        assertThat("user123").isEqualTo(dto.getUsername());
        assertThat("test@example.com").isEqualTo(dto.getEmail());
    }

    @Test
    @DisplayName("Тест Lombok: Equals та HashCode")
    void testEqualsAndHashCode() {
        JwtResponse dto1 = new JwtResponse("test-token", "user123", "test@example.com", List.of("ROLE_USER"));
        JwtResponse dto2 = new JwtResponse("test-token", "user123", "test@example.com", List.of("ROLE_USER"));

        assertThat(dto1).isEqualTo(dto2);
        assertThat(dto1.hashCode()).isEqualTo(dto2.hashCode());
    }

    @Test
    @DisplayName("Тест JSON: Серіалізація")
    void testSerialization() throws Exception {
        JwtResponse dto = new JwtResponse("test-token", "user123", "test@example.com", List.of("ROLE_USER"));

       var result = json.write(dto);

        assertThat(result).hasJsonPathStringValue("@.token");
        assertThat(result).extractingJsonPathStringValue("@.token").isEqualTo("test-token");
        assertThat(result).hasJsonPathArrayValue("@.roles");
    }

    @Test
    @DisplayName("Тест Валідації: Помилка при некоректному Email")
    void whenEmailIsInvalid_thenValidationFails() {
        JwtResponse dto = JwtResponse.builder()
                .token("test-token")
                .username("user123")
                .email("not-an-email")
                .roles(List.of("ROLE_USER"))
                .build();

        var violations = validator.validate(dto);

        assertThat(violations).isNotEmpty();
        assertThat(violations.iterator().next().getMessage()).isEqualTo("Email should be valid");
    }

    @Test
    @DisplayName("Тест Валідації: Помилка при порожніх полях")
    void whenFieldsAreBlank_thenValidationFails() {
        JwtResponse dto = new JwtResponse("", "", "", List.of(""));

        Set<ConstraintViolation<JwtResponse>> violations = validator.validate(dto);

        AssertionsForClassTypes.assertThat(violations.size()).isGreaterThanOrEqualTo(2);
    }
}
