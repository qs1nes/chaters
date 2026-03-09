package com.example.userservice.util;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class JwtUserUtilTest {

    private JwtUserUtil jwtUserUtil;

    private final String SECRET = "mySecretKeyForTestingPurposesOnlyMustBeLongEnough";
    private final long EXPIRATION = 3600000;

    @BeforeEach
    public void setUp() {
        jwtUserUtil = new JwtUserUtil();

        ReflectionTestUtils.setField(jwtUserUtil, "secretKey", SECRET);
        ReflectionTestUtils.setField(jwtUserUtil, "expirationTime", EXPIRATION);
    }

    private String createTestToken(String subject, List<String> roles, Date expirationDate) {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes());
        return Jwts.builder()
                .setClaims(Map.of("roles", roles))
                .setSubject(subject)
                .setIssuedAt(new Date())
                .setExpiration(expirationDate)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    @Test
    void isValidToken_ShouldReturnTrue() {
        String expectedUser = "artem";

        String token = createTestToken(expectedUser, List.of("USER"), new Date(System.currentTimeMillis() + 10000));

        String actualUser = jwtUserUtil.extractUsername(token);

        assertEquals(expectedUser, actualUser);
    }

    @Test
    void isValidToken_ShouldReturnWrongUsername() {
        String expectedUser = "artem";

        String token = createTestToken(expectedUser, List.of("USER"), new Date(System.currentTimeMillis() + 10000));

        assertFalse(jwtUserUtil.isTokenValid(token, "wrong_user"));
    }

    @Test
    void extractUsername_tamperedToken_throwsException() {
        String wrongSecret = "anotherTotallyDifferentSecretKeyForTesting123456";
        SecretKey wrongKey = Keys.hmacShaKeyFor(wrongSecret.getBytes());

        String tokenWithWrongSignature = Jwts.builder()
                .setSubject("artem")
                .signWith(wrongKey, SignatureAlgorithm.HS256)
                .compact();

        assertThrows(io.jsonwebtoken.security.SignatureException.class, () -> {
            jwtUserUtil.extractUsername(tokenWithWrongSignature);
        });
    }

    @Test
    void isTokenValid_expiredToken_throwsException(){
        Date pastDate = new Date(System.currentTimeMillis() - 3600000);

        String expiredToken = createTestToken("artem", List.of("USER"), pastDate);

        assertThrows(io.jsonwebtoken.ExpiredJwtException.class, () -> {
            jwtUserUtil.isTokenValid(expiredToken, "artem");
        });
    }

    @Test
    void extractRoles_emptyRoles_returnsEmptyList(){
        String token = createTestToken("artem", List.of(), new Date(System.currentTimeMillis() + 10000));

        List<String> roles = jwtUserUtil.extractRoles(token);

        assertTrue(roles.isEmpty());
        assertNotNull(jwtUserUtil.extractRoles(token));
    }
}
