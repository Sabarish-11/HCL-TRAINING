package com.hcltraining.day38.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {
    public static final long ACCESS_EXPIRY_SECONDS = 300;
    private final SecretKey key;

    public JwtService(@Value("${security.jwt.secret}") String secret) {
        if (secret == null || secret.trim().isEmpty()) {
            throw new IllegalStateException("security.jwt.secret must be configured");
        }
        byte[] bytes=secret.getBytes(StandardCharsets.UTF_8);
        if(bytes.length < 32) throw new IllegalStateException("Signing key must be at least 32 bytes");
        key=Keys.hmacShaKeyFor(bytes);
    }

    public String generateAccessToken(String username, String role) {
        Instant now=Instant.now();
        return Jwts.builder().subject(username).claim("role",role)
                .claim("token_type","access").id(UUID.randomUUID().toString())
                .issuedAt(Date.from(now)).expiration(Date.from(now.plusSeconds(300)))
                .signWith(key).compact();
    }

    public Claims parseAndValidate(String token) {
        Claims claims=Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        if(claims.getSubject()==null || claims.getSubject().isBlank()
                || claims.getExpiration()==null || claims.getId()==null
                || !"access".equals(claims.get("token_type"))) {
            throw new IllegalArgumentException("Required access-token claims are missing");
        }
        return claims;
    }
}
