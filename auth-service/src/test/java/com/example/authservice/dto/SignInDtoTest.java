package com.example.authservice.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.assertj.core.api.AssertionsForClassTypes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
public class SignInDtoTest {
    @Autowired
    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    private JacksonTester<SignInDto> json;

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Тест Lombok: Builder та Геттери")
    void testBuilderAndGetters() {
        SignInDto dto = SignInDto.builder()
                .username("user123")
                .password("password123")
                .build();

        assertThat("user123").isEqualTo(dto.getUsername());
        assertThat("password123").isEqualTo(dto.getPassword());
    }

    @Test
    @DisplayName("Тест Lombok: Equals та HashCode")
    void testEqualsAndHashCode() {
        SignInDto dto1 = new SignInDto("user123", "password123");
        SignInDto dto2 = new SignInDto("user123", "password123");

        assertThat(dto1).isEqualTo(dto2);
        assertThat(dto1.hashCode()).isEqualTo(dto2.hashCode());
    }

    @Test
    @DisplayName("Тест JSON: Серіалізація")
    void testSerialization() throws Exception {
        SignInDto dto = SignInDto.builder()
                .username("user123")
                .password("password123")
                .build();

        var result = json.write(dto);

        assertThat(result).hasJsonPathStringValue("@.username");
        assertThat(result).extractingJsonPathStringValue("@.username").isEqualTo("user123");

        assertThat(result).hasJsonPathStringValue("@.password");
        assertThat(result).extractingJsonPathStringValue("@.password").isEqualTo("password123");
    }

    @Test
    @DisplayName("Тест Валідації: Помилка при порожніх полях")
    void whenFieldsAreBlank_thenValidationFails() {
        SignInDto dto = SignInDto.builder()
                .username("")
                .password("")
                .build();

        Set<ConstraintViolation<SignInDto>> violations = validator.validate(dto);

        AssertionsForClassTypes.assertThat(violations.size()).isGreaterThanOrEqualTo(2);
    }

}
