package auth_service.service;

import auth_service.dto.AuthResponse;
import auth_service.entity.RefreshTokenSession;
import auth_service.exception.InvalidRefreshTokenException;
import auth_service.repository.RefreshTokenSessionRepository;
import auth_service.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

@Service
public class RefreshTokenService {
    private final RefreshTokenSessionRepository repository;
    private final DatabaseUserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final SecureRandom random = new SecureRandom();
    private final long expirySeconds;

    public RefreshTokenService(RefreshTokenSessionRepository repository,
                               DatabaseUserDetailsService userDetailsService,
                               JwtService jwtService,
                               @Value("${security.refresh-token.expiry-seconds:86400}") long expirySeconds) {
        this.repository = repository;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
        this.expirySeconds = expirySeconds;
    }

    @Transactional
    public String issue(String username) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        String hash = hash(raw);
        repository.save(new RefreshTokenSession(username, hash,
                Instant.now().plusSeconds(expirySeconds)));
        return raw;
    }

    @Transactional
    public AuthResponse rotate(String rawRefreshToken) {
        RefreshTokenSession session = repository.findByTokenHash(hash(rawRefreshToken))
                .orElseThrow(() -> new InvalidRefreshTokenException("Invalid refresh token"));
        if (session.isRevoked()) {
            throw new InvalidRefreshTokenException("Refresh token is revoked or has already been used");
        }
        if (session.getExpiresAt().isBefore(Instant.now())) {
            throw new InvalidRefreshTokenException("Refresh token is expired");
        }

        String replacement = issue(session.getUsername());
        session.replaceWith(hash(replacement));
        repository.save(session);

        UserDetails user = userDetailsService.loadUserByUsername(session.getUsername());
        String role = user.getAuthorities().stream().findFirst().orElseThrow().getAuthority();
        return new AuthResponse(jwtService.generateToken(user), replacement, "Bearer",
                user.getUsername(), role.replace("ROLE_", ""), jwtService.expirySeconds());
    }

    @Transactional
    public void revoke(String rawRefreshToken) {
        repository.findByTokenHash(hash(rawRefreshToken)).ifPresent(session -> {
            session.revoke();
            repository.save(session);
        });
    }

    public String hash(String raw) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder();
            for (byte value : bytes) result.append(String.format("%02x", value));
            return result.toString();
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to hash refresh token", exception);
        }
    }
}
