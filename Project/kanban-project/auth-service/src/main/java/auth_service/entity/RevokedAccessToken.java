package auth_service.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "revoked_access_token")
public class RevokedAccessToken {
    @Id
    @Column(name = "jti", nullable = false, length = 64)
    private String jti;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    protected RevokedAccessToken() {}

    public RevokedAccessToken(String jti, Instant expiresAt) {
        this.jti = jti;
        this.expiresAt = expiresAt;
    }

    public String getJti() { return jti; }
    public Instant getExpiresAt() { return expiresAt; }
}
