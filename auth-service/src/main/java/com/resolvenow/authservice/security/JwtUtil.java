package com.resolvenow.authservice.security;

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

    private static final long EXPIRATION_TIME =
            1000 * 60 * 60 * 24; // 24 hours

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
    // GENERATE JWT
    // =========================

    public String generateToken(String username, String role) {
        return generateToken(username, role, null);
    }

    public String generateToken(String username, String role, Long userId) {

        Date now = new Date();
        Date expiration = new Date(now.getTime() + EXPIRATION_TIME);

        var builder = Jwts.builder()
                .subject(username)
                .claim("role", role)
                .issuedAt(now)
                .expiration(expiration);

        if (userId != null) {
            builder.claim("userId", userId);
        }

        return builder.signWith(key).compact();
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
    // GET JWT CLAIMS
    // =========================

    private Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}