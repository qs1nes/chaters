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

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
public class SignUpDtoTest {
    @Autowired
    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    private JacksonTester<SignUpDto> json;

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Тест Lombok: Builder та Геттери")
    void testBuilderAndGetters() {
        SignUpDto dto = SignUpDto.builder().username("artem").password("password123").email("artem@gmail.com").build();

        assertThat("artem").isEqualTo(dto.getUsername());
        assertThat("password123").isEqualTo(dto.getPassword());
        assertThat("artem@gmail.com").isEqualTo(dto.getEmail());
    }

    @Test
    @DisplayName("Тест Lombok: Equals та HashCode")
    void testEqualsAndHashCode() {
        SignUpDto dto1 = SignUpDto.builder().username("artem").password("1234567").email("artem@gmail.com").build();
        SignUpDto dto2 = SignUpDto.builder().username("artem").password("1234567").email("artem@gmail.com").build();

        assertThat(dto1).isEqualTo(dto2);
        assertThat(dto1.hashCode()).isEqualTo(dto2.hashCode());
    }

    @Test
    @DisplayName("Тест JSON: Серіалізація")
    void testSerialization() throws Exception {
        SignUpDto dto = SignUpDto.builder()
                .username("artem")
                .email("artem@gmail.com")
                .password("1234567")
                .build();

        var result = json.write(dto);

        assertThat(result).hasJsonPathStringValue("@.username");
        assertThat(result).extractingJsonPathStringValue("@.username").isEqualTo("artem");

        assertThat(result).hasJsonPathStringValue("@.password");
        assertThat(result).extractingJsonPathStringValue("@.password").isEqualTo("1234567");

        assertThat(result).hasJsonPathStringValue("@.email");
        assertThat(result).extractingJsonPathStringValue("@.email").isEqualTo("artem@gmail.com");
    }

    @Test
    @DisplayName("Тест Валідації: Помилка при некоректному Email")
    void whenEmailIsInvalid_thenValidationFails() {
        SignUpDto dto = SignUpDto.builder()
                .username("artem")
                .email("artemgmail.com")
                .password("1234567")
                .build();

        var violations = validator.validate(dto);

        assertThat(violations).isNotEmpty();
        assertThat(violations.iterator().next().getMessage()).isEqualTo("Email should be valid");
    }

    @Test
    @DisplayName("Тест Валідації: Помилка при порожніх полях")
    void whenFieldsAreBlank_thenValidationFails() {
        SignUpDto dto = SignUpDto.builder()
                .username("")
                .email("")
                .password("")
                .build();

        Set<ConstraintViolation<SignUpDto>> violations = validator.validate(dto);

        AssertionsForClassTypes.assertThat(violations.size()).isGreaterThanOrEqualTo(2);
    }

}
