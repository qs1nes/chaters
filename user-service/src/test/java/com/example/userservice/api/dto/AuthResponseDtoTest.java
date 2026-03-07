package com.example.userservice.api.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

import java.util.Set;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;


public class AuthResponseDtoTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void authResponseDto_success() {
        AuthResponseDto dto = AuthResponseDto.builder()
                .token("token")
                .username("username")
                .email("email")
                .build();

        assertThat(dto.getToken()).isEqualTo("token");
        assertThat(dto.getUsername()).isEqualTo("username");
        assertThat(dto.getEmail()).isEqualTo("email");
    }

    @Test
    void authResponseDto_hashAndEquals() {
        AuthResponseDto dto1 = AuthResponseDto.builder().token("tq1").username("u1").email("e1").build();
        AuthResponseDto dto2 = AuthResponseDto.builder().token("tq1").username("u1").email("e1").build();

        assertThat(dto1).isEqualTo(dto2);
        assertThat(dto1.hashCode()).isEqualTo(dto2.hashCode());
    }

    @Test
    void authResponseDto_validationFail_Email() {
        AuthResponseDto dto = AuthResponseDto.builder().token("tq1").username("u1").email("e1").build();

        Set<ConstraintViolation<AuthResponseDto>> violations = validator.validate(dto);

        assertThat(violations).isNotEmpty();
        assertThat(violations.iterator().next().getMessage()).isEqualTo("Email should be valid");
    }

    @Test
    void authResponseDto_validationFails() {
        AuthResponseDto dto = AuthResponseDto.builder().token("").username("").email("").build();

        Set<ConstraintViolation<AuthResponseDto>> violations = validator.validate(dto);

        assertThat(violations).isNotEmpty();
        assertThat(violations.size()).isGreaterThanOrEqualTo(2);

    }

}
