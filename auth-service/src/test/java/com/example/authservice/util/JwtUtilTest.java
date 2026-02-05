package com.example.authservice.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class JwtUtilTest {

    private JwtUtil jwtUtil;

    private final String SECRET = "mySecretKeyForTestingPurposesOnlyMustBeLongEnough";
    private final long EXPIRATION = 3600000;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();

        ReflectionTestUtils.setField(jwtUtil, "secretKey", SECRET);
        ReflectionTestUtils.setField(jwtUtil, "expirationTime", EXPIRATION);
    }

    @Test
    void generateToken_success() throws Exception{
        String username = "artem";
        String email = "artem@gmail.com";
        List<String> roles = Arrays.asList("ROLE_USER", "ROLE_ADMIN");

        String token = jwtUtil.generateToken(username, email, roles);

        assertNotNull(token);

        assertEquals(username, jwtUtil.extractUsername(token));

        List<String> extractedRoles = jwtUtil.extractRoles(token);
        assertEquals(2, extractedRoles.size());
        assertTrue(extractedRoles.contains("ROLE_USER"));
        assertTrue(extractedRoles.contains("ROLE_ADMIN"));
        assertEquals(username, jwtUtil.extractUsername(token));
        assertEquals(email, jwtUtil.extractEmail(token));
    }

    @Test
    void isTokenValid_ShouldReturnTrueForValidToken() {
        String username = "artem";
        String token = jwtUtil.generateToken(username, "artem@gmail.com", List.of("ROLE_USER"));

        assertTrue(jwtUtil.isTokenValid(token, username));
    }

    @Test
    void isTokenValid_ShouldReturnFalseForWrongUsername() {
        String username = "artem";
        String token = jwtUtil.generateToken(username, "artem@gmail.com", List.of("ROLE_USER"));

        assertFalse(jwtUtil.isTokenValid(token, "wrong_user"));
    }

    @Test
    void extractUsername_tamperedToken_throwsException() {
        String token = jwtUtil.generateToken("artem", "artem@gmail.com", List.of("ROLE_USER"));

        String tamperedToken = token.substring(0, token.length() - 1) +
                (token.endsWith("a") ? "b" : "a");

        assertThrows(io.jsonwebtoken.security.SignatureException.class, () -> {
            jwtUtil.extractUsername(tamperedToken);
        });
    }

    @Test
    void isTokenValid_expiredToken_throwsException() {
        ReflectionTestUtils.setField(jwtUtil, "expirationTime", -1000L);

        String token = jwtUtil.generateToken("artem", "artem@gmail.com", List.of("ROLE_USER"));

        assertThrows(io.jsonwebtoken.ExpiredJwtException.class, () -> {
            jwtUtil.isTokenValid(token, "artem");
        });
    }

    @Test
    void extractRoles_emptyRoles_returnsEmptyList() {
        String token = jwtUtil.generateToken("artem", "artem@gmail.com", List.of());

        List<String> roles = jwtUtil.extractRoles(token);

        assertNotNull(roles);
        assertTrue(roles.isEmpty());
    }
}
