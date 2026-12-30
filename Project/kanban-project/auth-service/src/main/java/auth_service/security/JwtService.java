package auth_service.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {
    public static final long ACCESS_TOKEN_EXPIRY_SECONDS = 300L;
    private final SecretKey key;

    public JwtService(@Value("${security.jwt.secret}") String secret) {
        if (secret == null || secret.trim().isEmpty()) {
            throw new IllegalStateException("security.jwt.secret must be configured");
        }
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("security.jwt.secret must be at least 32 bytes");
        }
        this.key = Keys.hmacShaKeyFor(bytes);
    }

    public long expirySeconds() {
        return ACCESS_TOKEN_EXPIRY_SECONDS;
    }

    public String generateToken(UserDetails user) {
        Instant now = Instant.now();
        String role = user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith("ROLE_"))
                .findFirst()
                .orElse("ROLE_USER");
        return Jwts.builder()
                .subject(user.getUsername())
                .claim("role", role.substring("ROLE_".length()))
                .claim("token_type", "access")
                .id(java.util.UUID.randomUUID().toString())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(ACCESS_TOKEN_EXPIRY_SECONDS)))
                .signWith(key)
                .compact();
    }

    public io.jsonwebtoken.Claims parseAndValidate(String token) {
        io.jsonwebtoken.Claims claims = Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(token).getPayload();
        if (claims.getSubject() == null || claims.getSubject().isBlank()
                || claims.getExpiration() == null
                || claims.getId() == null
                || !"access".equals(claims.get("token_type"))) {
            throw new IllegalArgumentException("Required access-token claims are missing");
        }
        return claims;
    }
}
