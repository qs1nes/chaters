package com.example.userservice.util;

import com.example.userservice.store.entity.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();

        ReflectionTestUtils.setField(jwtUtil, "secretKey",
                "12345678901234567890123456789012");
        ReflectionTestUtils.setField(jwtUtil, "expirationTime", 1000 * 60 * 10L);
    }

    @Test
    void generateToken_shouldContainUsernameAndRoles() {
        Set<Role> roles = new HashSet<>();
        roles.add(new Role(1L, "USER"));

        String token = jwtUtil.generateToken("testUser", roles);

        assertNotNull(token);
        assertEquals("testUser", jwtUtil.extractUsername(token));
        List<String> extractedRoles = jwtUtil.extractRoles(token);
        assertTrue(extractedRoles.contains("USER"));
    }

    @Test
    void isTokenValid_shouldReturnTrueForValidToken() {
        Set<Role> roles = new HashSet<>();
        roles.add(new Role(1L, "ADMIN"));

        String token = jwtUtil.generateToken("adminUser", roles);

        assertTrue(jwtUtil.isTokenValid(token, "adminUser"));
    }

    @Test
    void isTokenValid_shouldReturnFalseForDifferentUser() {
        Set<Role> roles = new HashSet<>();
        roles.add(new Role(1L, "ADMIN"));

        String token = jwtUtil.generateToken("adminUser", roles);

        assertFalse(jwtUtil.isTokenValid(token, "otherUser"));
    }

    @Test
    void extractClaim_shouldReturnExpectedValue() {
        Set<Role> roles = new HashSet<>();
        roles.add(new Role(1L, "TEST"));

        String token = jwtUtil.generateToken("user123", roles);
        String username = jwtUtil.extractClaim(token, claims -> claims.getSubject());

        assertEquals("user123", username);
    }

    @Test
    void extractRoles_shouldReturnListOfRoles() {
        Set<Role> roles = new HashSet<>();
        roles.add(new Role(1L, "USER"));
        roles.add(new Role(2L, "MODERATOR"));

        String token = jwtUtil.generateToken("multiRoleUser", roles);
        List<String> extractedRoles = jwtUtil.extractRoles(token);

        assertEquals(2, extractedRoles.size());
        assertTrue(extractedRoles.contains("USER"));
        assertTrue(extractedRoles.contains("MODERATOR"));
    }
}
