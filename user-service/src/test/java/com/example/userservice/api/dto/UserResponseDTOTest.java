package com.example.userservice.api.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;


public class UserResponseDTOTest {

    Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void UserResponseDTOTest_success() {
        UserResponseDTO dto = UserResponseDTO.builder().id(1L).username("test").email("test@gmail.com").avatarUrl("jgogo").build();

        assertThat(dto.getId()).isEqualTo(1);
        assertThat(dto.getUsername()).isEqualTo("test");
        assertThat(dto.getEmail()).isEqualTo("test@gmail.com");
        assertThat(dto.getAvatarUrl()).isEqualTo("jgogo");
    }

    @Test
    void UserResponseDTOTest_hashAndEquals() {
        UserResponseDTO dto1 = UserResponseDTO.builder().id(1L).username("test").email("test@gmail.com").avatarUrl("jgogo").build();
        UserResponseDTO dto2 = UserResponseDTO.builder().id(1L).username("test").email("test@gmail.com").avatarUrl("jgogo").build();

        assertThat(dto1).isEqualTo(dto2);
        assertThat(dto1.hashCode()).isEqualTo(dto2.hashCode());
    }

    @Test
    void UserResponseDTOTest_validationFail_Email() {
        UserResponseDTO dto = UserResponseDTO.builder().id(1L).username("test").email("test").avatarUrl("jgogo").build();

        Set<ConstraintViolation<UserResponseDTO>> violations = validator.validate(dto);

        assertThat(violations).hasSize(1);
    }

    @Test
    void UserResponseDTOTest_validationFail() {
        UserResponseDTO dto = UserResponseDTO.builder().id(1L).username("").email("").avatarUrl("jgogo").build();

        Set<ConstraintViolation<UserResponseDTO>> violations = validator.validate(dto);

        assertThat(violations).hasSize(1);
    }
}
