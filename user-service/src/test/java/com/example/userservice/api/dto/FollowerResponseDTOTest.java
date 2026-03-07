package com.example.userservice.api.dto;


import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.ConstraintViolation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import java.util.Set;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

public class FollowerResponseDTOTest {

    Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    public void FollowerResponseDTOTest_success() {
        FollowerResponseDTO dto = FollowerResponseDTO.builder().id(1L).username("test").avatarUrl("jgogo").build();

        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getUsername()).isEqualTo("test");
        assertThat(dto.getAvatarUrl()).isEqualTo("jgogo");
    }

    @Test
    public void FollowerResponseDTOTest_hashAndEquals() {
        FollowerResponseDTO dto1 = FollowerResponseDTO.builder().id(1L).username("test").avatarUrl("jgogo").build();
        FollowerResponseDTO dto2 = FollowerResponseDTO.builder().id(1L).username("test").avatarUrl("jgogo").build();

        assertThat(dto1).isEqualTo(dto2);
        assertThat(dto1.hashCode()).isEqualTo(dto2.hashCode());
    }

    @Test
    public void FollowerResponseDTOTest_validFail() {
        FollowerResponseDTO dto = FollowerResponseDTO.builder().id(1L).username("").avatarUrl("jgogo").build();

        Set<ConstraintViolation<FollowerResponseDTO>> violations = validator.validate(dto);

        assertThat(violations).isNotEmpty();
        assertThat(violations).hasSize(1);
    }
}
