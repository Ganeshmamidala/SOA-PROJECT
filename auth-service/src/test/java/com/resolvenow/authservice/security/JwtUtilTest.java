package com.resolvenow.authservice.security;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
    }

    @Test
    void generateToken_ShouldCreateValidToken() {
        String token = jwtUtil.generateToken("testuser", "USER");
        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    void generateToken_WithUserId_ShouldIncludeUserIdInToken() {
        String token = jwtUtil.generateToken("testuser", "USER", 42L);
        assertNotNull(token);
        assertEquals("testuser", jwtUtil.extractUsername(token));
        assertEquals("USER", jwtUtil.extractRole(token));
        assertEquals(42L, jwtUtil.extractUserId(token));
    }

    @Test
    void extractUsername_ShouldReturnCorrectUsername() {
        String token = jwtUtil.generateToken("testuser", "USER");
        String username = jwtUtil.extractUsername(token);
        assertEquals("testuser", username);
    }

    @Test
    void extractRole_ShouldReturnCorrectRole() {
        String token = jwtUtil.generateToken("testuser", "USER");
        String role = jwtUtil.extractRole(token);
        assertEquals("USER", role);
    }

    @Test
    void validateToken_ShouldReturnTrueForValidToken() {
        String token = jwtUtil.generateToken("testuser", "USER");
        boolean result = jwtUtil.validateToken(token);
        assertTrue(result);
    }

    @Test
    void validateToken_ShouldReturnFalseForInvalidToken() {
        String invalidToken = "this.is.not.a.valid.jwt";
        boolean result = jwtUtil.validateToken(invalidToken);
        assertFalse(result);
    }

    @Test
    void validateToken_ShouldReturnFalseForExpiredToken() {
        // Create an expired token manually using same key
        String secret = "ResolveNowSuperSecretKeyForJwtAuthentication2026ResolveNow";
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        String expiredToken = Jwts.builder()
                .subject("testuser")
                .claim("role", "USER")
                .issuedAt(new Date(System.currentTimeMillis() - 100000))
                .expiration(new Date(System.currentTimeMillis() - 50000))
                .signWith(key)
                .compact();

        assertFalse(jwtUtil.validateToken(expiredToken));
    }

    @Test
    void validateToken_ShouldReturnFalseForWrongSecret() {
        String differentSecret = "AnotherDifferentSuperSecretKeyForJwtTesting2026";
        SecretKey differentKey = Keys.hmacShaKeyFor(differentSecret.getBytes(StandardCharsets.UTF_8));
        String foreignToken = Jwts.builder()
                .subject("testuser")
                .claim("role", "USER")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(differentKey)
                .compact();

        assertFalse(jwtUtil.validateToken(foreignToken));
    }

    @Test
    void generateToken_ShouldSupportAdminRole() {
        String token = jwtUtil.generateToken("admin", "ADMIN");
        assertNotNull(token);
        assertEquals("admin", jwtUtil.extractUsername(token));
        assertEquals("ADMIN", jwtUtil.extractRole(token));
        assertTrue(jwtUtil.validateToken(token));
    }

    @Test
    void generateToken_ShouldSupportAgentRole() {
        String token = jwtUtil.generateToken("ravi", "AGENT", 10L);
        assertNotNull(token);
        assertEquals("ravi", jwtUtil.extractUsername(token));
        assertEquals("AGENT", jwtUtil.extractRole(token));
        assertEquals(10L, jwtUtil.extractUserId(token));
        assertTrue(jwtUtil.validateToken(token));
    }
}