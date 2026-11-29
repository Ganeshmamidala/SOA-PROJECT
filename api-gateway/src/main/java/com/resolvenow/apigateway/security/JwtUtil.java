package com.resolvenow.apigateway.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

    private static final String DEFAULT_SECRET =
            "ResolveNowSuperSecretKeyForJwtAuthentication2026ResolveNow";

    private final SecretKey key;

    public JwtUtil() {
        this(resolveDefaultSecret());
    }

    public JwtUtil(@Value("${jwt.secret:ResolveNowSuperSecretKeyForJwtAuthentication2026ResolveNow}") String secretKey) {
        String effectiveSecret = (secretKey != null && !secretKey.isBlank()) ? secretKey : DEFAULT_SECRET;
        this.key = Keys.hmacShaKeyFor(effectiveSecret.getBytes(StandardCharsets.UTF_8));
    }

    private static String resolveDefaultSecret() {
        String envSecret = System.getenv("JWT_SECRET");
        if (envSecret != null && !envSecret.isBlank()) {
            return envSecret;
        }
        return DEFAULT_SECRET;
    }

    // =========================
    // GENERATE TOKEN (Fallback)
    // =========================

    public String generateToken(String username, String role, Long userId) {
        return Jwts.builder()
                .subject(username)
                .claim("role", role)
                .claim("userId", userId)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 86400000))
                .signWith(key)
                .compact();
    }

    // =========================
    // VALIDATE TOKEN
    // =========================

    public boolean validateToken(String token) {
        try {
            Claims claims = getClaims(token);
            return !claims.getExpiration().before(new Date());
        } catch (Exception e) {
            return false;
        }
    }

    // =========================
    // EXTRACT USERNAME
    // =========================

    public String extractUsername(String token) {
        return getClaims(token).getSubject();
    }

    // =========================
    // EXTRACT ROLE
    // =========================

    public String extractRole(String token) {
        return getClaims(token).get("role", String.class);
    }

    // =========================
    // EXTRACT USER ID
    // =========================

    public Long extractUserId(String token) {
        Object val = getClaims(token).get("userId");
        if (val instanceof Number number) {
            return number.longValue();
        } else if (val != null) {
            return Long.parseLong(val.toString());
        }
        return null;
    }

    // =========================
    // GET CLAIMS
    // =========================

    private Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}